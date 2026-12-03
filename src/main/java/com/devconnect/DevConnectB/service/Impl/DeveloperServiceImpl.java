package com.devconnect.DevConnectB.service.Impl;
import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.service.DeveloperService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {
    //In Memory Storage
    //ConcurrentHashMap - ThreadSafeHashMap - safe for concurrent requests
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    //atomic long provides atomic operations with a normal long concurrent increments could
    //potentially generate duplicate ids
    @Override
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Developer getDeveloperById(long developerId) {
        if(!developerStore.containsKey(developerId)){
            return null;
        }
        return developerStore.get(developerId);
    }

    @Override
    public List<Developer> getDeveloperBySkills(String skill) {
        List<Developer> developersWithSkill = new ArrayList<>();
        for(Developer developer : developerStore.values()){
            if(developer.getSkills().contains(skill)){
                developersWithSkill.add(developer);
            }
        }
        return developersWithSkill;
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        for(Developer existingDeveloper : developerStore.values()){
            if(newDeveloper.getPhone().equals(existingDeveloper.getPhone()) || newDeveloper.getEmail().equals(existingDeveloper.getEmail())){
               return null;
            }
        }
        newDeveloper.setId(idCounter.getAndIncrement());
        developerStore.put(newDeveloper.getId(),newDeveloper);
        return newDeveloper;
    }

    @Override
    public Developer replaceDeveloper(long developerId, Developer newDeveloper) {
        if(!developerStore.containsKey(developerId)){
           return null;
        }
        developerStore.remove(developerId);
        newDeveloper.setId(developerId);
        developerStore.put(developerId,newDeveloper);

        return newDeveloper;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        return null;
    }
}
