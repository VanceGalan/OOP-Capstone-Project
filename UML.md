# UML Class Diagram


```mermaid
classDiagram
direction TB

%% =========================
%% MODEL LAYER
%% =========================

class User {
    <<abstract>>
    -String userId
    -String firstName
    -String lastName
    -String email
    -String passwordHash
    -LocalDate birthdate
    -String status
    +getFullName() String
    +getAge() int
    +getRoleName() String
    +getStorageRole() String
    +getDashboardTitle() String
}

class Admin {
    +getRoleName() String
    +getStorageRole() String
}
class Customer {
    +getRoleName() String
    +getStorageRole() String
}
class EventOrganizer {
    +getRoleName() String
    +getStorageRole() String
}

User <|-- Admin
User <|-- Customer
User <|-- EventOrganizer

class Movie {
    -String movieId
    -String title
    -String genre
    -int durationMins
    -String mtrcbRating
    -String description
    -String poster
}

class Screening {
    -String screeningId
    -String movieId
    -LocalDateTime showDateTime
    -String cinemaHall
    -double price
    -String status
    -String organizerId
    -String rejectionReason
}

class Booking {
    -String bookingId
    -String customerId
    -String screeningId
    -Date bookingDate
    -String status
    +confirmBooking() void
}

class Seat {
    -String seatId
    -String screeningId
    -char rowLetter
    -int seatNumber
    -boolean isReserved
    +reserveSeat() boolean
    +releaseSeat() void
}

class Payment {
    -String paymentId
    -String bookingId
    -double amount
    -String method
    -String status
    +processPay() boolean
    +refundPay() boolean
}

class Payable {
    <<interface>>
    +processPay() boolean
    +refundPay() boolean
}

Payable <|.. Payment

class Ticket {
    -String ticketId
    -String bookingId
    -String qrCode
    -String cinemaHall
    -Date issuedAt
    +generateQRCode() String
    +saveTicketToFile() void
}

class RefundRequest {
    -String requestId
    -String bookingId
    -String customerId
    -double amount
    -String status
    -String reason
    -LocalDateTime requestedAt
}

%% Domain relationships
Screening "0..*" --> "1" Movie : movieId
Screening "0..*" --> "0..1" EventOrganizer : organizerId

Booking "0..*" --> "1" Customer : customerId
Booking "0..*" --> "1" Screening : screeningId

Seat "0..*" --> "1" Screening : screeningId

Payment "0..1" --> "1" Booking : bookingId
Ticket "0..1" --> "1" Booking : bookingId

RefundRequest "0..*" --> "1" Booking : bookingId
RefundRequest "0..*" --> "1" Customer : customerId

%% =========================
%% EXCEPTION LAYER
%% =========================

class Exception {
    <<Java>>
}

class DuplicateEmailException
class InvalidCredentialsException
class WeakPasswordException
class SeatUnavailableException
class InvalidPaymentException

Exception <|-- DuplicateEmailException
Exception <|-- InvalidCredentialsException
Exception <|-- WeakPasswordException
Exception <|-- SeatUnavailableException
Exception <|-- InvalidPaymentException

%% =========================
%% SERVICE LAYER
%% =========================

class AuthService {
    +validatePassword() void
    +ensureEmailAvailable() void
    +register() Customer
    +login() User
    +logout() void
    +hashPassword() String
    +loadUsers() List
    +saveUsers() void
}

class MovieService {
    -List movies
    -MovieFileStore fileStore
    +addMovie() void
    +getAllMovies() List
    +searchMovies() List
    +updateMovie() void
    +deleteMovie() boolean
}

class ScreeningService {
    -List screenings
    -ScreeningFileStore fileStore
    +addScreening() void
    +getAllScreenings() List
    +approveScreening() boolean
    +rejectScreening() boolean
    +updateScreening() void
    +deleteScreening() boolean
}

class SeatService {
    -Path seatsFile
    +getSeatsForScreening() List
    +reserveSeats() void
    +releaseSeats() void
    +getAvailableSeatCount() int
}

class RefundRequestService {
    -PaymentFileStore paymentFileStore
    +requestRefund() RefundRequest
    +approveRequest() void
    +rejectRequest() void
    +getPendingRequests() List
}

class MovieFileStore {
    +loadMovies() List
    +saveMovies() void
}

class ScreeningFileStore {
    +loadScreenings() List
    +saveScreenings() void
}

class PaymentFileStore {
    +saveBooking() void
    +savePayment() void
    +saveTicket() void
    +loadBookingsForCustomer() List
    +markBookingAndPaymentRefunded() void
}

MovieService --> MovieFileStore
MovieService --> Movie

ScreeningService --> ScreeningFileStore
ScreeningService --> Screening

SeatService --> Seat

RefundRequestService --> PaymentFileStore
PaymentFileStore ..> Payment : refunds

AuthService ..> User
AuthService ..> DuplicateEmailException : throws
AuthService ..> InvalidCredentialsException : throws
AuthService ..> WeakPasswordException : throws

%% =========================
%% PAYMENT SUBSYSTEM
%% =========================

class PaymentStrategy {
    <<interface>>
    +getMethodName() String
    +validate() void
    +pay() boolean
}

class CardPaymentStrategy {
    -String cardNumber
    -String cardType
    +validate() void
    +pay() boolean
}

class QrPaymentStrategy {
    -String referenceCode
    -boolean verified
    +validate() void
    +pay() boolean
}

PaymentStrategy <|.. CardPaymentStrategy
PaymentStrategy <|.. QrPaymentStrategy

class CheckoutFacade {
    -PaymentFileStore fileStore
    -SeatService seatService
    -MovieService movieService
    -ScreeningService screeningService
    +completeCheckout() CheckoutResult
}

class CheckoutRequest {
    <<record>>
    -User customer
    -Movie movie
    -Screening screening
    -List selectedSeats
}

class CheckoutResult {
    <<record>>
    -CheckoutRequest request
    -Booking booking
    -Payment payment
    -Ticket ticket
}

CheckoutFacade --> PaymentFileStore
CheckoutFacade --> SeatService
CheckoutFacade --> MovieService
CheckoutFacade --> ScreeningService
CheckoutFacade ..> PaymentStrategy
CheckoutFacade ..> SeatUnavailableException : throws
CheckoutFacade ..> InvalidPaymentException : throws
PaymentStrategy ..> InvalidPaymentException : throws

class PaymentScreen
class CardPaymentDialog
class QrPaymentDialog

PaymentScreen --> CheckoutFacade
PaymentScreen ..> CardPaymentDialog : opens
PaymentScreen ..> QrPaymentDialog : opens
PaymentScreen ..> SeatUnavailableException : catches
PaymentScreen ..> InvalidPaymentException : catches
CardPaymentDialog ..> CardPaymentStrategy
CardPaymentDialog ..> InvalidPaymentException : catches
QrPaymentDialog ..> QrPaymentStrategy
QrPaymentDialog ..> InvalidPaymentException : catches

CheckoutRequest --> User
CheckoutRequest --> Movie
CheckoutRequest --> Screening
CheckoutRequest --> Seat

CheckoutResult --> CheckoutRequest
CheckoutResult --> Booking
CheckoutResult --> Payment
CheckoutResult --> Ticket

%% =========================
%% CUSTOMER UI
%% =========================

class CustomerContext {
    -String customerId
    -String customerName
    -MovieItem selectedMovie
    -ScreeningItem selectedScreening
    -List selectedSeats
    -List bookings
}

class CustomerDashboard
class BrowseMovies
class MovieDetail
class SeatSelection
class BookingSummary
class MyBookings
class MyProfile

CustomerDashboard --> CustomerContext
BrowseMovies --> CustomerContext
MovieDetail --> CustomerContext
SeatSelection --> CustomerContext
BookingSummary --> CustomerContext
MyBookings --> CustomerContext
MyProfile --> CustomerContext

MovieDetail --> SeatService
SeatSelection --> SeatService
BookingSummary --> SeatService

BookingSummary ..> CheckoutFacade
BookingSummary ..> CheckoutRequest
BookingSummary ..> PaymentScreen : opens
MyBookings --> PaymentFileStore
MyBookings --> RefundRequestService
MyProfile ..> AuthService
MyProfile ..> DuplicateEmailException : catches
MyProfile ..> WeakPasswordException : catches

%% =========================
%% ORGANIZER UI
%% =========================

class OrganizerContext {
    -String organizerId
    -EventOrganizer organizer
}

class OrganizerDashboard
class ManageMovies
class AddEditMovie
class ManageScreenings
class AddEditScreening
class MovieCard

OrganizerDashboard --> OrganizerContext
ManageMovies --> OrganizerContext
AddEditMovie --> OrganizerContext
ManageScreenings --> OrganizerContext
AddEditScreening --> OrganizerContext

OrganizerContext --> MovieService
OrganizerContext --> ScreeningService

AddEditMovie --> Movie
AddEditScreening --> Screening
ManageMovies ..> MovieCard

%% =========================
%% ADMIN UI
%% =========================

class AdminDashboard
class ApproveScreening
class ManageUsers
class EditUserDialog
class Refund

AdminDashboard --> MovieService
AdminDashboard --> ScreeningService
AdminDashboard --> RefundRequestService

ApproveScreening --> ScreeningService
ApproveScreening --> MovieService

ManageUsers --> User
EditUserDialog --> User
EditUserDialog ..> AuthService
EditUserDialog ..> DuplicateEmailException : catches
EditUserDialog ..> WeakPasswordException : catches

Refund --> RefundRequestService
Refund --> PaymentFileStore
Refund --> MovieService
Refund --> ScreeningService

%% =========================
%% AUTHENTICATION AND APP
%% =========================

class Main
class Login
class Register
class DashboardFactory

Main ..> Login : creates
Login ..> AuthService
Login ..> InvalidCredentialsException : catches
Register ..> AuthService
Register ..> DuplicateEmailException : catches
Register ..> WeakPasswordException : catches

DashboardFactory ..> AdminDashboard : creates
DashboardFactory ..> CustomerDashboard : creates
DashboardFactory ..> OrganizerDashboard : creates
DashboardFactory ..> User

%% =========================
%% PERSISTENCE
%% =========================

note for MovieFileStore "File-based movie storage"
note for ScreeningFileStore "File-based screening storage"
note for PaymentFileStore "File-based booking, payment and ticket storage"
note for SeatService "File-based seat reservation storage"
```
