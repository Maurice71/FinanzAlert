package de.maurice.finanzalert.api.controller;

import de.maurice.finanzalert.api.dto.TradingSignalResponse;
import de.maurice.finanzalert.application.port.out.TradingSignalRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/signals")
public class SignalController {

    private final TradingSignalRepository tradingSignalRepository;

    public SignalController(TradingSignalRepository tradingSignalRepository) {
        this.tradingSignalRepository = tradingSignalRepository;
    }

    @GetMapping
    public List<TradingSignalResponse> findRecent(@RequestParam(defaultValue = "50") int limit) {
        return tradingSignalRepository.findMostRecent(limit).stream()
                .map(TradingSignalResponse::from)
                .toList();
    }
}
