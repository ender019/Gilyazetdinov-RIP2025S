package com.rip.cepheidcalc.controller;

import com.rip.cepheidcalc.dto.CepheidRequest;
import com.rip.cepheidcalc.service.CalcService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/calc")
public class MainController {
    @Autowired
    private CalcService calcService;

    @PostMapping("")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void calcCepheid(@RequestBody CepheidRequest request){
        log.info("Iniciando Cepheid...");
        log.debug(request.toString());
        var res = calcService.count(request);
        log.debug("Result {}", request);
        calcService.send(request.id(), res);
    }
}
