package com.ufund.api.ufundapi.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

import java.util.List;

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
    public List<Optional<Need>> search(List<String> names){
        synchronized (lock){
            List<Optional<Need>> needList = new ArrayList<Optional<Need>>();
            for (String name : names){
                Optional<Need> need = needRepository.findByName(name);
                if (need.isEmpty()){
                    logger.warn("Need not found: {}", name);
                } else {
                    needList.add(need);
                    logger.info("Need found: {}", name);
                }
            }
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

            // Update need in repository and return updated need
            return Optional.of(needRepository.update(name, cost, quantity, type));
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
        logger.info("Needs retrieved: {}", needs.size());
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
            Need createdNeed = needRepository.create(name, cost, quantity, type);
            logger.info("Need created: {}", name);
            return Optional.of(createdNeed);
        }
    }
}
