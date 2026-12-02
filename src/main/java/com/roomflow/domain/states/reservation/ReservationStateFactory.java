package com.roomflow.domain.states.reservation;

public final class ReservationStateFactory {
    private ReservationStateFactory() {}

    public static ReservationState pending()    { return new PendingState();    }
    public static ReservationState confirmed()  { return new ConfirmedState();  }
    public static ReservationState checkedIn()  { return new CheckedInState();  }
    public static ReservationState checkedOut() { return new CheckedOutState(); }
    public static ReservationState cancelled()  { return new CancelledState();  }
}
