# Movie Ticket Booking System

## Project Overview

This Java desktop application supports a movie ticket booking workflow with three account roles:

- **Customers** can browse and search movies, view screening details, choose seats, check out, view bookings, and manage profile details.
- **Event organizers** can add, edit, and remove movies and screenings. New screenings can be reviewed by an admin.
- **Admins** can manage users, approve or reject screenings, and review refund requests.

Checkout creates booking, payment, ticket, and seat records. The project uses local files under `data/`; it does not use a database or a remote payment gateway. Card and QR payment flows are demonstrations: card input is validated locally, and QR verification is simulated in the UI.

The full source-derived diagram is in [UML_CLASS_DIAGRAM.md](UML.md).


## Project Structure

```text
OOP-Capstone-Project/
├── src/
│   ├── Main.java
│   ├── model/                 # Users, movies, screenings, seats, bookings, payments, tickets
│   ├── service/
│   │   └── payment/           # Checkout, payment strategies, and payment file storage
│   ├── ui/
│   │   ├── admin/
│   │   ├── auth/
│   │   ├── customer/
│   │   ├── organizer/
│   │   └── payment/
│   └── util/                  # Theme, genres, and poster loading
├── data/                      # Local text records
├── docs/                      # UX board, naming notes, existing UML file
├── lib/flatlaf-3.8.jar
├── SETUP.md
├── README.md                  # Existing project README
├── README_CAPSTONE.md         # This source-based project write-up
└── UML_CLASS_DIAGRAM.md       # Mermaid class diagram
```

## Group Members

| Member | Project area listed in the repository |
| --- | --- |
| Shima | Authentication, payment, and ticket screens |
| Vance | Customer screens |
| Lance | Organizer screens |
| Jup | Admin screens |

## Four OOP Principles

### Abstraction

- [User.java](src/model/User.java) is an abstract base class for shared account state and behavior.
- [PaymentStrategy.java](src/service/payment/PaymentStrategy.java) defines the common `getMethodName()`, `validate()`, and `pay(double)` contract used by checkout. [Payable.java](src/model/Payable.java) also defines a payment contract implemented by `Payment`.

### Encapsulation

- Model state is held in private fields in classes such as `User`, `Movie`, `Screening`, `Seat`, `Booking`, and `Payment`, and exposed through methods.
- Business rules and persistence are handled in services such as [MovieService.java](src/service/MovieService.java), [ScreeningService.java](src/service/ScreeningService.java), [SeatService.java](src/service/SeatService.java), and [CheckoutFacade.java](src/service/payment/CheckoutFacade.java), instead of being spread across the screen classes.

### Inheritance

- `Customer`, `EventOrganizer`, and `Admin` extend `User` and reuse its account fields and methods. See [Customer.java](src/model/Customer.java), [EventOrganizer.java](src/model/EventOrganizer.java), and [Admin.java](src/model/Admin.java).

### Polymorphism

- `CardPaymentStrategy` and `QrPaymentStrategy` implement `PaymentStrategy`.
- `CheckoutFacade.completeCheckout(CheckoutRequest, PaymentStrategy)` accepts the interface and calls methods such as `validate()`, `pay(amount)`, and `getMethodName()`. The selected strategy supplies the behavior at runtime.
- `AuthService.loadUsers()` creates different `User` subclasses from the saved role, and `DashboardFactory.createDashboard(User)` routes the supplied user to a role-specific dashboard.

## Exception Handling

There are no project-specific exception classes. The code creates, throws, catches, and sometimes wraps standard Java exceptions.

- `IllegalArgumentException` reports invalid input or unavailable records in `AuthService`, `MovieService`, `ScreeningService`, `CheckoutFacade`, and the card/QR payment strategies.
- `IllegalStateException` reports invalid state transitions and checkout conflicts, including seat availability and refund review rules in `CheckoutFacade`, `RefundRequestService`, and `PaymentFileStore`.
- File operations catch `IOException` and generally wrap it in `RuntimeException` in `AuthService`, `MovieFileStore`, `ScreeningFileStore`, `SeatService`, `PaymentFileStore`, `RefundRequestService`, and `Ticket.saveTicketToFile()`. `AddEditMovie.copyPosterToDataDirectory()` declares `IOException`; the save flow catches it and shows an error.
- Parsing code catches `NumberFormatException` and `DateTimeParseException` to skip malformed rows or show validation feedback.
- UI handlers catch service exceptions and display them. Examples include `Login` and `Register` catching `IllegalArgumentException`, `AddEditScreening` catching argument/state exceptions, and `PaymentScreen`, `Refund`, and `MyBookings` catching runtime failures.

## File Handling

The application reads and writes UTF-8 text files relative to the process working directory. Most files contain one record per line, with fields separated by `|`.

| Path | Class(es) | Stored fields |
| --- | --- | --- |
| `data/users.txt` | `AuthService` | user ID, role, name, email, SHA-256 password hash, birthdate, status |
| `data/movies.txt` | `MovieFileStore` | movie ID, title, genre, duration, rating, description, poster path |
| `data/screenings.txt` | `ScreeningFileStore` | screening ID, movie ID, date/time, hall, price, status, organizer ID, rejection reason |
| `data/seats.txt` | `SeatService` | seat ID, screening ID, row, number, reserved flag |
| `data/bookings.txt` | `PaymentFileStore` | booking ID, customer ID, screening ID, comma-separated seat labels, booking date, status |
| `data/payments.txt` | `PaymentFileStore` | payment ID, booking ID, amount, method, status |
| `data/tickets.txt` | `PaymentFileStore` | ticket ID, booking ID, QR payload, hall, issue date |
| `data/refund_requests.txt` | `RefundRequestService` | request ID, booking ID, customer ID, amount, status, reason, request time |
| `data/saved_cards.txt` | `SavedCardStore` | user ID, card type/number/expiry, and billing contact fields |

Movie poster images are copied to `data/posters/`. When a customer saves a ticket, `TicketScreen` and `Ticket` write a text ticket and PNG image under `data/saved_tickets/`. Missing data files are created as needed; `AuthService` seeds default admin and organizer accounts when the users file is absent or empty.

The domain records refer to one another mainly by string IDs (for example, `Booking.customerId` and `Payment.bookingId`). Those links are represented as dashed, ID-based relationships in the UML; the files do not enforce database foreign keys.

## Graphical User Interface

The app is a Java Swing desktop GUI. `Main` applies the FlatLaf light theme and opens `Login`. After login, [DashboardFactory.java](src/ui/DashboardFactory.java) selects the customer, organizer, or admin dashboard.

The customer flow connects movie browsing and details to seat selection, booking summary, payment, ticket display, bookings, and profile screens. Organizer screens manage movies and screenings; admin screens manage users, screening approvals, and refunds. Shared colors and button styles come from [Theme.java](src/util/Theme.java), with additional helpers for organizer and payment screens. The repository contains IntelliJ `.form` files alongside screen classes. Visual neatness should still be confirmed by opening the app at runtime.

## Design Pattern(s) Used

- **Strategy:** `PaymentStrategy` defines payment behavior; `CardPaymentStrategy` and `QrPaymentStrategy` provide interchangeable implementations used by `CheckoutFacade`.
- **Facade:** `CheckoutFacade` coordinates checkout validation, current movie/screening checks, seat availability, payment, booking/ticket creation, and persistence behind `completeCheckout(...)`.
- **Role-based simple factory:** `DashboardFactory.createDashboard(User)` creates and returns the dashboard panel for the supplied user role.

## Setup/How to Run

Requirements: JDK 17 or newer. The FlatLaf dependency is included at `lib/flatlaf-3.8.jar`. The repository has no Maven or Gradle build file.

**IntelliJ IDEA**

1. Open the repository folder as a project and set the project SDK to JDK 17 or newer.
2. If IntelliJ does not resolve FlatLaf automatically, add `lib/flatlaf-3.8.jar` as a project library.
3. Set the working directory to the repository root, then run `Main.main()` from `src/Main.java`. The relative `data/` paths use that working directory.

**macOS/Linux command line** (run from the repository root):

```sh
mkdir -p out
javac -encoding UTF-8 -cp "lib/flatlaf-3.8.jar" -d out $(find src -name '*.java')
java -cp "out:lib/flatlaf-3.8.jar" Main
```

**Windows PowerShell** (run from the repository root):

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$javaFiles = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/flatlaf-3.8.jar" -d out $javaFiles
java -cp "out;lib/flatlaf-3.8.jar" Main
```

## Rubric Check and Items to Consider

| Rubric item | Current source evidence |
| --- | --- |
| Classes and objects | Implemented across model, service, and Swing UI types. |
| Class diagram | [UML_CLASS_DIAGRAM.md](UML.md) lists the named source types, fields, methods, inheritance, implementations, object-field associations, and ID-based relationships. |
| Four OOP principles | Examples are identified above. |
| Exception handling | Standard exceptions are thrown and caught; no custom exception types are defined. |
| File handling | Local text records and ticket/poster images are implemented. |
| GUI | Swing screens cover the program flows; visual fit and neatness need a live UI review. |
| Design patterns | Strategy, Facade, and role-based simple factory are present. |

Two implementation limits to keep in mind: payment success is simulated locally without a payment provider, and `Payment.refundPay()` currently returns `false`; approved refunds are applied by changing the saved booking/payment statuses through `RefundRequestService` and `PaymentFileStore`.
