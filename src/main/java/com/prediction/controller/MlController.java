package com.prediction.controller;

import com.prediction.dto.PredictionResponse;
import com.prediction.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MlController {

    @Autowired
    private PredictionService service;

    @GetMapping("/predict")
    public PredictionResponse predict(@RequestParam double electricity,
                                      @RequestParam double petrol,
                                      @RequestParam double wastage) {
        return service.predict(electricity, petrol, wastage);
    }

    @GetMapping("/prediction")
    public double predictCarbon(@RequestParam double electricity,
                              @RequestParam double petrol,
                              @RequestParam double wastage){
        return service.predictCarbon1(electricity,petrol,wastage);


    }
}
