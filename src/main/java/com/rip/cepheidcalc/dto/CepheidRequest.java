package com.rip.cepheidcalc.dto;

import java.util.List;

public record CepheidRequest(
        String id,
        double ka,
        double kb,
        List<CepheidPar> pars
) {}
