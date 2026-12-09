package com.cinebook.inventory;

import java.time.Clock;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventory;

    public InventoryController(InventoryService inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/shows/{showId}/seats")
    public List<InventoryService.SeatView> seats(@PathVariable Long showId) {
        return inventory.availability(showId);
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryService.HoldView hold(@RequestBody InventoryService.HoldRequest request) {
        return inventory.hold(request);
    }

    @Configuration
    static class TimeConfiguration {
        @Bean Clock clock() { return Clock.systemUTC(); }
    }
}
