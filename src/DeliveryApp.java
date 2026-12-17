import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

public class DeliveryApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Parcel> allParcels = new ArrayList<>();
    private static final ArrayList<FragileParcel> allTrackableParcels = new ArrayList<>();

    private static final ParcelBox<StandardParcel> standardParcelBox = new ParcelBox<>(100);
    private static final ParcelBox<FragileParcel> fragileParcelBox = new ParcelBox<>(50);
    private static final ParcelBox<PerishableParcel> perishableParcelBox = new ParcelBox<>(75);


    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    addParcel();
                    break;
                case 2:
                    sendParcels();
                    break;
                case 3:
                    calculateCosts();
                    break;
                case 4:
                    statusCheck();
                    break;
                case 5:
                    printBox();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private static void parcelChoice() {
        System.out.println("Выберете тип посылки:");
        System.out.println("1 — стандартная посылка");
        System.out.println("2 — хрупкая посылка");
        System.out.println("3 — скоропортящаяся посылка");
    }

    private static void showMenu() {
        System.out.println("Выберите действие:");
        System.out.println("1 — Добавить посылку");
        System.out.println("2 — Отправить все посылки");
        System.out.println("3 — Посчитать стоимость доставки");
        System.out.println("4 - Узнать информацию о текущем местоположении и статусе отправления");
        System.out.println("5 — Показать содержимое коробки");
        System.out.println("0 — Завершить");
    }


    private static void addParcel() {
        System.out.println("Введите название посылки");
        String description = scanner.nextLine();
        System.out.println("Введите вес посылки");
        int weight = Integer.parseInt(scanner.nextLine());
        System.out.println("Введите адрес назначения для посылки");
        String deliveryAddress = scanner.nextLine();
        int sendDay;
        while (true) {
            System.out.println("Введите день отправления посылки");
            sendDay = Integer.parseInt(scanner.nextLine());
            if (sendDay < 1 || sendDay > 31) {
                System.out.println("Номер дня должен быть от 1 до 31");
            } else {
                break;
            }
        }


        parcelChoice();

        int choice = Integer.parseInt(scanner.nextLine());

        switch (choice) {
            case 1 :
                StandardParcel standardParcel = new StandardParcel(description, weight, deliveryAddress, sendDay);
                allParcels.add(standardParcel);
                standardParcelBox.addParcel(standardParcel);
                break;
            case 2:
                FragileParcel fragileParcel = new FragileParcel(description, weight, deliveryAddress, sendDay);
                allParcels.add(fragileParcel);
                allTrackableParcels.add(fragileParcel);
                fragileParcelBox.addParcel(fragileParcel);
                break;
            case 3:
                System.out.println("Введите срок годности посылки в днях");
                int timeToLive = Integer.parseInt(scanner.nextLine());
                PerishableParcel perishableParcel = new PerishableParcel(description, weight, deliveryAddress, sendDay,
                       timeToLive );
                allParcels.add(perishableParcel);
                perishableParcelBox.addParcel(perishableParcel);
                break;
            default:
                System.out.println("Неверный выбор.");
        }

    }

    private static void sendParcels() {
        for (Parcel parcel : allParcels) {
            parcel.packageItem();
            parcel.deliver();
        }
    }

    private static void calculateCosts() {
        int finalCost = 0;
        for (Parcel parcel : allParcels) {
            finalCost += parcel.calculateDeliveryCost();
        }
        System.out.println("Стоимость доставки - " + finalCost);
    }

    private static void statusCheck() {
        for (FragileParcel parcel : allTrackableParcels) {
            System.out.println("Введите новое местоположение посылки");
            String newLocation = scanner.nextLine();
            parcel.reportStatus(newLocation);
        }
    }

    private static void printBox() {
        System.out.println("Выберете коробку:");
        System.out.println("1 — Коробка стандартных посылок");
        System.out.println("2 — Коробка с хрупкими посылками");
        System.out.println("3 — Коробка со  скоропортящимися посылками");

        int choice = Integer.parseInt(scanner.nextLine());

        switch (choice) {
            case 1:
                standardParcelBox.getAllParcels();
                break;
            case 2:
                fragileParcelBox.getAllParcels();
                break;
            case 3:
                perishableParcelBox.getAllParcels();
                break;
            default:
                System.out.println("Неверный выбор.");
        }

    }

}
