package com.roomflow.application.usecases;

import com.roomflow.application.events.ReservationEventPublisher;
import com.roomflow.application.ports.input.*;
import com.roomflow.application.ports.output.*;
import com.roomflow.application.services.*;

/**
 * Factory that assembles all use case implementations.
 * Called exclusively from Main.java (Composition Root).
 * Keeps wiring logic out of individual use case classes.
 */
public class UseCaseFactory {

    public static MakeReservationUseCase makeMakeReservation(
            UserRepository userRepo, RoomRepository roomRepo,
            ReservationRepository resRepo, RoomAvailabilityService avail,
            ReservationEventPublisher pub) {
        return new MakeReservationUseCaseImpl(userRepo, roomRepo, resRepo, avail, pub);
    }

    public static CancelReservationUseCase makeCancelReservation(
            ReservationRepository resRepo,
            ReservationEventPublisher pub) {
        return new CancelReservationUseCaseImpl(resRepo, pub);
    }

    public static CheckInUseCase makeCheckIn(
            ReservationRepository resRepo, RoomRepository roomRepo,
            ReservationEventPublisher pub, AuthorizationService auth) {
        return new CheckInUseCaseImpl(resRepo, roomRepo, pub, auth);
    }

    public static CheckOutUseCase makeCheckOut(
            ReservationRepository resRepo, RoomRepository roomRepo,
            UserRepository userRepo, BillingService billing,
            ReservationEventPublisher pub, AuthorizationService auth) {
        return new CheckOutUseCaseImpl(resRepo, roomRepo, userRepo, billing, pub, auth);
    }

    public static ManageRoomUseCase makeManageRoom(
            RoomRepository roomRepo, ReservationRepository resRepo,
            ReservationEventPublisher pub, AuthorizationService auth) {
        return new ManageRoomUseCaseImpl(roomRepo, resRepo, pub, auth);
    }

    public static RoomStateUseCase makeRoomState(
            RoomRepository roomRepo, ReservationEventPublisher pub,
            AuthorizationService auth) {
        return new RoomStateUseCaseImpl(roomRepo, pub, auth);
    }

    public static SearchAvailableRoomsUseCase makeSearchRooms(
            RoomAvailabilityService avail, RoomRepository roomRepo) {
        return new SearchAvailableRoomsUseCaseImpl(avail, roomRepo);
    }

    public static ViewGuestReservationsUseCase makeViewGuestReservations(
            ReservationQueryService queryService) {
        return new ViewGuestReservationsUseCaseImpl(queryService);
    }

    public static ViewRoomStatusUseCase makeViewRoomStatus(RoomRepository roomRepo) {
        return new ViewRoomStatusUseCaseImpl(roomRepo);
    }

    public static GenerateRevenueReportUseCase makeRevenueReport(
            ReservationQueryService queryService, AuthorizationService auth) {
        return new GenerateRevenueReportUseCaseImpl(queryService, auth);
    }

    public static GenerateOccupancyReportUseCase makeOccupancyReport(
            ReservationQueryService queryService, RoomRepository roomRepo,
            AuthorizationService auth) {
        return new GenerateOccupancyReportUseCaseImpl(queryService, roomRepo, auth);
    }

    public static RegisterUserUseCase makeRegisterUser(UserRepository userRepo) {
        return new RegisterUserUseCaseImpl(userRepo);
    }

    public static LoginUseCase makeLogin(AuthenticationService authService) {
        return new LoginUseCaseImpl(authService);
    }

    public static com.roomflow.application.ports.input.GetRoomSummaryUseCase makeGetRoomSummary(
            com.roomflow.application.ports.output.RoomRepository roomRepo,
            com.roomflow.application.ports.output.ReservationRepository resRepo,
            AuthorizationService auth) {
        return new GetRoomSummaryUseCaseImpl(roomRepo, resRepo, auth);
    }

    public static com.roomflow.application.ports.input.ViewAllReservationsUseCase makeViewAllReservations(
            com.roomflow.application.services.ReservationQueryService queryService,
            AuthorizationService auth) {
        return new ViewAllReservationsUseCaseImpl(queryService, auth);
    }
}
