package com.ufund.api.ufundapi.service;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Alert.NeedStatus;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

/**
 * 
 * NeedService
 */
@Service
public class NeedService {
    private final Object lock = new Object();
    private final NeedRepository needRepository;
    private final static Logger logger = LoggerFactory.getLogger(NeedService.class);
    private final AlertService alertService;

    /**
     * Constructs NeedService with a given needRepository
     * 
     * @param needRepository | used to find and update needs
     */
    public NeedService(NeedRepository needRepository,AlertService alertService){
        this.needRepository = needRepository;
        this.alertService = alertService;
    }

    /**
     * Retrieves and need by its ID
     * 
     * @param id | ID of the need being retrieved
     * @return | optional containing the need retrieved, empty if need not found
     */
    public Optional<Need> get(long id){
        synchronized (lock){
            Optional<Need> need = needRepository.findById(id);
            if (need.isEmpty()){
                logger.warn("Need not found: {}", id);
                return Optional.empty();
            }
            logger.info("Need found: {}", id);
            return need;
        }
    }


    /**
     * Retrieves needs by its name
     * 
     * @param text | Text to match against the names of the needs
     * @return | list of optionals containing the need retrieved, empty list if needs not found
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
     * @param id | ID of the need to update
     * @param cost | new cost of the need
     * @param quantity | new quantity of need
     * @param type | new type of the need
     * @return | optional containing updated Need if Need was found, or empty if not found
     */
    public Optional<Need> update(long id, double cost, Long quantity, String type) {
        synchronized (lock){
            // Search repository for need with a given ID
            Optional<Need> found = needRepository.findById(id);

            // If need not found, log warning and return empty optional
            if(found.isEmpty()) {
                logger.warn("Need not found: {}", id);
                return Optional.empty();
            }

            // If need found, update its name, cost, quantity, and type
            Need need = found.get();
            need.setCost(cost);
            need.setQuantity(quantity);
            need.setType(type);

            boolean costChanged = Double.compare(need.getCost(), cost) != 0;
            Long needId = found.get().getId();
            if (costChanged) {
                String msg = "Need ID:"+needId+" in your basket has changed in price";
                alertService.addAlert(need, NeedStatus.PRICE_CHANGE, msg);
            }

            // Update need in repository and return updated need
            return Optional.of(needRepository.save(need));
        }

    }

    /**
     * Deletes need with the given name
     * 
     * @param id | ID of the need to be deleted
     * @return | True if need was found and deleted
     */
    public boolean delete(long id){
        synchronized (lock){
            if (needRepository.findById(id).isEmpty()){
                return false;
            }

            needRepository.delete(id);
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
            if (needRepository.findAll().stream().anyMatch(n -> n.getName().equalsIgnoreCase(name))) {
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
            Optional<Need> need = needRepository.findById(needEntry.getKey());
            long amount = needEntry.getValue();

            if (need.isEmpty()) {
                logger.warn("Checkout failed, need no longer exists: {}", needEntry.getKey());
                return false;
            }
            if (amount < 1 || amount > need.get().getQuantity()) {
                logger.warn("Checkout failed, invalid amount {} for {}", amount, need.get().getName());
                return false;
            }
        }

        // 2. Everything is valid, so apply it
        for (Map.Entry<Long, Long> needEntry : needs.entrySet()) {
            Optional<Need> need = needRepository.findById(needEntry.getKey());
            long remaining = need.get().getQuantity() - needEntry.getValue();

            if (remaining == 0) {
                needRepository.delete(need.get().getId());      // fully funded, so remove it from the cupboard
                logger.info("Need fully funded and removed: {}", need.get());
            } else {
                need.get().setQuantity(remaining);                // partly funded, so lower the quantity
                needRepository.save(need.get());
                logger.info("Need partially funded: {} ({} still needed)", need.get(), remaining);
            }
        }
        return true;
    }
}
}
