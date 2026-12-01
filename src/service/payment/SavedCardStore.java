package service.payment;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class SavedCardStore {
    private static final Path SAVED_CARDS_FILE = Paths.get("data", "saved_cards.txt");

    public record SavedCard(
            String userId,
            String cardType,
            String cardNumber,
            int expMonth,
            int expYear,
            String firstName,
            String lastName,
            String city,
            String phone
    ) {
    }

    public static SavedCard loadForUser(String userId) {
        if (userId == null || userId.isBlank()) {
            return null;
        }
        for (SavedCard card : loadAll()) {
            if (userId.equals(card.userId())) {
                return card;
            }
        }
        return null;
    }

    public static void saveForUser(String userId, CardPaymentStrategy card) {
        if (userId == null || userId.isBlank() || card == null) {
            return;
        }
        List<SavedCard> all = loadAll();
        all.removeIf(existing -> userId.equals(existing.userId()));
        all.add(new SavedCard(
                userId,
                card.getCardType(),
                card.getCardNumber(),
                card.getExpMonth(),
                card.getExpYear(),
                card.getFirstName(),
                card.getLastName(),
                card.getCity(),
                card.getPhone()
        ));
        writeAll(all);
    }

    public static void deleteForUser(String userId) {
        if (userId == null || userId.isBlank()) {
            return;
        }
        List<SavedCard> all = loadAll();
        if (all.removeIf(existing -> userId.equals(existing.userId()))) {
            writeAll(all);
        }
    }

    private static List<SavedCard> loadAll() {
        List<SavedCard> cards = new ArrayList<>();
        for (String line : PaymentFileStore.readLines(SAVED_CARDS_FILE)) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 9) {
                continue;
            }
            try {
                cards.add(new SavedCard(
                        parts[0],
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        parts[5],
                        parts[6],
                        parts[7],
                        parts[8]
                ));
            } catch (NumberFormatException ignored) {
            }
        }
        return cards;
    }

    private static void writeAll(List<SavedCard> cards) {
        List<String> lines = new ArrayList<>();
        for (SavedCard c : cards) {
            lines.add(String.join("|",
                    PaymentFileStore.safe(c.userId()),
                    PaymentFileStore.safe(c.cardType()),
                    PaymentFileStore.safe(c.cardNumber()),
                    String.valueOf(c.expMonth()),
                    String.valueOf(c.expYear()),
                    PaymentFileStore.safe(c.firstName()),
                    PaymentFileStore.safe(c.lastName()),
                    PaymentFileStore.safe(c.city()),
                    PaymentFileStore.safe(c.phone())
            ));
        }
        PaymentFileStore.writeLines(SAVED_CARDS_FILE, lines);
    }
}
