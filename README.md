# 🏨 RoomFlow – Hotel Reservation System

A hotel reservation and reception system with three roles: **guest**, **receptionist** and **manager**. Built for an Object-Oriented Programming course by a 3-person team, with a focus on clean architecture, SOLID principles and design patterns.

Runs with both a **Swing GUI** and a **console interface**.

## Features

- **Guests:** register, search available rooms, make and cancel reservations, view their bookings
- **Receptionists:** check guests in and out, view room status and all reservations
- **Managers:** manage rooms, generate occupancy and revenue reports
- Loyalty tiers with discounts, weekday/weekend pricing, flexible vs. non-refundable cancellation policies
- Optional add-on services (breakfast, parking, spa) added to the bill
- Notifications and an audit log triggered by reservation events

## Architecture

The project follows **hexagonal architecture (ports & adapters)**:

```
domain/           entities, value objects, states, pricing, policies (no dependencies)
application/      use cases, services, ports (input/output interfaces), events
infrastructure/   repositories (file / in-memory), notification adapter, listeners
presentation/     Swing GUI and console UI
```

The domain and application layers don't depend on the UI or storage. Swapping the console for the GUI, or in-memory storage for a file, doesn't touch the business logic.

## Design patterns

| Pattern | Used for |
|---|---|
| **State** | Reservation lifecycle (Pending → Confirmed → Checked-in → Checked-out / Cancelled) and room states (e.g. maintenance) |
| **Strategy** | Room rates (weekday/weekend) and loyalty discounts (Silver, Gold, Platinum) |
| **Decorator** | Add-on services stacked on the base reservation cost (breakfast, parking, spa) |
| **Observer** | Reservation events published to notification and audit-log listeners |
| **Factory** | Creating use cases and state objects |
| **Command** | Encapsulating a reservation request |

## Run

Requires JDK 17+.

```bash
javac -d out $(find src -name "*.java")
java -cp out com.roomflow.MainGui    # Swing GUI
java -cp out com.roomflow.Main       # console version
```

Demo rooms and staff accounts are created on first run.
