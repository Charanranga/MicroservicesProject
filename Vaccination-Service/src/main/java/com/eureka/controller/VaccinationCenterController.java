package com.eureka.controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.eureka.model.Citizen;
import com.eureka.model.RequiredResponse;
import com.eureka.model.VaccinationCenter;
import com.eureka.repo.VaccinationCenterRepo;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
@RestController
public class VaccinationCenterController {

    @Autowired
    private VaccinationCenterRepo repository;

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/vaccinationcenter/add")
    public VaccinationCenter addVaccinationCenter(@RequestBody VaccinationCenter center) {
        return repository.save(center);
    }

    @GetMapping("/vaccinationcenter/id/{id}")
    @CircuitBreaker(name = "citizenService", fallbackMethod = "citizenServiceFallback")
    public RequiredResponse getVaccinationCenter(@PathVariable Integer id) {

        RequiredResponse response = new RequiredResponse();

        Optional<VaccinationCenter> center = repository.findById(id);

        if (center.isPresent()) {

        		List<Citizen> citizens = restTemplate.getForObject(
        				"http://CITIZEN-SERVICE/citizen/getCitizen/" + id,
        				List.class);

            response.setCenter(center.get());
            response.setCitizens(citizens);
        }

        return response;
    }
    public RequiredResponse citizenServiceFallback(Integer id, Throwable t) {

        RequiredResponse response = new RequiredResponse();

        Optional<VaccinationCenter> center = repository.findById(id);

        if (center.isPresent()) {
            response.setCenter(center.get());
            response.setCitizens(Collections.emptyList());
        }

        System.out.println("Citizen Service is unavailable. Executing fallback method. Cause: " + t.getMessage());

        return response;
    }
}