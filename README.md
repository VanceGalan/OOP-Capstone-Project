# Callisto - Movie Ticket Booking System

## Project Overview

This Java desktop application supports a movie ticket booking workflow with three account roles:

- **Customers** can browse and search movies, view screening details, choose seats, check out, view bookings, and manage profile details.
- **Event organizers** can add, edit, and remove movies and screenings. New screenings can be reviewed by an admin.
- **Admins** can manage users, approve or reject screenings, and review refund requests.

Checkout creates booking, payment, ticket, and seat records. The project uses local files under `data/`; it does not use a database or a remote payment gateway. Card and QR payment flows are demonstrations: card input is validated locally, and QR verification is simulated in the UI.

The full source-derived diagram is in [UML.md](UML.md).

## How to Clone and Run the Project in IntelliJ IDEA

### 1. Clone the GitHub Repository

1. Open **IntelliJ IDEA**.
2. On the Welcome Screen, click **Get from VCS**.
   - If you already have a project open, select **File → New → Project from Version Control**.
3. Select **Git** as the version control system.
4. Copy the repository URL:

   ```text
   https://github.com/VanceGalan/OOP-Capstone-Project.git
   ```

5. Paste the URL into the **URL** field.
6. Choose the directory where you want to save the project.
7. Click **Clone**.
8. If IntelliJ IDEA asks whether you trust the project, select **Trust Project**.
9. Wait for IntelliJ IDEA to finish cloning and opening the repository.

### 2. Configure the Project SDK

1. In IntelliJ IDEA, open **File → Project Structure**.
2. Select **Project** from the sidebar.
3. Under **SDK**, select an installed JDK compatible with the project.
4. If no JDK is available, click **Add SDK → Download JDK** and install one.
5. Click **Apply**, then **OK**.

### 3. Check the Project Dependencies

1. In the Project panel, locate the `lib` folder.
2. Make sure `flatlaf-3.8.jar` is present.
3. If IntelliJ IDEA does not automatically recognize the library:
   - Open **File → Project Structure → Libraries**.
   - Click **+ → Java**.
   - Select `lib/flatlaf-3.8.jar`.
   - Apply the changes.

### 4. Run the Application

1. In the Project panel, expand the `src` folder.
2. Locate and open `Main.java`.
3. Find the `main()` method.
4. Right-click inside the editor.
5. Select **Run 'Main.main()'**.
6. Wait for the Callisto login window to appear.

**Important:** Always run the application using `Main.java`, which serves as the main entry point of the system.

### 5. Log In Using a Demo Account

Use the following default accounts to explore the application.

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@cinema.com` | `admin1234` |
| Event Organizer | `organizer@cinema.com` | `organizer1234` |

**Notes:**
- Use the Administrator account to explore user management, screening approvals, and refund management.
- Use the Event Organizer account to explore movie and screening management.
- These credentials are intended for demonstration and testing purposes only.
- Do not use default credentials in a production environment.

## Project Structure

```text
OOP-Capstone-Project/
├── src/
│   ├── Main.java
│   ├── exception/             # Custom checked exceptions for auth, seats, and payments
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
├── docs/                      # UX board, naming notes
├── lib/flatlaf-3.8.jar
├── README.md
└── UML.md
```

## Group Information

**Section:** F2  
**Group:** Group A

## Group Members

| No. | Complete Name |
|---:|---|
| 1 | Gabriel Kazuki Shima |
| 2 | Vance Menard Galan |
| 3 | Lance Drake Homecillo |
| 4 | Jupiter Baliguat |

## Four OOP Principles

### Abstraction

- [User.java](src/model/User.java) is an abstract base class for shared account state and behavior, declaring abstract `getRoleName()` and `getStorageRole()` methods alongside the concrete `getDashboardTitle()` helper.
- [PaymentStrategy.java](src/service/payment/PaymentStrategy.java) defines the common `getMethodName()`, `validate()`, and `pay(double)` contract used by checkout. [Payable.java](src/model/Payable.java) defines the `processPay()` and `refundPay()` payment contract implemented by `Payment`.

### Encapsulation

- Model state is held in private fields in classes such as `User`, `Movie`, `Screening`, `Seat`, `Booking`, and `Payment`, and exposed through methods.
- Business rules, validation, and persistence are centralized in services such as [AuthService.java](src/service/AuthService.java), [MovieService.java](src/service/MovieService.java), [ScreeningService.java](src/service/ScreeningService.java), [SeatService.java](src/service/SeatService.java), and [CheckoutFacade.java](src/service/payment/CheckoutFacade.java), instead of being duplicated across UI screens.

### Inheritance

- `Customer`, `EventOrganizer`, and `Admin` extend `User`, inheriting its shared fields and methods while overriding `getRoleName()` and `getStorageRole()`. See [Customer.java](src/model/Customer.java), [EventOrganizer.java](src/model/EventOrganizer.java), and [Admin.java](src/model/Admin.java).
- The five custom checked exceptions under `src/exception/` extend `java.lang.Exception`.

### Polymorphism

- `CardPaymentStrategy` and `QrPaymentStrategy` implement `PaymentStrategy`.
- `CheckoutFacade.completeCheckout(CheckoutRequest, PaymentStrategy)` accepts the interface and invokes `pay(amount)` and `getMethodName()`, with the selected strategy supplying behavior at runtime.
- `AuthService.loadUsers()` instantiates `Admin`, `EventOrganizer`, or `Customer` as `User` references. `AuthService.saveUsers()`, `DashboardFactory.getDashboardTitle(User)`, `ManageUsers`, `EditUserDialog`, and `MyProfile` call `getStorageRole()`, `getRoleName()`, and `getDashboardTitle()` polymorphically instead of relying on `instanceof` or reflection hacks, while `DashboardFactory.createDashboard(User)` routes each role to its dashboard panel.
- `PaymentFileStore.markBookingAndPaymentRefunded(String)` reconstructs saved `Payment` (`Payable`) objects and calls `refundPay()` before writing the updated status.

## Exception Handling

The project defines five domain-specific checked exceptions under `src/exception/` (all extending `Exception`) alongside standard Java exceptions for general validation, parsing, and I/O:

- [DuplicateEmailException.java](src/exception/DuplicateEmailException.java) — thrown by `AuthService.ensureEmailAvailable()` and `AuthService.register()` when an email is already in use; caught in `Register`, `MyProfile`, and `EditUserDialog`.
- [InvalidCredentialsException.java](src/exception/InvalidCredentialsException.java) — thrown by `AuthService.login()` for invalid credentials or deactivated accounts; caught in `Login`.
- [WeakPasswordException.java](src/exception/WeakPasswordException.java) — thrown by `AuthService.validatePassword()` (requiring at least 8 characters and 1 special character) and `AuthService.register()` on password creation/changes; caught in `Register`, `MyProfile`, and `EditUserDialog` (login does not enforce this so existing demo accounts continue working).
- [SeatUnavailableException.java](src/exception/SeatUnavailableException.java) — thrown by `CheckoutFacade` when selected seats are duplicated, already reserved, or taken before checkout; caught in `PaymentScreen`.
- [InvalidPaymentException.java](src/exception/InvalidPaymentException.java) — thrown by `PaymentStrategy` (`CardPaymentStrategy`, `QrPaymentStrategy`) and `CheckoutFacade` for invalid card/QR details, unverified QR, non-positive amounts, missing payment strategy, or failed payment processing; caught in `CardPaymentDialog`, `QrPaymentDialog`, and `PaymentScreen`.
- Standard exceptions remain used where appropriate: `IllegalArgumentException` and `IllegalStateException` for catalog, screening, and refund rules; `IOException` wrapped or handled in file stores and `AddEditMovie.copyPosterToDataDirectory()`; and `NumberFormatException` / `DateTimeParseException` when parsing text inputs and data rows.

## File Handling

The application reads and writes UTF-8 text files relative to the process working directory. Most files contain one record per line, with fields separated by `|`.

| Path | Class(es) | Stored fields |
|---|---|---|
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

## Rubric Check and Items to Consider

| Rubric item | Current source evidence |
|---|---|
| Classes and objects | Implemented across model, service, and Swing UI types. |
| Class diagram | [UML.md](UML.md) lists the named source types, fields, methods, inheritance, implementations, object-field associations, and ID-based relationships. |
| Four OOP principles | Examples are identified above. |
| Exception handling | Five domain-specific checked exceptions in `src/exception/` plus standard Java exceptions are thrown by services and handled in UI `try/catch` blocks. |
| File handling | Local text records and ticket/poster images are implemented. |
| GUI | Swing screens cover the program flows; visual fit and neatness need a live UI review. |
| Design patterns | Strategy, Facade, and role-based simple factory are present. |

One implementation limit to keep in mind: payment processing is simulated locally without an external payment provider. Approved refunds reconstruct the saved `Payment` record and invoke `Payment.refundPay()` through `PaymentFileStore` and `RefundRequestService`.


# UML Class Diagram

<img width="11055" height="5224" alt="mermaid-diagram-2026-12-03-102122" src="https://github.com/user-attachments/assets/d24c0999-b6c0-4cbf-9dad-741197bb2b67" />

