package com.roomflow.infrastructure.persistence;

import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.domain.entities.Reservation;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Reservation> store = new LinkedHashMap<>();

    @Override public void save(Reservation r) { store.put(r.getId(), r); }
    @Override public Optional<Reservation> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Reservation> findAll() { return new ArrayList<>(store.values()); }

    @Override public List<Reservation> findByGuestId(String guestId) {
        return store.values().stream()
            .filter(r -> r.getGuest().getId().equals(guestId))
            .collect(Collectors.toList());
    }

    @Override public List<Reservation> findByRoomNumber(String roomNumber) {
        return store.values().stream()
            .filter(r -> r.getRoom().getRoomNumber().equals(roomNumber))
            .collect(Collectors.toList());
    }
}
