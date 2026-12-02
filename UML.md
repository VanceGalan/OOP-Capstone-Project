# UML Class Diagram

Source snapshot: 2026-12-03. This diagram covers the 69 named types found in the 62 Java files under src/, including named nested records. All source fields and methods are listed. Record components are shown as private final fields together with their generated accessors and canonical constructor. javax.swing.JDialog appears only as an external superclass reference; its members are not expanded.

Legend: + public, - private, # protected, ~ package-private, and $ static. Inheritance arrows represent extends; dotted inheritance arrows represent implements. Solid association arrows come from typed fields. Dashed arrows labeled String key represent logical links stored as IDs. Their multiplicities summarize application-level records and are not database constraints. No aggregation or composition diamonds are shown because the source does not establish shared part ownership or lifecycle.

Anonymous Swing listener implementations are not named source types and are not separate nodes.

```mermaid
classDiagram
  class Main["Main"] {
    +main(args: String[]): void$
  }
  class Admin["model.Admin"] {
    +Admin(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, status: String)
    +Admin(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, birthdate: LocalDate, status: String)
  }
  class Booking["model.Booking"] {
    -bookingId: String
    -customerId: String
    -screeningId: String
    -bookingDate: Date
    -status: String
    +Booking(bookingId: String, customerId: String, screeningId: String, bookingDate: Date, status: String)
    +confirmBooking(): void
    +getBookingId(): String
    +setBookingId(bookingId: String): void
    +getCustomerId(): String
    +setCustomerId(customerId: String): void
    +getScreeningId(): String
    +setScreeningId(screeningId: String): void
    +getBookingDate(): Date
    +setBookingDate(bookingDate: Date): void
    +getStatus(): String
    +setStatus(status: String): void
  }
  class Customer["model.Customer"] {
    +Customer(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, status: String)
    +Customer(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, birthdate: LocalDate, status: String)
  }
  class EventOrganizer["model.EventOrganizer"] {
    +EventOrganizer(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, status: String)
    +EventOrganizer(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, birthdate: LocalDate, status: String)
  }
  class Movie["model.Movie"] {
    -movieId: String
    -title: String
    -genre: String
    -durationMins: int
    -mtrcbRating: String
    -description: String
    -poster: String
    +Movie(movieId: String, title: String, genre: String, durationMins: int, mtrcbRating: String, description: String, poster: String)
    +getMovieId(): String
    +setMovieId(movieId: String): void
    +getTitle(): String
    +setTitle(title: String): void
    +getGenre(): String
    +setGenre(genre: String): void
    +getDurationMins(): int
    +setDurationMins(durationMins: int): void
    +getMtrcbRating(): String
    +setMtrcbRating(mtrcbRating: String): void
    +getDescription(): String
    +setDescription(description: String): void
    +getPoster(): String
    +setPoster(poster: String): void
  }
  class Payable["model.Payable"] {
    <<interface>>
    +processPay(): boolean
    +refundPay(): boolean
  }
  class Payment["model.Payment"] {
    -paymentId: String
    -bookingId: String
    -amount: double
    -method: String
    -status: String
    +Payment(paymentId: String, bookingId: String, amount: double, method: String, status: String)
    +processPay(): boolean
    +refundPay(): boolean
    +getPaymentId(): String
    +setPaymentId(paymentId: String): void
    +getBookingId(): String
    +setBookingId(bookingId: String): void
    +getAmount(): double
    +setAmount(amount: double): void
    +getMethod(): String
    +setMethod(method: String): void
    +getStatus(): String
    +setStatus(status: String): void
  }
  class RefundRequest["model.RefundRequest"] {
    +PENDING: String$
    +APPROVED: String$
    +REJECTED: String$
    -requestId: String
    -bookingId: String
    -customerId: String
    -amount: double
    -status: String
    -reason: String
    -requestedAt: LocalDateTime
    +RefundRequest(requestId: String, bookingId: String, customerId: String, amount: double, status: String, reason: String, requestedAt: LocalDateTime)
    +getRequestId(): String
    +setRequestId(requestId: String): void
    +getBookingId(): String
    +setBookingId(bookingId: String): void
    +getCustomerId(): String
    +setCustomerId(customerId: String): void
    +getAmount(): double
    +setAmount(amount: double): void
    +getStatus(): String
    +setStatus(status: String): void
    +getReason(): String
    +setReason(reason: String): void
    +getRequestedAt(): LocalDateTime
    +setRequestedAt(requestedAt: LocalDateTime): void
  }
  class Screening["model.Screening"] {
    -screeningId: String
    -movieId: String
    -showDateTime: LocalDateTime
    -cinemaHall: String
    -price: double
    -status: String
    -organizerId: String
    -rejectionReason: String
    +Screening(screeningId: String, movieId: String, showDateTime: LocalDateTime, price: double, status: String)
    +Screening(screeningId: String, movieId: String, showDateTime: LocalDateTime, cinemaHall: String, price: double, status: String)
    +Screening(screeningId: String, movieId: String, showDateTime: LocalDateTime, cinemaHall: String, price: double, status: String, organizerId: String)
    +Screening(screeningId: String, movieId: String, showDateTime: LocalDateTime, cinemaHall: String, price: double, status: String, organizerId: String, rejectionReason: String)
    +getFormattedDateTime(): String
    +getShowDateTime(): LocalDateTime
    +setShowDateTime(showDateTime: LocalDateTime): void
    +getScreeningId(): String
    +setScreeningId(screeningId: String): void
    +getMovieId(): String
    +setMovieId(movieId: String): void
    +getCinemaHall(): String
    +setCinemaHall(cinemaHall: String): void
    +getPrice(): double
    +setPrice(price: double): void
    +getStatus(): String
    +setStatus(status: String): void
    +getOrganizerId(): String
    +setOrganizerId(organizerId: String): void
    +getRejectionReason(): String
    +setRejectionReason(rejectionReason: String): void
  }
  class Seat["model.Seat"] {
    -seatId: String
    -screeningId: String
    -rowLetter: char
    -seatNumber: int
    -isReserved: boolean
    +Seat()
    +Seat(seatId: String, screeningId: String, rowLetter: char, seatNumber: int, isReserved: boolean)
    +reserveSeat(): boolean
    +releaseSeat(): void
    +getSeatLabel(): String
    +getSeatId(): String
    +setSeatId(seatId: String): void
    +getScreeningId(): String
    +setScreeningId(screeningId: String): void
    +getRowLetter(): char
    +setRowLetter(rowLetter: char): void
    +getSeatNumber(): int
    +setSeatNumber(seatNumber: int): void
    +isReserved(): boolean
    +setReserved(reserved: boolean): void
  }
  class Ticket["model.Ticket"] {
    -ticketId: String
    -bookingId: String
    -qrCode: String
    -cinemaHall: String
    -issuedAt: Date
    +Ticket(ticketId: String, bookingId: String, qrCode: String, cinemaHall: String, issuedAt: Date)
    +generateQRCode(): String
    +saveTicketToFile(): void
    -sanitizePipe(value: String): String
    +getTicketId(): String
    +setTicketId(ticketId: String): void
    +getBookingId(): String
    +setBookingId(bookingId: String): void
    +getQrCode(): String
    +setQrCode(qrCode: String): void
    +getCinemaHall(): String
    +setCinemaHall(cinemaHall: String): void
    +getIssuedAt(): Date
    +setIssuedAt(issuedAt: Date): void
  }
  class User["model.User"] {
    <<abstract>>
    -userId: String
    -firstName: String
    -lastName: String
    -email: String
    -passwordHash: String
    -birthdate: LocalDate
    -status: String
    +User(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, status: String)
    +User(userId: String, firstName: String, lastName: String, email: String, passwordHash: String, birthdate: LocalDate, status: String)
    +getUserId(): String
    +setUserId(userId: String): void
    +getFirstName(): String
    +setFirstName(firstName: String): void
    +getLastName(): String
    +setLastName(lastName: String): void
    +getEmail(): String
    +setEmail(email: String): void
    +getPasswordHash(): String
    +setPasswordHash(passwordHash: String): void
    +getBirthdate(): LocalDate
    +setBirthdate(birthdate: LocalDate): void
    +getStatus(): String
    +setStatus(status: String): void
    +getFullName(): String
    +getAge(): int
  }
  class AuthService["service.AuthService"] {
    -USERS_FILE: Path$
    -currentUser: User$
    +MIN_PASSWORD_LENGTH: int$
    +register(firstName: String, lastName: String, email: String, plainPassword: String, birthdate: LocalDate): Customer$
    +login(email: String, plainPassword: String): User$
    +getCurrentUser(): User$
    +refreshCurrentUser(updatedUser: User): void$
    +logout(): void$
    +loadUsers(): List~User~$
    +saveUsers(users: List~User~): void$
    -ensureSeededFile(): void$
    -generateNextUserId(users: List~User~): String$
    +hashPassword(plainPassword: String): String$
    -safe(value: String): String$
  }
  class MovieFileStore["service.MovieFileStore"] {
    -DEFAULT_MOVIES_FILE: Path$
    -moviesFile: Path
    +MovieFileStore()
    +MovieFileStore(moviesFile: Path)
    +loadMovies(): List~Movie~
    +saveMovies(movies: List~Movie~): void
    -safe(value: String): String
  }
  class MovieService["service.MovieService"] {
    -movies: List~Movie~
    -fileStore: MovieFileStore
    +MovieService()
    +MovieService(fileStore: MovieFileStore)
    +generateNextMovieId(): String
    +addMovie(movie: Movie): void
    +getAllMovies(): List~Movie~
    +getMovieById(movieId: String): Movie
    +searchMovies(query: String): List~Movie~
    +updateMovie(updatedMovie: Movie): void
    +deleteMovie(movieId: String): boolean
    +movieExists(movieId: String): boolean
    -validateMovie(movie: Movie): void
    -isBlank(value: String): boolean
    -containsIgnoreCase(field: String, normalizedQuery: String): boolean
    -persist(): void
  }
  class RefundRequestService["service.RefundRequestService"] {
    -FILE: Path$
    -paymentFileStore: PaymentFileStore
    +RefundRequestService()
    +RefundRequestService(paymentFileStore: PaymentFileStore)
    +requestRefund(bookingId: String, customerId: String, amount: double, reason: String): RefundRequest
    +getPendingRequests(): List~RefundRequest~
    +getPendingRequestCount(): int
    +approveRequest(requestId: String): void
    -findByRequestId(requestId: String): RefundRequest
    +rejectRequest(requestId: String): void
    -updateStatus(requestId: String, newStatus: String): void
    -loadRequests(): List~RefundRequest~
    -saveRequests(requests: List~RefundRequest~): void
    -nextRequestId(requests: List~RefundRequest~): String
    -clean(value: String): String$
    +findByBookingId(bookingId: String): RefundRequest
  }
  class ScreeningFileStore["service.ScreeningFileStore"] {
    -DEFAULT_SCREENINGS_FILE: Path$
    -DATE_TIME_FORMAT: DateTimeFormatter$
    -screeningsFile: Path
    +ScreeningFileStore()
    +ScreeningFileStore(screeningsFile: Path)
    +loadScreenings(): List~Screening~
    +saveScreenings(screenings: List~Screening~): void
    -safe(value: String): String
  }
  class ScreeningService["service.ScreeningService"] {
    +STATUS_PENDING: String$
    +STATUS_APPROVED: String$
    +STATUS_REJECTED: String$
    -BY_SHOW_TIME: Comparator~Screening~$
    -screenings: List~Screening~
    -fileStore: ScreeningFileStore
    +ScreeningService()
    +ScreeningService(fileStore: ScreeningFileStore)
    +generateNextScreeningId(): String
    +addScreening(screening: Screening): void
    +seedScreening(screening: Screening): void
    +getAllScreenings(): List~Screening~
    +getScreeningById(screeningId: String): Screening
    +getScreeningsByMovie(movieId: String): List~Screening~
    +getScreeningsForMovie(movie: Movie): List~Screening~
    +getScreeningsForMovie(movieId: String): List~Screening~
    +getApprovedScreenings(): List~Screening~
    +getPendingScreenings(): List~Screening~
    +getScreeningsByOrganizer(organizerId: String): List~Screening~
    +getPendingCount(): int
    +getPendingCountByOrganizer(organizerId: String): int
    +getUpcomingScreeningsByMovie(movieId: String): List~Screening~
    +hasUpcomingScreenings(movieId: String): boolean
    +updateScreening(updatedScreening: Screening): void
    +deleteScreening(screeningId: String): boolean
    +deleteScreeningsByMovie(movieId: String): int
    +approveScreening(screeningId: String): boolean
    +rejectScreening(screeningId: String, reason: String): boolean
    -validateScreeningFields(screening: Screening, excludeScreeningId: String): void
    -hasHallTimeConflict(cinemaHall: String, showDateTime: LocalDateTime, excludeScreeningId: String): boolean
    -findIndexById(screeningId: String): int
    -isApprovedAndUpcoming(screening: Screening, now: LocalDateTime): boolean
    -isBlank(value: String): boolean
    -persist(): void
  }
  class SeatService["service.SeatService"] {
    +ROWS: char[]$
    +SEATS_PER_ROW: int$
    +TOTAL_SEATS: int$
    -DEFAULT_SEATS_FILE: Path$
    -seatsFile: Path
    +SeatService()
    +SeatService(seatsFile: Path)
    +getSeatsForScreening(screeningId: String): List~Seat~
    +getReservedSeatLabels(screeningId: String): Set~String~
    +getAvailableSeatCount(screeningId: String): int
    +findAlreadyReservedLabels(screeningId: String, requestedSeats: List~Seat~): List~String~
    +toSeatObjects(screeningId: String, seatLabels: List~String~): List~Seat~
    +reserveSeats(seats: List~Seat~): void
    +releaseSeats(screeningId: String, seatLabels: List~String~): void
    +buildSeatId(rowLetter: char, seatNumber: int): String$
    +toSeatLabel(rowLetter: char, seatNumber: int): String$
    +normalizeLabel(label: String): String$
    +compareSeatLabels(first: String, second: String): int$
    -loadAllSeats(): List~Seat~
    -upsertSeatLine(lines: List~String~, seat: Seat): void
    -samePhysicalSeat(existing: Seat, target: Seat): boolean
    -ensureSeatId(seat: Seat): void
    -parseSeatLine(line: String): Seat
    -formatSeatLine(seat: Seat): String
    -readLines(): List~String~
    -writeLines(lines: List~String~): void
    -parseSeatNumber(value: String): int$
    -isBlank(value: String): boolean$
    -safe(value: String): String$
  }
  class CardPaymentStrategy["service.payment.CardPaymentStrategy"] {
    -cardType: String
    -cardNumber: String
    -expMonth: int
    -expYear: int
    -cvv: String
    -firstName: String
    -lastName: String
    -city: String
    -phone: String
    +CardPaymentStrategy(cardType: String, cardNumber: String, expMonth: int, expYear: int, cvv: String, firstName: String, lastName: String, city: String, phone: String)
    +getMethodName(): String
    +validateFields(): Map~String, String~
    +formatErrorSummary(errors: Map~String, String~): String$
    +validate(): void
    +pay(amount: double): boolean
    +getCardType(): String
    +getCardNumber(): String
    +getExpMonth(): int
    +getExpYear(): int
    +getFirstName(): String
    +getLastName(): String
    +getCity(): String
    +getPhone(): String
  }
  class CheckoutFacade["service.payment.CheckoutFacade"] {
    -fileStore: PaymentFileStore
    -seatService: SeatService
    -movieService: MovieService
    -screeningService: ScreeningService
    +CheckoutFacade(movieService: MovieService, screeningService: ScreeningService, seatService: SeatService)
    +completeCheckout(request: CheckoutRequest, strategy: PaymentStrategy): CheckoutResult
    -validateRequest(request: CheckoutRequest, strategy: PaymentStrategy): void
    -validateSeatsAvailable(request: CheckoutRequest): void
    -finalizeCheckout(request: CheckoutRequest, strategy: PaymentStrategy, totalAmount: double): CheckoutResult
    -createConfirmedBooking(request: CheckoutRequest, now: Date): Booking
    -createProcessedPayment(booking: Booking, strategy: PaymentStrategy, totalAmount: double): Payment
    -createIssuedTicket(request: CheckoutRequest, booking: Booking, now: Date): Ticket
    -validateCurrentCatalog(request: CheckoutRequest): void
  }
  class CheckoutRequest["service.payment.CheckoutRequest"] {
    <<record>>
    +BOOKING_FEE_PER_TICKET: double$
    -customer: User
    -movie: Movie
    -screening: Screening
    -selectedSeats: List~Seat~
    +customer(): User
    +movie(): Movie
    +screening(): Screening
    +selectedSeats(): List~Seat~
    +CheckoutRequest(customer: User, movie: Movie, screening: Screening, selectedSeats: List~Seat~)
  }
  class CheckoutResult["service.payment.CheckoutResult"] {
    <<record>>
    -request: CheckoutRequest
    -booking: Booking
    -payment: Payment
    -ticket: Ticket
    +request(): CheckoutRequest
    +booking(): Booking
    +payment(): Payment
    +ticket(): Ticket
    +CheckoutResult(request: CheckoutRequest, booking: Booking, payment: Payment, ticket: Ticket)
  }
  class PaymentFileStore["service.payment.PaymentFileStore"] {
    -BOOKINGS_FILE: Path$
    -PAYMENTS_FILE: Path$
    -TICKETS_FILE: Path$
    -DATE_FMT: DateTimeFormatter$
    -seatService: SeatService
    +PaymentFileStore()
    +PaymentFileStore(seatService: SeatService)
    +nextBookingId(): String
    +nextPaymentId(): String
    +nextTicketId(): String
    +saveBooking(booking: Booking, seatLabels: String): void
    +savePayment(payment: Payment): void
    +saveTicket(ticket: Ticket): void
    +findTicketByBookingId(bookingId: String): StoredTicket
    +saveReservedSeats(seats: List~Seat~): void
    -generateNextId(file: Path, prefix: String): String
    -formatDate(date: Date): String
    ~readLines(file: Path): List~String~$
    ~writeLines(file: Path, lines: List~String~): void$
    ~appendLine(file: Path, line: String): void$
    ~safe(value: String): String$
    +loadBookingsForCustomer(customerId: String): List~StoredBooking~
    +markBookingAndPaymentRefunded(bookingId: String): void
    -updateStatus(lines: List~String~, bookingId: String, idColumn: int, statusColumn: int, expectedStatus: String, newStatus: String, recordType: String): void
  }
  class StoredBooking["service.payment.PaymentFileStore.StoredBooking"] {
    <<record>>
    -bookingId: String
    -customerId: String
    -screeningId: String
    -seats: List~String~
    -status: String
    -amount: double
    +bookingId(): String
    +customerId(): String
    +screeningId(): String
    +seats(): List~String~
    +status(): String
    +amount(): double
    +StoredBooking(bookingId: String, customerId: String, screeningId: String, seats: List~String~, status: String, amount: double)
  }
  class StoredTicket["service.payment.PaymentFileStore.StoredTicket"] {
    <<record>>
    -ticketId: String
    -bookingId: String
    -qrCode: String
    -cinemaHall: String
    -issuedAt: String
    +ticketId(): String
    +bookingId(): String
    +qrCode(): String
    +cinemaHall(): String
    +issuedAt(): String
    +StoredTicket(ticketId: String, bookingId: String, qrCode: String, cinemaHall: String, issuedAt: String)
  }
  class PaymentStrategy["service.payment.PaymentStrategy"] {
    <<interface>>
    +getMethodName(): String
    +validate(): void
    +pay(amount: double): boolean
  }
  class QrPaymentStrategy["service.payment.QrPaymentStrategy"] {
    -referenceCode: String
    -verified: boolean
    +QrPaymentStrategy(referenceCode: String, verified: boolean)
    +generateReferenceCode(): String$
    +getMethodName(): String
    +validate(): void
    +pay(amount: double): boolean
    +getReferenceCode(): String
  }
  class SavedCardStore["service.payment.SavedCardStore"] {
    -SAVED_CARDS_FILE: Path$
    +loadForUser(userId: String): SavedCard$
    +saveForUser(userId: String, card: CardPaymentStrategy): void$
    +deleteForUser(userId: String): void$
    -loadAll(): List~SavedCard~$
    -writeAll(cards: List~SavedCard~): void$
  }
  class SavedCard["service.payment.SavedCardStore.SavedCard"] {
    <<record>>
    -userId: String
    -cardType: String
    -cardNumber: String
    -expMonth: int
    -expYear: int
    -firstName: String
    -lastName: String
    -city: String
    -phone: String
    +userId(): String
    +cardType(): String
    +cardNumber(): String
    +expMonth(): int
    +expYear(): int
    +firstName(): String
    +lastName(): String
    +city(): String
    +phone(): String
    +SavedCard(userId: String, cardType: String, cardNumber: String, expMonth: int, expYear: int, firstName: String, lastName: String, city: String, phone: String)
  }
  class DashboardFactory["ui.DashboardFactory"] {
    -MOVIE_SERVICE: MovieService$
    -SCREENING_SERVICE: ScreeningService$
    -REFUND_REQUEST_SERVICE: RefundRequestService$
    +createDashboard(user: User): JPanel$
    +getDashboardTitle(user: User): String$
    -logoutToLogin(): void$
  }
  class AdminDashboard["ui.admin.AdminDashboard"] {
    -mainPanel: JPanel
    -bannerPanel: JPanel
    -greetingLabel: JLabel
    -subtitleLabel: JLabel
    -pillPanel: JPanel
    -pendingPill: JLabel
    -refundPill: JLabel
    -cardsPanel: JPanel
    -card1Panel: JPanel
    -card1IconLabel: JLabel
    -card1TitleLabel: JLabel
    -card1SubtitleLabel: JLabel
    -card1OpenButton: JButton
    -card2Panel: JPanel
    -card2IconLabel: JLabel
    -card2TitleLabel: JLabel
    -card2SubtitleLabel: JLabel
    -card2OpenButton: JButton
    -card3Panel: JPanel
    -card3IconLabel: JLabel
    -card3TitleLabel: JLabel
    -card3SubtitleLabel: JLabel
    -card3OpenButton: JButton
    -logoutButton: JButton
    -movieService: MovieService
    -screeningService: ScreeningService
    -refundRequestService: RefundRequestService
    -onLogout: Runnable
    +AdminDashboard(admin: Admin, movieService: MovieService, screeningService: ScreeningService, refundRequestService: RefundRequestService, onLogout: Runnable)
    -styleActionButton(button: JButton): void
    -refreshSummary(): void
    -openRefundScreen(): void
    -showScreen(frame: JFrame, panel: JPanel, title: String): void
    -openApproveScreening(): void
    -openManageUsers(): void
    +getMainPanel(): JPanel
  }
  class ApproveScreening["ui.admin.ApproveScreening"] {
    -mainPanel: JPanel
    -cardsScrollPane: JScrollPane
    -cardsPanel: JPanel
    -card1Panel: JPanel
    -avatar1Label: JLabel
    -info1Panel: JPanel
    -title1Label: JLabel
    -subtitle1Label: JLabel
    -hall1Label: JLabel
    -buttons1Panel: JPanel
    -approve1Btn: JButton
    -reject1Btn: JButton
    -card2Panel: JPanel
    -avatar2Label: JLabel
    -title2Label: JLabel
    -subtitle2Label: JLabel
    -hall2Label: JLabel
    -buttons2Panel: JPanel
    -approve2Btn: JButton
    -reject2Btn: JButton
    -info2Panel: JPanel
    -movieService: MovieService
    -screeningService: ScreeningService
    -onBack: Runnable
    -onScreeningsChanged: Runnable
    +ApproveScreening(movieService: MovieService, screeningService: ScreeningService, onBack: Runnable, onScreeningsChanged: Runnable)
    +getMainPanel(): JPanel
    -buildUi(): void
    -renderPendingScreenings(): void
    -createScreeningCard(screening: Screening): JPanel
    -approve(screening: Screening): void
    -reject(screening: Screening): void
    -findOrganizerName(organizerId: String): String
    -initials(name: String): String
    -tintTowardWhite(color: Color): Color
    -notifyScreeningsChanged(): void
    -showError(message: String): void
  }
  class EditUserDialog["ui.admin.EditUserDialog"] {
    -contentPane: JPanel
    -buttonOK: JButton
    -buttonCancel: JButton
    -firstNameLabel: JLabel
    -lastNameLabel: JLabel
    -firstNameField: JTextField
    -lastNameField: JTextField
    -emailLabel: JLabel
    -birthdateLabel: JLabel
    -emailField: JTextField
    -birthdateField: JTextField
    -roleLabel: JLabel
    -statusLabel: JLabel
    -roleCombo: JComboBox
    -statusCombo: JComboBox
    -resetTitleLabel: JLabel
    -tempPassField: JPasswordField
    -resetBtn: JButton
    -resetRowPanel: JPanel
    -users: List~User~
    -userIndex: int
    -originalUser: User
    -resetPasswordRequested: boolean
    -saved: boolean
    +EditUserDialog(owner: Window, users: List~User~, userIndex: int)
    -populateFields(): void
    -wireActions(): void
    -saveUser(): void
    -createUser(role: String, userId: String, firstName: String, lastName: String, email: String, passwordHash: String, birthdate: LocalDate, status: String): User
    -parseBirthdate(value: String): LocalDate
    -getRoleName(user: User): String
    -showError(message: String): void
    +isSaved(): boolean
    +getMainPanel(): JPanel
  }
  class ManageUsers["ui.admin.ManageUsers"] {
    -mainPanel: JPanel
    -cardsScrollPane: JScrollPane
    -cardsPanel: JPanel
    -onBack: Runnable
    -users: List~User~
    +ManageUsers(onBack: Runnable)
    +getMainPanel(): JPanel
    -buildUi(): void
    -createBanner(message: JLabel): JPanel
    -loadAndRenderUsers(): void
    -createUserCard(user: User, index: int): JPanel
    -createBadge(text: String, baseColor: Color): JLabel
    -editUser(index: int): void
    -getRoleName(user: User): String
    -statusColor(status: String): Color
    -getAvatarColor(user: User): Color
    -getInitials(user: User): String
    -tintTowardWhite(color: Color): Color
  }
  class Refund["ui.admin.Refund"] {
    -mainPanel: JPanel
    -emptyLabel: JLabel
    -cardsScrollPane: JScrollPane
    -cardsPanel: JPanel
    -refundService: RefundRequestService
    -movieService: MovieService
    -screeningService: ScreeningService
    -onBack: Runnable
    -onRequestsChanged: Runnable
    -paymentFileStore: PaymentFileStore
    +Refund(refundService: RefundRequestService, movieService: MovieService, screeningService: ScreeningService, onBack: Runnable, onRequestsChanged: Runnable)
    +getMainPanel(): JPanel
    -buildUi(): void
    -renderRequests(): void
    -createRequestCard(request: RefundRequest): JPanel
    -processRequest(request: RefundRequest): void
    -findCustomerName(customerId: String): String
    -findBookingDescription(request: RefundRequest): String
    -initials(name: String): String
    -escapeHtml(value: String): String
    -tintTowardWhite(color: Color): Color
  }
  class Login["ui.auth.Login"] {
    -mainPanel: JPanel
    -cardPanel: JPanel
    -titleLabel: JLabel
    -subtitleLabel: JLabel
    -emailLabel: JLabel
    -emailField: JTextField
    -passwordLabel: JLabel
    -passwordField: JPasswordField
    -errorLabel: JLabel
    -loginBtn: JButton
    -signupBtn: JButton
    +Login()
    -cardBorderHex(): String
    +getMainPanel(): JPanel
  }
  class Register["ui.auth.Register"] {
    -mainPanel: JPanel
    -cardPanel: JPanel
    -titleLabel: JLabel
    -subtitleLabel: JLabel
    -nameLabel: JLabel
    -nameRowPanel: JPanel
    -firstNameField: JTextField
    -lastNameField: JTextField
    -birthdayLabel: JLabel
    -birthdayRowPanel: JPanel
    -monthCombo: JComboBox~String~
    -dayCombo: JComboBox~String~
    -yearCombo: JComboBox~String~
    -emailLabel: JLabel
    -emailField: JTextField
    -passwordLabel: JLabel
    -passwordField: JPasswordField
    -termsCheckBox: JCheckBox
    -errorLabel: JLabel
    -createAccountBtn: JButton
    -alreadyAccountBtn: JButton
    +Register()
    -applyStyles(): void
    -styleInput(field: JTextField, placeholder: String): void
    -populateBirthdayPickers(): void
    -refreshDayOptions(): void
    -wireActions(): void
    -handleRegister(): void
    -navigateToLogin(): void
    -cardBorderHex(): String
    +getMainPanel(): JPanel
  }
  class BookingSummary["ui.customer.BookingSummary"] {
    -mainPanel: JPanel
    -context: CustomerContext
    -seatService: SeatService
    +BookingSummary(context: CustomerContext)
    +BookingSummary(context: CustomerContext, seatService: SeatService)
    +getMainPanel(): JPanel
    -buildUi(): void
    -buildSummaryCard(title: String, accent: String, screeningText: String, seats: List~String~, subtotal: double): JPanel
    -buildActionBar(movieItem: CustomerContext.MovieItem, screeningItem: CustomerContext.ScreeningItem, seats: List~String~, screeningText: String): JPanel
    -openPaymentScreen(movieItem: CustomerContext.MovieItem, screeningItem: CustomerContext.ScreeningItem, seatLabels: List~String~, screeningText: String): void
    -handleCheckoutSuccess(frame: JFrame, result: CheckoutResult, screeningText: String): void
    -buildCheckoutRequest(movieItem: CustomerContext.MovieItem, screeningItem: CustomerContext.ScreeningItem, seatLabels: List~String~): CheckoutRequest
    -resolveCustomer(): User
    -resolveMovie(item: CustomerContext.MovieItem): Movie
    -resolveScreening(item: CustomerContext.ScreeningItem, movie: Movie): Screening
    -formatScreeningText(screening: CustomerContext.ScreeningItem): String$
    -navigate(panel: JPanel, title: String, width: int, height: int): void
    -showFixedScreen(frame: JFrame, panel: JPanel, title: String, width: int, height: int): void$
    -showPackedScreen(frame: JFrame, panel: JPanel, title: String): void$
  }
  class BrowseMovies["ui.customer.BrowseMovies"] {
    -WINDOW_WIDTH: int$
    -WINDOW_HEIGHT: int$
    -activeGenre: String
    -mainPanel: JPanel
    -topRowPanel: JPanel
    -cardsGridPanel: JPanel
    -backBtn: JButton
    -searchField: JTextField
    -chipRowPanel: JPanel
    -filterPanel: JPanel
    -scrollPane: JScrollPane
    -context: CustomerContext
    +BrowseMovies(context: CustomerContext)
    +getMainPanel(): JPanel
    -createUIComponents(): void
    -buildUi(): void
    +refreshCards(): void
    -loadMoviesFromService(): List~CustomerContext.MovieItem~
    -toMovieItem(movie: Movie, index: int): CustomerContext.MovieItem
    -safeString(value: String, fallback: String): String
    -createMovieCard(movie: CustomerContext.MovieItem): JPanel
    -navigate(panel: JPanel, title: String, width: int, height: int): void
  }
  class CustomerContext["ui.customer.CustomerContext"] {
    -movieService: MovieService
    -screeningService: ScreeningService
    -customerId: String
    -customerName: String
    -email: String
    -birthdate: LocalDate
    -role: String
    -onLogout: Runnable
    -selectedMovie: MovieItem
    -selectedScreening: ScreeningItem
    -selectedSeats: List~String~
    -bookings: List~BookingItem~
    +CustomerContext(movieService: MovieService, screeningService: ScreeningService, customerId: String, customerName: String, onLogout: Runnable)
    +getMovieService(): MovieService
    +getScreeningService(): ScreeningService
    +getCustomerId(): String
    +getCustomerName(): String
    +setCustomerName(customerName: String): void
    +getEmail(): String
    +setEmail(email: String): void
    +getBirthdate(): LocalDate
    +setBirthdate(birthdate: LocalDate): void
    +getRole(): String
    +getAge(): int
    +isUnderEighteen(): boolean
    +getOnLogout(): Runnable
    +getSelectedMovie(): MovieItem
    +setSelectedMovie(selectedMovie: MovieItem): void
    +getSelectedScreening(): ScreeningItem
    +setSelectedScreening(selectedScreening: ScreeningItem): void
    +getSelectedSeats(): List~String~
    +setSelectedSeats(selectedSeats: List~String~): void
    +getBookings(): List~BookingItem~
    +addBooking(item: BookingItem): void
    +loadSavedBookings(paymentFileStore: PaymentFileStore, refundRequestService: RefundRequestService): void
  }
  class MovieItem["ui.customer.CustomerContext.MovieItem"] {
    <<record>>
    -id: String
    -title: String
    -genre: String
    -meta: String
    -rating: String
    -nextShowtime: String
    -showtimeCount: int
    -synopsis: String
    -accentHex: String
    -posterPath: String
    +id(): String
    +title(): String
    +genre(): String
    +meta(): String
    +rating(): String
    +nextShowtime(): String
    +showtimeCount(): int
    +synopsis(): String
    +accentHex(): String
    +posterPath(): String
    +MovieItem(id: String, title: String, genre: String, meta: String, rating: String, nextShowtime: String, showtimeCount: int, synopsis: String, accentHex: String, posterPath: String)
  }
  class ScreeningItem["ui.customer.CustomerContext.ScreeningItem"] {
    <<record>>
    -screeningId: String
    -movieId: String
    -movieTitle: String
    -showDateTime: LocalDateTime
    -displayDateTime: String
    -cinemaHall: String
    -price: double
    -seatsLeft: int
    -status: String
    -reservedSeats: List~String~
    +screeningId(): String
    +movieId(): String
    +movieTitle(): String
    +showDateTime(): LocalDateTime
    +displayDateTime(): String
    +cinemaHall(): String
    +price(): double
    +seatsLeft(): int
    +status(): String
    +reservedSeats(): List~String~
    +ScreeningItem(screeningId: String, movieId: String, movieTitle: String, showDateTime: LocalDateTime, displayDateTime: String, cinemaHall: String, price: double, seatsLeft: int, status: String, reservedSeats: List~String~)
  }
  class BookingItem["ui.customer.CustomerContext.BookingItem"] {
    <<record>>
    -bookingId: String
    -screeningId: String
    -movieTitle: String
    -screeningSummary: String
    -seats: List~String~
    -totalAmount: double
    -status: String
    +bookingId(): String
    +screeningId(): String
    +movieTitle(): String
    +screeningSummary(): String
    +seats(): List~String~
    +totalAmount(): double
    +status(): String
    +BookingItem(bookingId: String, screeningId: String, movieTitle: String, screeningSummary: String, seats: List~String~, totalAmount: double, status: String)
  }
  class CustomerDashboard["ui.customer.CustomerDashboard"] {
    -WINDOW_WIDTH: int$
    -WINDOW_HEIGHT: int$
    -mainPanel: JPanel
    -bannerPanel: JPanel
    -bottomPanel: JPanel
    -cardsPanel: JPanel
    -logoutButton: JButton
    -welcomeLabel: JLabel
    -subtitleLabel: JLabel
    -ticketsActiveButton: JButton
    -browseButton: JButton
    -bookingsButton: JButton
    -profileButton: JButton
    -avatarButton: JButton
    -context: CustomerContext
    +CustomerDashboard(context: CustomerContext)
    +getMainPanel(): JPanel
    -applyStyles(): void
    -getInitials(fullName: String): String
    -bindEvents(): void
    -extractInitials(name: String): String
    -styleCard(button: JButton, title: String, description: String): void
    -navigateTo(frame: JFrame, targetPanel: JPanel, title: String): void
  }
  class MovieDetail["ui.customer.MovieDetail"] {
    -INDIGO: Color$
    -BORDER_GRAY: Color$
    -mainPanel: JPanel
    -showtimeListPanel: JPanel
    -continueButton: JButton
    -context: CustomerContext
    -movie: CustomerContext.MovieItem
    -seatService: SeatService
    -chosenScreening: CustomerContext.ScreeningItem
    +MovieDetail(context: CustomerContext)
    +getMainPanel(): JPanel
    -buildUi(): void
    -loadShowtimes(): void
    -renderShowtimes(items: List~CustomerContext.ScreeningItem~): void
    -navigate(panel: JPanel, title: String, width: int, height: int): void
  }
  class MyBookings["ui.customer.MyBookings"] {
    -mainPanel: JPanel
    -topPanel: JPanel
    -scrollPane: JScrollPane
    -listPanel: JPanel
    -backBtn: JButton
    -titleLbl: JLabel
    -context: CustomerContext
    -refundRequestService: RefundRequestService
    -paymentFileStore: PaymentFileStore
    +MyBookings(context: CustomerContext)
    +getMainPanel(): JPanel
    -buildUi(): void
    -renderBookings(): void
    -createBookingCard(booking: CustomerContext.BookingItem, index: int): JPanel
    -createStatusPill(status: String): JPanel
    -tintTowardWhite(color: Color): Color
    -escapeHtml(value: String): String
    -cancelBooking(booking: CustomerContext.BookingItem, index: int): void
    -showTicketDetails(booking: CustomerContext.BookingItem): void
    +getTicketCount(): int
    -navigate(panel: JPanel, title: String, width: int, height: int): void
  }
  class MyProfile["ui.customer.MyProfile"] {
    -WINDOW_WIDTH: int$
    -WINDOW_HEIGHT: int$
    -secPanel: JPanel
    -profilePanel: JPanel
    -editProfilePanel: JPanel
    -changeEmailPanel: JPanel
    -changePassPanel: JPanel
    -mainPanel: JPanel
    -nameLbl: JLabel
    -detailsLbl: JLabel
    -editProfileLbl: JLabel
    -lastNameLbl: JLabel
    -ageLbl: JLabel
    -birthdateLbl: JLabel
    -firstNameLbl: JLabel
    -changeLbl: JLabel
    -newEmailLbl: JLabel
    -newPassLbl: JLabel
    -confirmPassLbl: JLabel
    -oldPassLbl: JLabel
    -updatedBdayLbl: JLabel
    -updatedAgeLbl: JLabel
    -firstNameField: JTextField
    -lastNameField: JTextField
    -ageField: JTextField
    -newEmailField: JTextField
    -oldPassField: JPasswordField
    -newPassField: JPasswordField
    -confirmPassField: JPasswordField
    -saveProfileBtn: JButton
    -saveEmailBtn: JButton
    -savePassBtn: JButton
    -backButton: JButton
    -editProfileBtn: JButton
    -editEmailBtn: JButton
    -editPassBtn: JButton
    -yearCombo: JComboBox~String~
    -dayCombo: JComboBox~String~
    -monthCombo: JComboBox~String~
    -context: CustomerContext
    +MyProfile()
    +MyProfile(context: CustomerContext)
    +getMainPanel(): JPanel
    -applyStyles(): void
    -setPanelEnabled(c: Container, enabled: boolean): void
    -initCombos(): void
    -refreshDays(): void
    -setDateCombos(date: LocalDate): void
    -getDateFromCombos(): LocalDate
    -syncAgeFromDate(): void
    -currentUserRecord(users: List~User~): User
    -loadUserData(): void
    -bindEvents(): void
    -showError(msg: String): void
    -returnToDashboard(): void
  }
  class SeatSelection["ui.customer.SeatSelection"] {
    -mainPanel: JPanel
    -topBarPanel: JPanel
    -backBtn: JButton
    -headerInfoPanel: JPanel
    -movieTitleLbl: JLabel
    -screeningMetaLbl: JLabel
    -centerPanel: JPanel
    -screenHeaderPanel: JPanel
    -screenBannerLbl: JLabel
    -legendPanel: JPanel
    -availableLegendLbl: JLabel
    -selectedLegendLbl: JLabel
    -reservedLegendLbl: JLabel
    -seatScrollPane: JScrollPane
    -seatsGridPanel: JPanel
    -summaryPanel: JPanel
    -summaryInfoPanel: JPanel
    -selectedSeatsLbl: JLabel
    -subtotalLbl: JLabel
    -continueBtn: JButton
    -context: CustomerContext
    -seatService: SeatService
    -screening: CustomerContext.ScreeningItem
    -pickedSeats: List~String~
    +SeatSelection(context: CustomerContext)
    +SeatSelection(context: CustomerContext, seatService: SeatService)
    +getMainPanel(): JPanel
    -applyStyles(): void
    -styleHeader(): void
    -styleScreenAndLegend(): void
    -styleLegendItem(label: JLabel, fill: Color, border: Color): void
    -styleSeatContainer(): void
    -styleSummaryCard(): void
    -styleContinueButton(enabled: boolean): void
    -populateHeader(): void
    -wireActions(): void
    -loadSeatMap(): void
    -showEmptySeatState(): void
    -collectPreviouslyPickedSeats(): Set~String~
    -createSeatButton(seat: Seat, preselected: boolean): JToggleButton
    -styleReservedSeatButton(seatBtn: JToggleButton): void
    -styleAvailableSeatButton(seatBtn: JToggleButton, selected: boolean): void
    -handleSeatToggle(seatBtn: JToggleButton, seatCode: String): void
    -updateSummary(): void
    -handleContinue(): void
    -findConflictsInFile(): List~String~
    -navigate(panel: JPanel, title: String, width: int, height: int): void
    -extractScreening(context: CustomerContext): CustomerContext.ScreeningItem$
    -borderColor(): Color$
    -reservedFill(): Color$
    -screenBannerFill(): Color$
    -disabledPrimaryFill(): Color$
    -blend(base: Color, accent: Color, baseWeight: double): Color$
    -clamp(value: int): int$
    -toHex(color: Color): String$
    -createSwatchIcon(fill: Color, border: Color): Icon$
  }
  class AddEditMovie["ui.organizer.AddEditMovie"] {
    -MTRCB_RATINGS: String[]$
    -mainPanel: JPanel
    -formCardPanel: JPanel
    -screenTitleLbl: JLabel
    -subtitleLbl: JLabel
    -fieldsGridPanel: JPanel
    -titleLbl: JLabel
    -genreLbl: JLabel
    -titleField: JTextField
    -durationLbl: JLabel
    -mtrcbLbl: JLabel
    -durationField: JTextField
    -mtrcbRatingCombo: JComboBox~String~
    -descriptionLbl: JLabel
    -descriptionScroll: JScrollPane
    -descriptionArea: JTextArea
    -posterLbl: JLabel
    -posterHintLbl: JLabel
    -posterRowPanel: JPanel
    -posterPreviewPanel: JPanel
    -posterPreviewLbl: JLabel
    -posterPathLbl: JLabel
    -choosePosterBtn: JButton
    -errorMsgLbl: JLabel
    -actionsPanel: JPanel
    -cancelBtn: JButton
    -deleteBtn: JButton
    -saveMovieBtn: JButton
    -noticeBannerPanel: JPanel
    -noticeLbl: JLabel
    -genreCombo: JComboBox~String~
    -context: OrganizerContext
    -movieToEdit: Movie
    -selectedPosterPath: String
    +AddEditMovie(context: OrganizerContext, movieToEdit: Movie)
    -initComponents(): void
    -populateForm(): void
    -bindEvents(): void
    -handleChoosePoster(): void
    -copyPosterToDataDirectory(sourcePath: String, movieId: String): String
    -updatePosterPreview(): void
    -handleSaveMovie(): void
    -handleDeleteCurrentMovie(): void
    -navigateBack(): void
    +getMainPanel(): JPanel
  }
  class AddEditScreening["ui.organizer.AddEditScreening"] {
    -HALL_OPTIONS: String[]$
    -TIME_OPTIONS: String[]$
    -TIME_FORMAT: DateTimeFormatter$
    -PREVIEW_FORMAT: DateTimeFormatter$
    -mainPanel: JPanel
    -formCardPanel: JPanel
    -screenTitleLbl: JLabel
    -subtitleLbl: JLabel
    -rejectionBannerPanel: JPanel
    -rejectionReasonLbl: JLabel
    -fieldsGridPanel: JPanel
    -movieLbl: JLabel
    -hallLbl: JLabel
    -movieCombo: JComboBox~MovieOption~
    -cinemaHallCombo: JComboBox~String~
    -dateLbl: JLabel
    -timeLbl: JLabel
    -showDatePicker: JSpinner
    -timeCombo: JComboBox~String~
    -priceLbl: JLabel
    -previewTitleLbl: JLabel
    -priceField: JTextField
    -formattedPreviewLbl: JLabel
    -errorMsgLbl: JLabel
    -actionsPanel: JPanel
    -cancelBtn: JButton
    -saveScreeningBtn: JButton
    -context: OrganizerContext
    -screeningToEdit: Screening
    -viewOnly: boolean
    +AddEditScreening(context: OrganizerContext, screeningToEdit: Screening, viewOnly: boolean)
    -initComponents(): void
    -populateForm(): void
    -bindEvents(): void
    -updateDateTimePreview(): void
    -buildSelectedDateTime(): LocalDateTime
    -handleSaveScreening(): void
    -selectMovieOption(movieId: String): void
    -ensureComboContains(combo: JComboBox~String~, value: String): void
    -navigateBack(): void
    +getMainPanel(): JPanel
  }
  class MovieOption["ui.organizer.AddEditScreening.MovieOption"] {
    <<record>>
    -movieId: String
    -label: String
    +toString(): String
    +movieId(): String
    +label(): String
    -MovieOption(movieId: String, label: String)
  }
  class ManageMovies["ui.organizer.ManageMovies"] {
    -mainPanel: JPanel
    -headerPanel: JPanel
    -backBtn: JButton
    -titleLbl: JLabel
    -addMovieBtn: JButton
    -infoBannerPanel: JPanel
    -infoLbl: JLabel
    -emptyStatePanel: JPanel
    -emptyStateLbl: JLabel
    -moviesScroll: JScrollPane
    -cardsWrapperPanel: JPanel
    -cardsGridPanel: JPanel
    -warningPanel: JPanel
    -warningMsgLbl: JLabel
    -deleteAnywayBtn: JButton
    -keepMovieBtn: JButton
    -context: OrganizerContext
    -pendingDeleteMovie: Movie
    +ManageMovies(context: OrganizerContext)
    -initComponents(): void
    -bindEvents(): void
    +refreshMovieGrid(): void
    -handleEditMovie(movie: Movie): void
    -handleDeleteMovie(movie: Movie): void
    -confirmCascadeDelete(): void
    -clearPendingDelete(): void
    +getMainPanel(): JPanel
  }
  class ManageScreenings["ui.organizer.ManageScreenings"] {
    -mainPanel: JPanel
    -headerPanel: JPanel
    -backBtn: JButton
    -titleLbl: JLabel
    -addScreeningBtn: JButton
    -infoBannerPanel: JPanel
    -infoLbl: JLabel
    -emptyStatePanel: JPanel
    -emptyStateLbl: JLabel
    -screeningsScroll: JScrollPane
    -screeningsWrapperPanel: JPanel
    -screeningsListPanel: JPanel
    -noticeBannerPanel: JPanel
    -noticeLbl: JLabel
    -context: OrganizerContext
    +ManageScreenings(context: OrganizerContext)
    -initComponents(): void
    -bindEvents(): void
    +loadScreeningsList(): void
    -handlePrimaryAction(screening: Screening): void
    -handleDeleteScreening(screening: Screening, movieTitle: String): void
    +getMainPanel(): JPanel
  }
  class MovieCard["ui.organizer.MovieCard"] {
    -mainPanel: JPanel
    -posterPanel: JPanel
    -posterPreviewLbl: JLabel
    -titleRowPanel: JPanel
    -movieTitleLbl: JLabel
    -ratingBadgeLbl: JLabel
    -metaLbl: JLabel
    -descriptionLbl: JLabel
    -actionsPanel: JPanel
    -editBtn: JButton
    -deleteBtn: JButton
    +MovieCard(movie: Movie, onEdit: Runnable, onDelete: Runnable)
    -initComponents(movie: Movie): void
    -bindEvents(onEdit: Runnable, onDelete: Runnable): void
    +getMainPanel(): JPanel
  }
  class OrganizerContext["ui.organizer.OrganizerContext"] {
    -movieService: MovieService
    -screeningService: ScreeningService
    -organizerId: String
    -organizer: EventOrganizer
    -onLogout: Runnable
    +OrganizerContext(movieService: MovieService, screeningService: ScreeningService, organizerId: String, organizer: EventOrganizer, onLogout: Runnable)
    +getMovieService(): MovieService
    +getScreeningService(): ScreeningService
    +getOrganizer(): EventOrganizer
    +getOrganizerId(): String
    +getOrganizerFirstName(): String
    +logout(currentPanel: JPanel): void
    +navigateTo(currentPanel: JPanel, frameTitle: String, nextPanel: JPanel): void$
  }
  class OrganizerDashboard["ui.organizer.OrganizerDashboard"] {
    -mainPanel: JPanel
    -bannerPanel: JPanel
    -greetingLbl: JLabel
    -subtitleLbl: JLabel
    -pendingPillLbl: JLabel
    -cardsPanel: JPanel
    -manageMoviesCardBtn: JButton
    -manageScreeningsCardBtn: JButton
    -footerPanel: JPanel
    -logoutBtn: JButton
    -context: OrganizerContext
    +OrganizerDashboard(context: OrganizerContext)
    -initComponents(): void
    -styleActionCardButton(btn: JButton, icon: String, title: String, description: String): void
    -bindEvents(): void
    +refreshSummary(): void
    +getMainPanel(): JPanel
  }
  class OrganizerThemeHelper["ui.organizer.OrganizerThemeHelper"] {
    <<final>>
    -OrganizerThemeHelper()
    +tint(accent: Color, cardWeight: double): Color$
    +toHex(color: Color): String$
    +borderColor(): Color$
    +styleCardPanel(panel: JPanel): void$
    +styleBannerPanel(panel: JPanel, accent: Color): void$
    +styleHeroBanner(panel: JPanel): void$
    +styleInput(component: JComponent, placeholder: String): void$
    +stylePrimaryButton(btn: JButton, small: boolean): void$
    +styleSecondaryButton(btn: JButton, small: boolean): void$
    +styleDangerButton(btn: JButton, small: boolean): void$
    +styleOutlineDangerButton(btn: JButton, small: boolean): void$
    +styleStatusPill(badge: JLabel, accent: Color): void$
    +styleHeaderPill(pill: JLabel): void$
    +renderPosterPreview(container: JPanel, previewLbl: JLabel, movieTitle: String, posterPath: String, width: int, height: int): void$
    +selectPosterColor(seedText: String): Color$
    +escapeHtml(value: String): String$
    -applyButtonSizing(btn: JButton, small: boolean, flatStyle: String): void$
    -darken(color: Color, factor: double): Color$
    -clamp(value: int): int$
  }
  class ScreeningCard["ui.organizer.ScreeningCard"] {
    -mainPanel: JPanel
    -infoPanel: JPanel
    -movieTitleLbl: JLabel
    -detailsLbl: JLabel
    -reasonLbl: JLabel
    -statusBadgeLbl: JLabel
    -actionBtn: JButton
    -deleteBtn: JButton
    +ScreeningCard(screening: Screening, movieTitle: String, onPrimaryAction: Runnable, onDelete: Runnable)
    -initComponents(screening: Screening, movieTitle: String): void
    -bindEvents(onPrimaryAction: Runnable, onDelete: Runnable): void
    +getMainPanel(): JPanel
  }
  class ScreeningMovieGroup["ui.organizer.ScreeningMovieGroup"] {
    -mainPanel: JPanel
    -groupHeaderLbl: JLabel
    -cardsContainerPanel: JPanel
    +ScreeningMovieGroup(movieTitle: String, screeningCount: int)
    -initComponents(movieTitle: String, screeningCount: int): void
    +addScreeningCard(card: ScreeningCard): void
    +getMainPanel(): JPanel
  }
  class CardPaymentDialog["ui.payment.CardPaymentDialog"] {
    -contentPane: JPanel
    -cardFormPanel: JPanel
    -dialogTitleLabel: JLabel
    -amountSummaryLabel: JLabel
    -cardTypeLabel: JLabel
    -cardTypeCombo: JComboBox~String~
    -cardNumberLabel: JLabel
    -cardNumberField: JTextField
    -expiryCvvPanel: JPanel
    -expiryLabel: JLabel
    -cvvLabel: JLabel
    -expMonthCombo: JComboBox~String~
    -expYearCombo: JComboBox~String~
    -cvvPassField: JPasswordField
    -billingDivider: JSeparator
    -billingTitleLabel: JLabel
    -nameGridPanel: JPanel
    -firstNameLabel: JLabel
    -lastNameLabel: JLabel
    -firstNameField: JTextField
    -lastNameField: JTextField
    -contactGridPanel: JPanel
    -cityLabel: JLabel
    -phoneLabel: JLabel
    -billingCityField: JTextField
    -phoneField: JTextField
    -saveCardCheckBox: JCheckBox
    -errorLabel: JLabel
    -dialogActionsPanel: JPanel
    -backBtn: JButton
    -continueBtn: JButton
    -customer: User
    -totalAmount: double
    -confirmedStrategy: CardPaymentStrategy
    +CardPaymentDialog()
    +CardPaymentDialog(owner: Window, customer: User, totalAmount: double)
    -applyStyles(): void
    -populateDropdowns(): void
    -prefillValues(): void
    -wireActions(): void
    -handleContinue(): void
    -handleCancel(): void
    -clearFieldOutlines(): void
    -applyFieldOutlines(errors: Map~String, String~): void
    -parseComboInt(combo: JComboBox~String~): int
    -formatCardNumber(digits: String): String
    +getConfirmedStrategy(): CardPaymentStrategy
    +getMainPanel(): JPanel
  }
  class PaymentScreen["ui.payment.PaymentScreen"] {
    -mainPanel: JPanel
    -pageScroll: JScrollPane
    -scrollPanel: JPanel
    -movieOrderPanel: JPanel
    -customerDetailsPanel: JPanel
    -termsCheckBox: JCheckBox
    -paymentPanel: JPanel
    -customerDetailsLabel: JLabel
    -customerInfoLabel: JLabel
    -movieHeaderPanel: JPanel
    -orderDivider: JSeparator
    -orderTogglePanel: JPanel
    -orderDetailsPanel: JPanel
    -posterPanel: JPanel
    -posterLabel: JLabel
    -movieInfoPanel: JPanel
    -titlePanel: JPanel
    -metaGridPanel: JPanel
    -movieTitleLabel: JLabel
    -ratingBadgeLabel: JLabel
    -hallCaptionLabel: JLabel
    -showtimeCaptionLabel: JLabel
    -hallValueLabel: JLabel
    -showtimeValueLabel: JLabel
    -runtimeCaptionLabel: JLabel
    -seatsCaptionLabel: JLabel
    -runtimeValueLabel: JLabel
    -seatsValueLabel: JLabel
    -yourOrderLabel: JLabel
    -orderChevronLabel: JLabel
    -ticketItemLabel: JLabel
    -ticketItemAmountLabel: JLabel
    -orderInnerDivider: JSeparator
    -orderSubtotalCaptionLabel: JLabel
    -orderSubtotalAmountLabel: JLabel
    -orderFeeCaptionLabel: JLabel
    -orderFeeAmountLabel: JLabel
    -orderTotalCaptionLabel: JLabel
    -orderTotalAmountLabel: JLabel
    -totalsPanel: JPanel
    -paymentBodyPanel: JPanel
    -subtotalCaptionLabel: JLabel
    -subtotalValueLabel: JLabel
    -bookingFeeCaptionLabel: JLabel
    -bookingFeeValueLabel: JLabel
    -totalCaptionLabel: JLabel
    -totalValueLabel: JLabel
    -paymentMethodLabel: JLabel
    -methodRowPanel: JPanel
    -cardMethodToggle: JToggleButton
    -qrMethodToggle: JToggleButton
    -errorLabel: JLabel
    -actionRowPanel: JPanel
    -backBtn: JButton
    -makePaymentBtn: JButton
    -actionBalancePanel: JPanel
    -request: CheckoutRequest
    -checkoutFacade: CheckoutFacade
    -onBack: Runnable
    -onCheckoutSuccess: Consumer~CheckoutResult~
    -orderExpanded: boolean
    -orderAnimTimer: Timer
    -orderAnimProgress: double
    -orderFullHeight: int
    +PaymentScreen(request: CheckoutRequest, onBack: Runnable, onCheckoutSuccess: Consumer~CheckoutResult~, checkoutFacade: CheckoutFacade)
    -applyStyles(): void
    -populateData(): void
    -wireActions(): void
    -toggleOrderDetails(): void
    -setOrderDetailsHeight(height: int): void
    -resetOrderDetailsSize(): void
    -updateMethodToggleStyles(): void
    -updateMakePaymentState(): void
    -handleBack(): void
    -handleMakePayment(): void
    -openTicketScreen(result: CheckoutResult): void
    +getMainPanel(): JPanel
  }
  class PaymentThemeHelper["ui.payment.PaymentThemeHelper"] {
    <<final>>
    -PaymentThemeHelper()
    +tint(accent: Color, cardWeight: double): Color$
    +darken(color: Color, factor: double): Color$
    +toHex(color: Color): String$
    +borderColor(): Color$
    +styleCardPanel(panel: JPanel): void$
    +styleSubtlePanel(panel: JPanel): void$
    +styleCardTopHeader(panel: JPanel): void$
    +stylePrimaryButton(btn: JButton): void$
    +stylePrimaryButtonState(btn: JButton, enabled: boolean): void$
    +styleSecondaryButton(btn: JButton): void$
    +styleMethodToggle(toggle: JToggleButton, selected: boolean): void$
    +styleInput(component: JComponent, placeholder: String): void$
    +styleErrorBox(label: JLabel): void$
    +styleRatingBadge(badge: JLabel, rating: String): void$
    +renderPoster(container: JPanel, label: JLabel, movieTitle: String, posterPath: String, width: int, height: int): void$
    +createQrIcon(payload: String, size: int): ImageIcon$
    +createDropDownIcon(deg: double, color: Color): ImageIcon$
    +styleStatusBanner(banner: JPanel, titleLabel: JLabel, subtitleLabel: JLabel, accent: Color): void$
    +createBannerIcon(success: boolean, accent: Color): ImageIcon$
    +stylePerforationDivider(panel: JPanel): void$
    +styleBarcodePanel(panel: JPanel, payload: String): void$
    +exportComponentAsPng(component: JComponent, outputFile: File): void$
    +formatPeso(amount: double): String$
    +escapeHtml(value: String): String$
    -drawFinder(grid: boolean[][], reserved: boolean[][], startRow: int, startCol: int): void$
    -drawAlignment(grid: boolean[][], reserved: boolean[][], startRow: int, startCol: int): void$
    -selectPosterColor(seedText: String): Color$
    -clamp(value: int): int$
  }
  class QrPaymentDialog["ui.payment.QrPaymentDialog"] {
    -contentPane: JPanel
    -qrCardPanel: JPanel
    -qrTitleLabel: JLabel
    -qrSubtitleLabel: JLabel
    -qrBoxPanel: JPanel
    -qrImageLabel: JLabel
    -amountLabel: JLabel
    -referenceLabel: JLabel
    -statusLabel: JLabel
    -verifyingProgressBar: JProgressBar
    -qrActionsPanel: JPanel
    -backBtn: JButton
    -totalAmount: double
    -referenceCode: String
    -confirmedStrategy: QrPaymentStrategy
    -verifying: boolean
    -verifyTimer: Timer
    -closeTimer: Timer
    +QrPaymentDialog()
    +QrPaymentDialog(owner: Window, totalAmount: double)
    -applyStyles(): void
    -populateData(): void
    -wireActions(): void
    -triggerVerification(): void
    -handleCancel(): void
    -stopTimers(): void
    +getConfirmedStrategy(): QrPaymentStrategy
    +getMainPanel(): JPanel
  }
  class TicketScreen["ui.payment.TicketScreen"] {
    -DATE_FMT: DateTimeFormatter$
    -TIME_FMT: DateTimeFormatter$
    -mainPanel: JPanel
    -pageScroll: JScrollPane
    -scrollPanel: JPanel
    -bannerWrapPanel: JPanel
    -statusBannerPanel: JPanel
    -bannerTitleLabel: JLabel
    -bannerSubtitleLabel: JLabel
    -ticketCardPanel: JPanel
    -ticketHeaderPanel: JPanel
    -titleRowPanel: JPanel
    -movieTitleLabel: JLabel
    -ratingBadgeLabel: JLabel
    -ticketIdLabel: JLabel
    -ticketOwnerLabel: JLabel
    -detailsGridPanel: JPanel
    -hallCaptionLabel: JLabel
    -hallValueLabel: JLabel
    -dateCaptionLabel: JLabel
    -dateValueLabel: JLabel
    -timeCaptionLabel: JLabel
    -timeValueLabel: JLabel
    -seatsCaptionLabel: JLabel
    -seatsValueLabel: JLabel
    -totalDivider: JSeparator
    -totalRowPanel: JPanel
    -totalCaptionLabel: JLabel
    -totalValueLabel: JLabel
    -perforationPanel: JPanel
    -barcodeSectionPanel: JPanel
    -barcodeHeaderPanel: JPanel
    -doorHintLabel: JLabel
    -barcodeCodeLabel: JLabel
    -barcodePanel: JPanel
    -actionRowPanel: JPanel
    -backToDashboardBtn: JButton
    -saveTicketBtn: JButton
    -result: CheckoutResult
    -onBack: Runnable
    -bannerAnimTimer: Timer
    -bannerHoldTimer: Timer
    -bannerAnimProgress: double
    -bannerFullHeight: int
    +TicketScreen()
    +TicketScreen(result: CheckoutResult)
    +TicketScreen(result: CheckoutResult, onBack: Runnable, showInitialBanner: boolean)
    +TicketScreen(result: CheckoutResult, onBack: Runnable, showInitialBanner: boolean, saveAutomatically: boolean)
    -applyStyles(): void
    -populateData(): void
    -wireActions(): void
    -handleSaveTicket(): void
    -saveTicketFiles(): void
    -handleBackToDashboard(): void
    -showTemporaryBanner(title: String, subtitle: String, accent: Color): void
    -animateBanner(expanding: boolean, onComplete: Runnable): void
    -setBannerHeight(height: int): void
    -resetBannerSize(): void
    -stopBannerTimers(): void
    -createDemoResult(): CheckoutResult$
    +getMainPanel(): JPanel
    +main(args: String[]): void$
  }
  class MovieGenres["util.MovieGenres"] {
    <<final>>
    +ALL_FILTER: String$
    +BROWSE_FILTERS: List~String~$
    +MOVIE_GENRES: List~String~$
    -MovieGenres()
  }
  class PosterImageLoader["util.PosterImageLoader"] {
    <<final>>
    -PosterImageLoader()
    +load(posterPath: String, maxWidth: int, maxHeight: int): ImageIcon$
  }
  class Theme["util.Theme"] {
    +PRIMARY: Color$
    +BACKGROUND: Color$
    +CARD: Color$
    +TEXT: Color$
    +MUTED: Color$
    +SUCCESS: Color$
    +DANGER: Color$
    +WARNING: Color$
    +TITLE: Font$
    +HEADING: Font$
    +BODY: Font$
    +SMALL: Font$
    +applyTheme(): void$
    +stylePrimaryButton(btn: JButton): void$
    +styleDangerButton(btn: JButton): void$
    +styleSecondaryButton(btn: JButton): void$
    +cardPanel(): JPanel$
  }
  class JDialog["javax.swing.JDialog (external)"]
  AddEditMovie "1" --> "0..1" Movie : movieToEdit
  AddEditMovie "1" --> "0..1" OrganizerContext : context
  AddEditScreening "1" --> "0..*" MovieOption : movieCombo
  AddEditScreening "1" --> "0..1" OrganizerContext : context
  AddEditScreening "1" --> "0..1" Screening : screeningToEdit
  AdminDashboard "1" --> "0..1" MovieService : movieService
  AdminDashboard "1" --> "0..1" RefundRequestService : refundRequestService
  AdminDashboard "1" --> "0..1" ScreeningService : screeningService
  ApproveScreening "1" --> "0..1" MovieService : movieService
  ApproveScreening "1" --> "0..1" ScreeningService : screeningService
  AuthService "1" --> "0..1" User : currentUser
  Booking "1" ..> "0..*" RefundRequest : bookingId (String key)
  Booking "1" ..> "0..1" Payment : bookingId (String key)
  Booking "1" ..> "0..1" Ticket : bookingId (String key)
  BookingSummary "1" --> "0..1" CustomerContext : context
  BookingSummary "1" --> "0..1" SeatService : seatService
  BrowseMovies "1" --> "0..1" CustomerContext : context
  CardPaymentDialog "1" --> "0..1" CardPaymentStrategy : confirmedStrategy
  CardPaymentDialog "1" --> "0..1" User : customer
  CheckoutFacade "1" --> "0..1" MovieService : movieService
  CheckoutFacade "1" --> "0..1" PaymentFileStore : fileStore
  CheckoutFacade "1" --> "0..1" ScreeningService : screeningService
  CheckoutFacade "1" --> "0..1" SeatService : seatService
  CheckoutFacade ..> PaymentStrategy : accepts at checkout
  CheckoutRequest "1" --> "0..*" Seat : selectedSeats
  CheckoutRequest "1" --> "0..1" Movie : movie
  CheckoutRequest "1" --> "0..1" Screening : screening
  CheckoutRequest "1" --> "0..1" User : customer
  CheckoutResult "1" --> "0..1" Booking : booking
  CheckoutResult "1" --> "0..1" CheckoutRequest : request
  CheckoutResult "1" --> "0..1" Payment : payment
  CheckoutResult "1" --> "0..1" Ticket : ticket
  Customer "1" ..> "0..*" Booking : customerId (String key)
  Customer "1" ..> "0..*" RefundRequest : customerId (String key)
  CustomerContext "1" --> "0..*" BookingItem : bookings
  CustomerContext "1" --> "0..1" MovieItem : selectedMovie
  CustomerContext "1" --> "0..1" MovieService : movieService
  CustomerContext "1" --> "0..1" ScreeningItem : selectedScreening
  CustomerContext "1" --> "0..1" ScreeningService : screeningService
  CustomerDashboard "1" --> "0..1" CustomerContext : context
  DashboardFactory "1" --> "0..1" MovieService : MOVIE_SERVICE
  DashboardFactory "1" --> "0..1" RefundRequestService : REFUND_REQUEST_SERVICE
  DashboardFactory "1" --> "0..1" ScreeningService : SCREENING_SERVICE
  DashboardFactory ..> AdminDashboard : creates
  DashboardFactory ..> CustomerDashboard : creates
  DashboardFactory ..> OrganizerDashboard : creates
  EditUserDialog "1" --> "0..*" User : users
  EditUserDialog "1" --> "0..1" User : originalUser
  EventOrganizer "0..1" ..> "0..*" Screening : organizerId (String key)
  JDialog <|-- CardPaymentDialog
  JDialog <|-- EditUserDialog
  JDialog <|-- QrPaymentDialog
  Main ..> Login : creates
  ManageMovies "1" --> "0..1" Movie : pendingDeleteMovie
  ManageMovies "1" --> "0..1" OrganizerContext : context
  ManageScreenings "1" --> "0..1" OrganizerContext : context
  ManageUsers "1" --> "0..*" User : users
  Movie "1" ..> "0..*" Screening : movieId (String key)
  MovieDetail "1" --> "0..1" CustomerContext : chosenScreening
  MovieDetail "1" --> "0..1" CustomerContext : context
  MovieDetail "1" --> "0..1" CustomerContext : movie
  MovieDetail "1" --> "0..1" MovieItem : movie
  MovieDetail "1" --> "0..1" ScreeningItem : chosenScreening
  MovieDetail "1" --> "0..1" SeatService : seatService
  MovieService "1" --> "0..*" Movie : movies
  MovieService "1" --> "0..1" MovieFileStore : fileStore
  MyBookings "1" --> "0..1" CustomerContext : context
  MyBookings "1" --> "0..1" PaymentFileStore : paymentFileStore
  MyBookings "1" --> "0..1" RefundRequestService : refundRequestService
  MyProfile "1" --> "0..1" CustomerContext : context
  OrganizerContext "1" --> "0..1" EventOrganizer : organizer
  OrganizerContext "1" --> "0..1" MovieService : movieService
  OrganizerContext "1" --> "0..1" ScreeningService : screeningService
  OrganizerDashboard "1" --> "0..1" OrganizerContext : context
  Payable <|.. Payment
  PaymentFileStore "1" --> "0..1" SeatService : seatService
  PaymentScreen "1" --> "0..1" CheckoutFacade : checkoutFacade
  PaymentScreen "1" --> "0..1" CheckoutRequest : request
  PaymentStrategy <|.. CardPaymentStrategy
  PaymentStrategy <|.. QrPaymentStrategy
  QrPaymentDialog "1" --> "0..1" QrPaymentStrategy : confirmedStrategy
  Refund "1" --> "0..1" MovieService : movieService
  Refund "1" --> "0..1" PaymentFileStore : paymentFileStore
  Refund "1" --> "0..1" RefundRequestService : refundService
  Refund "1" --> "0..1" ScreeningService : screeningService
  RefundRequestService "1" --> "0..1" PaymentFileStore : paymentFileStore
  Screening "1" ..> "0..*" Booking : screeningId (String key)
  Screening "1" ..> "0..*" Seat : screeningId (String key)
  ScreeningService "1" --> "0..*" Screening : screenings
  ScreeningService "1" --> "0..1" ScreeningFileStore : fileStore
  SeatSelection "1" --> "0..1" CustomerContext : context
  SeatSelection "1" --> "0..1" CustomerContext : screening
  SeatSelection "1" --> "0..1" ScreeningItem : screening
  SeatSelection "1" --> "0..1" SeatService : seatService
  TicketScreen "1" --> "0..1" CheckoutResult : result
  User <|-- Admin
  User <|-- Customer
  User <|-- EventOrganizer
```
