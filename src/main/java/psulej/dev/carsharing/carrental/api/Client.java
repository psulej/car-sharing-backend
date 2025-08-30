package psulej.dev.carsharing.carrental.api;

import lombok.Builder;

@Builder
public record Client(
        long clientId,
        String firstName,
        String lastName,
        String email
) {}