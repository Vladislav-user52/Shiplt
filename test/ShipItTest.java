import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class ShipItTest {

    @Test
    void standardParcelCost() {
        assertEquals(20, new StandardParcel("Книга", 10, "Москва", 5).calculateDeliveryCost());
        assertEquals(50, new StandardParcel("Одежда", 25, "Тверь", 8).calculateDeliveryCost());
        assertEquals(2, new StandardParcel("Письмо", 1, "Казань", 1).calculateDeliveryCost());
    }

    @Test
    void fragileParcelCost() {
        assertEquals(40, new FragileParcel("Ваза", 10, "Москва", 5).calculateDeliveryCost());
        assertEquals(100, new FragileParcel("Зеркало", 25, "Тверь", 8).calculateDeliveryCost());
        assertEquals(4, new FragileParcel("Стакан", 1, "Казань", 1).calculateDeliveryCost());
    }

    @Test
    void perishableParcelCost() {
        assertEquals(30, new PerishableParcel("Пирог", 10, "Москва", 5, 3).calculateDeliveryCost());
        assertEquals(75, new PerishableParcel("Фрукты", 25, "Тверь", 8, 5).calculateDeliveryCost());
        assertEquals(3, new PerishableParcel("Йогурт", 1, "Казань", 1, 2).calculateDeliveryCost());
    }

    @Test
    void parcelIsNotExpired() {
        PerishableParcel parcel = new PerishableParcel("Пирог", 5, "Москва", 10, 3);

        assertFalse(parcel.isExpired(10));
        assertFalse(parcel.isExpired(12));
    }

    @Test
    void parcelExpiresAfterLastDay() {
        PerishableParcel parcel = new PerishableParcel("Пирог", 5, "Москва", 10, 3);

        assertFalse(parcel.isExpired(13));
        assertTrue(parcel.isExpired(14));
    }

    @Test
    void anotherExpirationPeriod() {
        PerishableParcel parcel = new PerishableParcel("Фрукты", 8, "Тверь", 20, 5);

        assertFalse(parcel.isExpired(24));
        assertFalse(parcel.isExpired(25));
        assertTrue(parcel.isExpired(26));
    }

    @Test
    void addParcelsBelowWeightLimit() {
        ParcelBox<StandardParcel> box = new ParcelBox<>(100);
        StandardParcel first = new StandardParcel("Книги", 30, "Москва", 5);
        StandardParcel second = new StandardParcel("Одежда", 40, "Тверь", 6);

        box.addParcel(first);
        box.addParcel(second);

        String output = captureOutput(box::getAllParcels);

        assertTrue(output.contains(first.toString()));
        assertTrue(output.contains(second.toString()));
    }

    @Test
    void addParcelsAtExactWeightLimit() {
        ParcelBox<FragileParcel> box = new ParcelBox<>(50);
        FragileParcel first = new FragileParcel("Ваза", 20, "Москва", 5);
        FragileParcel second = new FragileParcel("Зеркало", 30, "Тверь", 6);

        box.addParcel(first);
        String warning = captureOutput(() -> box.addParcel(second));

        String output = captureOutput(box::getAllParcels);

        assertTrue(warning.isEmpty());
        assertTrue(output.contains(first.toString()));
        assertTrue(output.contains(second.toString()));
    }

    @Test
    void rejectParcelAboveWeightLimit() {
        ParcelBox<PerishableParcel> box = new ParcelBox<>(75);
        PerishableParcel first = new PerishableParcel("Фрукты", 60, "Москва", 5, 3);
        PerishableParcel second = new PerishableParcel("Пирог", 16, "Тверь", 6, 2);
        PerishableParcel third = new PerishableParcel("Сыр", 15, "Казань", 7, 5);

        box.addParcel(first);
        String warning = captureOutput(() -> box.addParcel(second));

        assertFalse(warning.trim().isEmpty());

        // После отклонения вес коробки не должен увеличиваться.
        box.addParcel(third);

        String output = captureOutput(box::getAllParcels);

        assertTrue(output.contains(first.toString()));
        assertFalse(output.contains(second.toString()));
        assertTrue(output.contains(third.toString()));
    }

    @Test
    void rejectTooHeavyParcelInEmptyBox() {
        ParcelBox<StandardParcel> box = new ParcelBox<>(100);
        StandardParcel parcel = new StandardParcel("Мебель", 101, "Москва", 5);

        String warning = captureOutput(() -> box.addParcel(parcel));

        assertFalse(warning.trim().isEmpty());
        assertTrue(captureOutput(box::getAllParcels).trim().isEmpty());
    }

    @Test
    void fragileParcelReportsStatus() {
        Trackable parcel = new FragileParcel("Ваза", 5, "Москва", 10);

        String output = captureOutput(() -> parcel.reportStatus("Тверь"));

        assertEquals("Хрупкая посылка <<Ваза>> изменила местоположение на Тверь",
                output.trim());
    }

    private String captureOutput(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (PrintStream temporaryOut = new PrintStream(buffer)) {
            System.setOut(temporaryOut);
            action.run();
            temporaryOut.flush();
            return buffer.toString();
        } finally {
            System.setOut(originalOut);
        }
    }
}
