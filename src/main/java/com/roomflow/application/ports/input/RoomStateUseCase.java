package com.roomflow.application.ports.input;

/**
 * Input Port — RoomStateUseCase (RECEPTIONIST + MANAGER).
 *
 * Covers operational room state transitions:
 * - Cleaning → Available  (housekeeping complete)
 * - Available/Cleaning → Maintenance
 * - Maintenance → Available
 *
 * Separated from ManageRoomUseCase because these are operational responsibilities
 * shared by receptionists and managers — not administrative ones.
 *
 * ISP + Savunma:
 * "We separated room administration from room lifecycle operations.
 *  Adding or removing rooms is a manager-level administrative responsibility,
 *  while changing room states is an operational responsibility shared by
 *  receptionists and managers. This keeps interfaces role-focused without
 *  creating unnecessary class fragmentation."
 */
import com.roomflow.domain.entities.Guest;

public interface RoomStateUseCase {
    void markCleaningComplete(String roomNumber, Guest actor);
    void placeUnderMaintenance(String roomNumber, Guest actor);
    void completeMaintenance(String roomNumber, Guest actor);
}
