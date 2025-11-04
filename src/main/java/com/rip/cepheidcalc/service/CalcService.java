package com.rip.cepheidcalc.service;

import com.rip.cepheidcalc.dto.CalcResponse;
import com.rip.cepheidcalc.dto.CepheidRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class CalcService {
    @Autowired
    private WebClient webClient;

    @Value("${spring.application.secret}")
    private String secret;

    private double calcAsw(double ka, double kb, double per) {
        return ka * Math.log10(per) + kb;
    }

    private double calcDistance(double mv, double asw) {
        return Math.pow(10, (mv - asw)/5 + 1);
    }

    public List<CalcResponse> count(CepheidRequest data) {
        var res = new ArrayList<CalcResponse>();
        for(var el: data.pars()) {
            var asw = calcAsw(data.ka(), data.kb(), el.per());
            var dist = calcDistance(el.mv(), asw);
            res.add(new CalcResponse(el.id(), asw, dist));
        }
        return res;
    }

    public void send(String id, List<CalcResponse> data) {
        var res = webClient.post().uri("/"+id+"/result").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(data).cookie("token", secret).retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    log.error("HTTP Error: {}", response.statusCode());
                    return Mono.error(new RuntimeException("HTTP Error: " + response.statusCode()));
                })
                .bodyToMono(String.class);

        res.subscribe(
                result -> log.info("Success: {}", result),
                error -> log.error("Failed: {}", error.getMessage())
        );
    }
}
