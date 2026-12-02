package com.roomflow.infrastructure.persistence;

import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.domain.entities.Room;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryRoomRepository implements RoomRepository {

    private final Map<String, Room> store = new LinkedHashMap<>();

    @Override public void save(Room room) { store.put(room.getRoomNumber(), room); }
    @Override public void delete(String roomNumber) { store.remove(roomNumber); }
    @Override public Optional<Room> findByRoomNumber(String n) { return Optional.ofNullable(store.get(n)); }
    @Override public List<Room> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsByRoomNumber(String n) { return store.containsKey(n); }
    @Override public List<Room> findByState(String stateName) {
        return store.values().stream()
            .filter(r -> r.getStateName().equals(stateName))
            .collect(Collectors.toList());
    }
}
