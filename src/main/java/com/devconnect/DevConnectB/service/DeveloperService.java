package com.devconnect.DevConnectB.service;

import com.devconnect.DevConnectB.model.Developer;

import java.util.List;

public interface DeveloperService {

    public List<Developer>  getAllDevelopers();

    public Developer getDeveloperById(long id);

    public List<Developer> getDeveloperBySkills(String skill);

    public Developer addDeveloper(Developer newDeveloper);

    public Developer replaceDeveloper(long id,Developer newDeveloper);

}
