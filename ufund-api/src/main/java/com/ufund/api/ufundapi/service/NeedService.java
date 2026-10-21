package com.ufund.api.ufundapi.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;
import java.util.Map;

/**
 * 
 * NeedService
 */
@Service
public class NeedService {
    private final Object lock = new Object();
    private final NeedRepository needRepository;
    private final static Logger logger = LoggerFactory.getLogger(NeedService.class);

    /**
     * Constructs NeedService with a given needRepository
     * 
     * @param needRepository | used to find and update needs
     */
    public NeedService(NeedRepository needRepository){
        this.needRepository = needRepository;
    }

    /**
     * Retrieves and need by its name
     * 
     * @param name | Name of the need being retireved
     * @return | optional containing the need retireved, empty if need not found
     */
    public Optional<Need> get(String name){
        synchronized (lock){
            Optional<Need> need = needRepository.findByName(name);
            if (need.isEmpty()){
                logger.warn("Need not found: {}", name);
                return Optional.empty();
            }
            logger.info("Need found: {}", name);
            return need;
        }
    }


    /**
     * Retrieves needs by its name
     * 
     * @param names | Names of the needs being retireved
     * @return | list of optionals containing the need retireved, empty list if needs not found
     */
    public List<Need> search(String text){
        synchronized (lock){
            List<Need> needList = needRepository.findByNameContaining(text);
            return needList;
        }
    }




    /**
     * Finds a need by its name and updates it cost and quantity
     * 
     * @param name | name of the need to update
     * @param cost | new cost of the need
     * @param quantity | new quantity of need
     * @return | optional containing updated Need if Need was found, or empty if not found
     */
    public Optional<Need> update(String name, double cost, Long quantity, String type) {
        synchronized (lock){
            // Search repository for need with a given name
            Optional<Need> found = needRepository.findByName(name);

            // If need not found, log warning and return empty optional
            if(found.isEmpty()) {
                logger.warn("Need not found: {}", name);
                return Optional.empty();
            }

            // If need found, update its cost, quantity, and type
            Need need = found.get();
            need.setCost(cost);
            need.setQuantity(quantity);
            need.setType(type);

            // Update need in repository and return updated need
            return Optional.of(needRepository.save(need));
        }

    }

    /**
     * Deletes need with the given name
     * 
     * @param name | Name of the need to be deleted
     * @return | True if need was found and deleted
     */
    public boolean delete(String name){
        synchronized (lock){
            if (needRepository.findByName(name).isEmpty()){
                return false;
            }

            needRepository.delete(name);
            return true;
        }
    }


    /**
     * Return all needs in the repository
     * @return needs | list of all needs in the repository
     */
    public List<Need> getAllNeeds() {
        List<Need> needs;
        synchronized (lock) {
            needs = needRepository.findAll();
        }
        logger.info("Needs retrieved: {}", needs);
        return needs;
    }

    /**
     * Creates and saves a new need if the name doesn't already exist
     * @param name | name of the new need
     * @param cost | cost of the new need
     * @param quantity | quantity of the new need
     * @param type | type of the new need
     * @return
     */
    public Optional<Need> create(String name, double cost, Long quantity, String type) {
        synchronized (lock){
            if (needRepository.findByName(name).isPresent()) {
                logger.warn("Need already exists: {}", name);
                return Optional.empty();
            }
            Need createdNeed = new Need(name, cost, quantity, type, needRepository.nextId());
            needRepository.save(createdNeed);
            logger.info("Need created: {}", name);
            return Optional.of(createdNeed);
        }
    }

    /**
     * Retrieves a need by its ID. Returns an empty Optional if the need is not found.
     * @param id | ID of the need to retrieve
     * @return | An Optional containing the need if found, or empty if not found
     */
    public Optional<Need> getById(Long id) {
        synchronized (lock) {
            Need need = needRepository.findById(id);
            if (need == null) {
                return Optional.empty();
            }
            return Optional.of(need);
        }
    }

    /**
 * Funds the given needs from a helper's basket.
 * Every item is checked before anything changes, so either the whole basket is
 * funded or nothing is.
 *
 * @param items | needId -> quantity being funded
 * @return | true if every item was funded, false if any need is missing or doesn't
 *           need that many anymore (nothing is changed in that case)
 */
public boolean fund(Map<Long, Long> needs) {
    synchronized (lock) {
        // 1. Check everything first
        for (Map.Entry<Long, Long> needEntry : needs.entrySet()) {
            Need need = needRepository.findById(needEntry.getKey());
            long amount = needEntry.getValue();

            if (need == null) {
                logger.warn("Checkout failed, need no longer exists: {}", needEntry.getKey());
                return false;
            }
            if (amount < 1 || amount > need.getQuantity()) {
                logger.warn("Checkout failed, invalid amount {} for {}", amount, need.getName());
                return false;
            }
        }

        // 2. Everything is valid, so apply it
        for (Map.Entry<Long, Long> needEntry : needs.entrySet()) {
            Need need = needRepository.findById(needEntry.getKey());
            long remaining = need.getQuantity() - needEntry.getValue();

            if (remaining == 0) {
                needRepository.delete(need.getName());      // fully funded, so remove it from the cupboard
                logger.info("Need fully funded and removed: {}", need);
            } else {
                need.setQuantity(remaining);                // partly funded, so lower the quantity
                needRepository.save(need);
                logger.info("Need partially funded: {} ({} still needed)", need, remaining);
            }
        }
        return true;
    }
}
}
