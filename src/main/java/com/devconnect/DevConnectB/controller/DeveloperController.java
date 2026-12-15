package com.devconnect.DevConnectB.controller;

import com.devconnect.DevConnectB.dto.*;
import com.devconnect.DevConnectB.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;
    public DeveloperController(DeveloperService service) { this.service=service; }
    @GetMapping public List<DeveloperResponse> getDevelopers() { return service.getAllDevelopers(); }
    @GetMapping("/{id}") public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable long id) { DeveloperResponse d=service.getDeveloperById(id); return d==null?ResponseEntity.notFound().build():ResponseEntity.ok(d); }
    @GetMapping("/search") public List<DeveloperResponse> getDevelopersBySkill(@RequestParam String skill) { return service.getDeveloperBySkills(skill); }
    @PostMapping public ResponseEntity<DeveloperResponse> addDeveloper(@RequestBody DeveloperRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.addDeveloper(request)); }
    @PutMapping("/{id}") public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable long id,@RequestBody DeveloperRequest request) { DeveloperResponse d=service.replaceDeveloper(id,request); return d==null?ResponseEntity.notFound().build():ResponseEntity.ok(d); }
    @PatchMapping("/{id}") public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable long id,@RequestBody DeveloperPatchRequest request) { DeveloperResponse d=service.updateDeveloper(id,request); return d==null?ResponseEntity.notFound().build():ResponseEntity.ok(d); }
}
