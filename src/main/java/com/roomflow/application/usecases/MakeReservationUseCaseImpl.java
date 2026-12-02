package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.MakeReservationUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.application.services.RoomAvailabilityService;
import com.roomflow.application.usecases.commands.MakeReservationCommand;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.entities.ReservationBuilder;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.exceptions.ReservationException;

public class MakeReservationUseCaseImpl implements MakeReservationUseCase {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;
    private final RoomAvailabilityService availabilityService;
    private final ReservationEventPublisher eventPublisher;

    public MakeReservationUseCaseImpl(UserRepository userRepository,
                                       RoomRepository roomRepository,
                                       ReservationRepository reservationRepository,
                                       RoomAvailabilityService availabilityService,
                                       ReservationEventPublisher eventPublisher) {
        this.userRepository        = userRepository;
        this.roomRepository        = roomRepository;
        this.reservationRepository = reservationRepository;
        this.availabilityService   = availabilityService;
        this.eventPublisher        = eventPublisher;
    }

    @Override
    public Reservation execute(MakeReservationCommand command) {
        Guest guest = userRepository.findById(command.getGuestId())
            .orElseThrow(() -> new ReservationException("Guest not found: " + command.getGuestId()));

        Room room = roomRepository.findByRoomNumber(command.getRoomNumber())
            .orElseThrow(() -> new ReservationException("Room not found: " + command.getRoomNumber()));

        // Operational check: Cleaning/Maintenance blocks reservation
        if (room.blocksReservationSearch()) {
            throw new ReservationException(
                "Room " + command.getRoomNumber() + " is operationally unavailable ("
                + room.getStateName() + ").");
        }

        // Date-based check: no overlapping confirmed/checkedIn reservation
        if (!availabilityService.isRoomAvailableForDates(command.getRoomNumber(), command.getDateRange())) {
            throw new ReservationException(
                "Room " + command.getRoomNumber() + " has a conflicting reservation for the selected dates.");
        }

        ReservationBuilder builder = new ReservationBuilder()
            .setGuest(guest)
            .setRoom(room)
            .setDateRange(command.getDateRange())
            .setGuestCount(command.getGuestCount())
            .setCancellationPolicy(command.getCancellationPolicy());

        for (var service : command.getServices()) {
            builder.addService(service);
        }

        Reservation reservation = builder.build();
        reservation.confirm();
        // room state is NOT changed here — physical state changes only at check-in
        // Availability is enforced via date-range overlap checks

        reservationRepository.save(reservation);
        roomRepository.save(room);

        eventPublisher.publish(new ReservationEvent(
            EventType.RESERVATION_CREATED,
            reservation.getId(),
            guest.getId(),
            guest.getEmail(),
            "Reservation created for room " + room.getRoomNumber()
                + " from " + command.getDateRange()
        ));

        return reservation;
    }
}
