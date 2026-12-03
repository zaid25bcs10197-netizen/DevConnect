package com.devconnect.DevConnectB.service;

import com.devconnect.DevConnectB.model.Developer;

import java.util.List;
import java.util.Map;

public interface DeveloperService {

    public List<Developer>  getAllDevelopers();

    public Developer getDeveloperById(long id);

    public List<Developer> getDeveloperBySkills(String skill);

    public Developer addDeveloper(Developer newDeveloper);

    public Developer replaceDeveloper(long id,Developer newDeveloper);

    public Developer updateDeveloper(Long developerId, Map<String,Object> updatedValues);

}
