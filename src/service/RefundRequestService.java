package service;

import model.RefundRequest;
import service.payment.PaymentFileStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RefundRequestService {
    private static final Path FILE = Paths.get("data", "refund_requests.txt");

    private final PaymentFileStore paymentFileStore;

    public RefundRequestService() {
        this(new PaymentFileStore());
    }

    public RefundRequestService(PaymentFileStore paymentFileStore) {
        this.paymentFileStore = paymentFileStore;
    }

    public synchronized RefundRequest requestRefund(
            String bookingId,
            String customerId,
            double amount,
            String reason
    ) {
        if (bookingId == null || bookingId.isBlank()) {
            throw new IllegalArgumentException("Booking ID is required.");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero.");
        }

        List<RefundRequest> requests = loadRequests();

        boolean alreadyRequested = requests.stream().anyMatch(request ->
                request.getBookingId().equals(bookingId)
                        && (RefundRequest.PENDING.equalsIgnoreCase(request.getStatus())
                        || RefundRequest.APPROVED.equalsIgnoreCase(request.getStatus()))
        );
        if (alreadyRequested) {
            throw new IllegalArgumentException(
                    "A refund request already exists for this booking."
            );
        }

        RefundRequest request = new RefundRequest(
                nextRequestId(requests),
                bookingId.trim(),
                customerId.trim(),
                amount,
                RefundRequest.PENDING,
                clean(reason),
                LocalDateTime.now()
        );

        requests.add(request);
        saveRequests(requests);
        return request;
    }

    public synchronized List<RefundRequest> getPendingRequests() {
        List<RefundRequest> pending = new ArrayList<>();

        for (RefundRequest request : loadRequests()) {
            if (RefundRequest.PENDING.equalsIgnoreCase(request.getStatus())) {
                pending.add(request);
            }
        }

        return pending;
    }

    public synchronized int getPendingRequestCount() {
        return getPendingRequests().size();
    }

    public synchronized void approveRequest(String requestId) {
        RefundRequest request = findByRequestId(requestId);

        if (!RefundRequest.PENDING.equalsIgnoreCase(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending refund requests can be approved."
            );
        }

        // Update saved booking and payment before marking the request approved.
        paymentFileStore.markBookingAndPaymentRefunded(request.getBookingId());
        updateStatus(requestId, RefundRequest.APPROVED);
    }

    private RefundRequest findByRequestId(String requestId) {
        for (RefundRequest request : loadRequests()) {
            if (request.getRequestId().equals(requestId)) {
                return request;
            }
        }

        throw new IllegalArgumentException("Refund request not found.");
    }

    public synchronized void rejectRequest(String requestId) {
        updateStatus(requestId, RefundRequest.REJECTED);
    }

    private void updateStatus(String requestId, String newStatus) {
        List<RefundRequest> requests = loadRequests();
        boolean found = false;

        for (RefundRequest request : requests) {
            if (!request.getRequestId().equals(requestId)) {
                continue;
            }
            if (!RefundRequest.PENDING.equalsIgnoreCase(request.getStatus())) {
                throw new IllegalStateException(
                        "Only pending refund requests can be reviewed."
                );
            }

            request.setStatus(newStatus);
            found = true;
            break;
        }

        if (!found) {
            throw new IllegalArgumentException("Refund request not found.");
        }

        saveRequests(requests);
    }

    private List<RefundRequest> loadRequests() {
        if (!Files.exists(FILE)) {
            return new ArrayList<>();
        }

        try {
            List<RefundRequest> requests = new ArrayList<>();

            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length != 7) {
                    continue;
                }

                requests.add(new RefundRequest(
                        parts[0],
                        parts[1],
                        parts[2],
                        Double.parseDouble(parts[3]),
                        parts[4],
                        parts[5],
                        LocalDateTime.parse(parts[6])
                ));
            }

            return requests;
        } catch (IOException | RuntimeException e) {
            throw new RuntimeException("Failed to load refund requests.", e);
        }
    }

    private void saveRequests(List<RefundRequest> requests) {
        try {
            Files.createDirectories(FILE.getParent());

            List<String> lines = new ArrayList<>();
            for (RefundRequest request : requests) {
                lines.add(String.join("|",
                        clean(request.getRequestId()),
                        clean(request.getBookingId()),
                        clean(request.getCustomerId()),
                        String.format(Locale.US, "%.2f", request.getAmount()),
                        clean(request.getStatus()),
                        clean(request.getReason()),
                        request.getRequestedAt().toString()
                ));
            }

            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save refund requests.", e);
        }
    }

    private String nextRequestId(List<RefundRequest> requests) {
        int max = 0;

        for (RefundRequest request : requests) {
            String id = request.getRequestId();
            if (id != null && id.startsWith("RR-")) {
                try {
                    int number = Integer.parseInt(id.substring(3));
                    max = Math.max(max, number);
                } catch (NumberFormatException ignored) {
                    // Ignore malformed IDs when generating the next ID.
                }
            }
        }

        return String.format("RR-%03d", max + 1);
    }

    private static String clean(String value) {
        return value == null
                ? ""
                : value.replace("|", "")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }

    public synchronized RefundRequest findByBookingId(String bookingId) {
        RefundRequest match = null;

        for (RefundRequest request : loadRequests()) {
            if (request.getBookingId().equals(bookingId)) {
                match = request;
            }
        }

        return match;
    }
}