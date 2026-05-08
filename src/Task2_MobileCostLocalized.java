import java.text.*;
import java.util.*;

// Класс для хранения параметров тарифа (цены в рублях)
class Tariff {
    private double monthlyFee;
    private double minutePrice;
    private double smsPrice;
    private double internetPricePerGB;

    public Tariff(double monthlyFee, double minutePrice, double smsPrice, double internetPricePerGB) {
        this.monthlyFee = monthlyFee;
        this.minutePrice = minutePrice;
        this.smsPrice = smsPrice;
        this.internetPricePerGB = internetPricePerGB;
    }

    public double getMonthlyFee() { return monthlyFee; }
    public double getMinutePrice() { return minutePrice; }
    public double getSmsPrice() { return smsPrice; }
    public double getInternetPricePerGB() { return internetPricePerGB; }
}

// Класс абонента
class Subscriber {
    private String name;
    private String tariffName;
    private int minutes;
    private int smsCount;
    private double internetGb;

    public Subscriber(String name, String tariffName, int minutes, int smsCount, double internetGb) {
        this.name = name;
        this.tariffName = tariffName;
        this.minutes = minutes;
        this.smsCount = smsCount;
        this.internetGb = internetGb;
    }

    public String getName() { return name; }
    public String getTariffName() { return tariffName; }
    public int getMinutes() { return minutes; }
    public int getSmsCount() { return smsCount; }
    public double getInternetGb() { return internetGb; }
}

public class Task2_MobileCostLocalized {
    private static Map<String, Tariff> initTariffs() {
        Map<String, Tariff> tariffs = new HashMap<>();
        // английские названия
        tariffs.put("Basic", new Tariff(300, 2.0, 1.5, 50.0));
        tariffs.put("Standard", new Tariff(500, 1.5, 1.0, 35.0));
        tariffs.put("Premium", new Tariff(900, 1.0, 0.5, 20.0));
        // русские названия
        tariffs.put("Базовый", new Tariff(300, 2.0, 1.5, 50.0));
        tariffs.put("Стандарт", new Tariff(500, 1.5, 1.0, 35.0));
        tariffs.put("Премиум", new Tariff(900, 1.0, 0.5, 20.0));
        return tariffs;
    }

    private static Subscriber readSubscriber(Scanner scanner, int index, ResourceBundle bundle) {
        System.out.println("\n" + bundle.getString("subscriberNumber") + " " + index);
        System.out.print(bundle.getString("enterName"));
        String name = scanner.nextLine();
        System.out.print(bundle.getString("enterTariff"));
        String tariff = scanner.nextLine();
        System.out.print(bundle.getString("enterMinutes"));
        int minutes = Integer.parseInt(scanner.nextLine());
        System.out.print(bundle.getString("enterSms"));
        int sms = Integer.parseInt(scanner.nextLine());
        System.out.print(bundle.getString("enterInternet"));
        double internet = Double.parseDouble(scanner.nextLine());
        return new Subscriber(name, tariff, minutes, sms, internet);
    }

    // Расчёт суммы в рублях
    private static double calculatePaymentRub(Subscriber sub, Map<String, Tariff> tariffs) {
        Tariff tariff = tariffs.get(sub.getTariffName());
        if (tariff == null) {
            System.err.println("Тариф " + sub.getTariffName() + " не найден!");
            return 0;
        }
        return tariff.getMonthlyFee()
                + sub.getMinutes() * tariff.getMinutePrice()
                + sub.getSmsCount() * tariff.getSmsPrice()
                + sub.getInternetGb() * tariff.getInternetPricePerGB();
    }

    private static void printReport(List<Subscriber> subscribers, Map<String, Tariff> tariffs,
                                    ResourceBundle bundle, Locale locale) {
        System.out.println("\n" + bundle.getString("reportTitle"));
        double totalRub = 0;

        // Получаем курс конвертации из файла ресурсов
        double exchangeRate;
        try {
            exchangeRate = Double.parseDouble(bundle.getString("exchangeRate"));
        } catch (Exception e) {
            exchangeRate = 1.0;
            System.err.println("Ошибка чтения exchangeRate, использую 1.0");
        }

        // Для английского языка принудительно указываем валюту USD
        NumberFormat currencyFormat;
        if (locale.getLanguage().equals("en")) {
            currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            currencyFormat.setCurrency(Currency.getInstance("USD"));
        } else {
            currencyFormat = NumberFormat.getCurrencyInstance(locale);
        }

        DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.LONG, locale);

        for (int i = 0; i < subscribers.size(); i++) {
            Subscriber sub = subscribers.get(i);
            double rub = calculatePaymentRub(sub, tariffs);
            totalRub += rub;
            double localAmount = rub * exchangeRate;
            String formattedAmount = currencyFormat.format(localAmount);
            String pattern = bundle.getString("subscriberInfo");
            String line = MessageFormat.format(pattern, i + 1, sub.getName(), sub.getTariffName(), formattedAmount);
            System.out.println(line);
        }

        double totalLocal = totalRub * exchangeRate;
        String formattedTotal = currencyFormat.format(totalLocal);
        String totalPattern = bundle.getString("totalAmount");
        System.out.println(MessageFormat.format(totalPattern, formattedTotal));

        // Вывод даты и адреса с локализацией
        System.out.println("\n" + bundle.getString("dateLabel") + " " + dateFormat.format(new Date()));
        System.out.println(bundle.getString("legalAddressLabel") + " " + bundle.getString("legalAddress"));
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Select language / Выберите язык / Choisissez la langue / Выберыце мову:");
        System.out.println("1 - English");
        System.out.println("2 - Русский");
        System.out.println("3 - Français");
        System.out.println("4 - Беларуская");
        int langChoice = scanner.nextInt();
        scanner.nextLine();

        Locale locale;
        String baseName = "messages_mobile";
        switch (langChoice) {
            case 2:
                locale = new Locale("ru", "RU");
                break;
            case 3:
                locale = new Locale("fr", "FR");
                break;
            case 4:
                locale = new Locale("be", "BY");
                break;
            default:
                locale = Locale.US;  // Используем Locale.US вместо new Locale("en", "EN")
                break;
        }

        // Устанавливаем локаль по умолчанию для корректного форматирования
        Locale.setDefault(locale);
        ResourceBundle bundle = ResourceBundle.getBundle(baseName, locale);
        System.out.println("\n" + bundle.getString("title") + "\n");

        System.out.print(bundle.getString("enterSubscribersCount") + " ");
        int count = Integer.parseInt(scanner.nextLine());

        Map<String, Tariff> tariffs = initTariffs();
        List<Subscriber> subscribers = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            subscribers.add(readSubscriber(scanner, i, bundle));
        }

        printReport(subscribers, tariffs, bundle, locale);
        scanner.close();
    }
}