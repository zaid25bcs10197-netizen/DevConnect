package com.devconnect.DevConnectB.controller;

import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.service.DeveloperService;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    //Constructor Injection
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService){
        this.developerService = developerService;
    }

    @GetMapping
    public List<Developer> getDevelopers(){
        return developerService.getAllDevelopers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperByID(@PathVariable long id){
        Developer developer =  developerService.getDeveloperById(id);
        if(developer == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(developer);
    }
    @GetMapping("/search")
    public ResponseEntity<List<Developer>>getDeveloperBySkills(
            @RequestParam String skill,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int count

    ){
        return ResponseEntity.ok(developerService.getDeveloperBySkills(skill));
    }


    @PostMapping()
    public ResponseEntity<Developer> addDeveloper(@RequestBody Developer developer){
        Developer newDeveloper = developerService.addDeveloper(developer);
        if(newDeveloper == null){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);

    }


    @PutMapping("/{id}")
    public ResponseEntity<Developer> replaceDeveloper(@PathVariable long id,@RequestBody Developer developer){
          Developer newDeveloper = developerService.replaceDeveloper(id,developer);

          if(newDeveloper == null){
              return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
          }
          return ResponseEntity.ok(newDeveloper);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(@PathVariable Long developerId, Map<String,Object>updateValues){

        return ResponseEntity.ok(developerService.updateDeveloper(developerId,updateValues));
    }

}
