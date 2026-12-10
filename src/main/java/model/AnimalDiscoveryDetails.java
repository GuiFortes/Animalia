package model;

import java.time.LocalDateTime;

public class AnimalDiscoveryDetails {

    private final int totalObservations;
    private final int totalXp;

    private final LocalDateTime firstDiscovery;
    private final LocalDateTime lastDiscovery;

    public AnimalDiscoveryDetails(
            int totalObservations,
            int totalXp,
            LocalDateTime firstDiscovery,
            LocalDateTime lastDiscovery) {

        this.totalObservations = totalObservations;
        this.totalXp = totalXp;
        this.firstDiscovery = firstDiscovery;
        this.lastDiscovery = lastDiscovery;
    }

    public int getTotalObservations() {
        return totalObservations;
    }

    public int getTotalXp() {
        return totalXp;
    }

    public LocalDateTime getFirstDiscovery() {
        return firstDiscovery;
    }

    public LocalDateTime getLastDiscovery() {
        return lastDiscovery;
    }

    public boolean isDiscovered() {
        return totalObservations > 0;
    }
}