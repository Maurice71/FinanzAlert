package de.maurice.finanzalert.api.controller;

import de.maurice.finanzalert.api.dto.AddWatchlistItemRequest;
import de.maurice.finanzalert.api.dto.WatchlistItemResponse;
import de.maurice.finanzalert.application.port.out.WatchlistRepository;
import de.maurice.finanzalert.domain.vo.Symbol;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/watchlist")
public class WatchlistController {

    private final WatchlistRepository watchlistRepository;

    public WatchlistController(WatchlistRepository watchlistRepository) {
        this.watchlistRepository = watchlistRepository;
    }

    @GetMapping
    public List<WatchlistItemResponse> findAll() {
        return watchlistRepository.findAllActive().stream()
                .map(WatchlistItemResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<WatchlistItemResponse> add(@Valid @RequestBody AddWatchlistItemRequest request) {
        var saved = watchlistRepository.save(Symbol.of(request.symbol()), request.isin(), request.wkn());
        return ResponseEntity.ok(WatchlistItemResponse.from(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        watchlistRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
