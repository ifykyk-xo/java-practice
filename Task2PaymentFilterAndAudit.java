
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;

abstract class Payment {
    private final String id;
    private final String shopName;
    private final double amount;
    public Payment(String id, String shopName, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума платежу має бути більшою за 0");
        }

        this.id = id;
        this.shopName = shopName;
        this.amount = amount;
    }
    public String getId() {
        return id;
    }
    public String getShopName() {
        return shopName;
    }
    public double getAmount() {
        return amount;
    }
    public abstract double calculateFee();
    public double getNetAmount() {
        return amount - calculateFee();
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Payment)) {
            return false;
        }
        Payment other = (Payment) obj;
        return id.equals(other.id);
    }
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
class CardPayment extends Payment {
    public CardPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }
    @Override
    public double calculateFee() {
        return getAmount() * 0.015;
    }
}

class TransferPayment extends Payment {
    public TransferPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }
    @Override
    public double calculateFee() {
        return getAmount() * 0.02 + 20.0;
    }
}
class PaymentProcessor {
    private ArrayList<Payment> payments = new ArrayList<>();
    private HashSet<String> blockedShops;
    private double maxLimit;
    public PaymentProcessor(HashSet<String> blockedShops, double maxLimit) {
        this.blockedShops = new HashSet<>(blockedShops);
        this.maxLimit = maxLimit;
    }
    public void addPayment(Payment p) {
        payments.add(p);
    }
    public HashSet<String> getBlockedShopsCopy() {
        return new HashSet<>(blockedShops);
    }
    public ArrayList<Payment> getPaymentsCopy() {
        return new ArrayList<>(payments);
    }
    public int cleanPayments() {
        HashSet<String> seenIds = new HashSet<>();
        Iterator<Payment> it = payments.iterator();
        int removedCount = 0;
        while (it.hasNext()) {
            Payment p = it.next();
            if (!seenIds.add(p.getId())) {
                System.out.println("  ❌ [ДУБЛІКАТ]      "
                        + p.getId() + " | " + p.getShopName()
                        + " (" + format2(p.getAmount()) + " грн) — видалено!");
                it.remove();
                removedCount++;
            } else if (blockedShops.contains(p.getShopName())) {
                System.out.println("  ❌ [ЧОРНИЙ СПИСОК] "
                        + p.getId() + " | " + p.getShopName()
                        + " (" + format2(p.getAmount()) + " грн) — видалено!");
                it.remove();
                removedCount++;
            } else if (p.getAmount() > maxLimit) {
                System.out.println("  ❌ [ПОНАД ЛІМІТ]   "
                        + p.getId() + " | " + p.getShopName()
                        + " (" + format2(p.getAmount()) + " грн) — видалено!");
                it.remove();
                removedCount++;
            }
        }

        return removedCount;
    }
    public double getTotalGross() {
        double total = 0;
        for (Payment p : payments) {
            total += p.getAmount();
        }
        return total;
    }
    public double getTotalFees() {
        double total = 0;
        for (Payment p : payments) {
            total += p.calculateFee();
        }
        return total;
    }
    public HashSet<String> getApprovedShops() {
        HashSet<String> shops = new HashSet<>();
        for (Payment p : payments) {
            shops.add(p.getShopName());
        }
        return shops;
    }
    public static String format2(double value) {
        long rounded = Math.round(value * 100);
        long whole = rounded / 100;
        long cents = rounded % 100;

        if (cents < 10) {
            return whole + ".0" + cents;
        }
        return whole + "." + cents;
    }
}

public class Task2PaymentFilterAndAudit {

    public static void main(String[] args) {
        HashSet<String> blockedShops = new HashSet<>();
        blockedShops.add("ScamShop");
        blockedShops.add("FakeStore");
        PaymentProcessor processor = new PaymentProcessor(
                blockedShops, 20000.0
        );
        processor.addPayment(new CardPayment(
                "P-01", "Rozetka", 4000.0
        ));
        processor.addPayment(new CardPayment(
                "P-01", "Rozetka", 4000.0
        ));
        processor.addPayment(new TransferPayment(
                "P-02", "Comfy", 10000.0
        ));
        processor.addPayment(new CardPayment(
                "P-03", "ScamShop", 5000.0
        ));
        processor.addPayment(new CardPayment(
                "P-04", "LuxWatch", 25000.0
        ));
        processor.addPayment(new CardPayment(
                "P-05", "Rozetka", 2000.0
        ));
        processor.addPayment(new TransferPayment(
                "P-06", "Allo", 5000.0
        ));
        System.out.println("================ 🛡️ БАНКІВСЬКИЙ ПЛАТІЖНИЙ ФІЛЬТР 🛡️ ================");
        System.out.println("Чорний список магазинів ["
                + processor.getBlockedShopsCopy().size() + "]: "
                + processor.getBlockedShopsCopy());
        System.out.println("Ліміт одного платежу: "
                + PaymentProcessor.format2(20000.0)
                + " грн | Вхідних платежів: "
                + processor.getPaymentsCopy().size());
        System.out.println("\n--- Очищення черги через Iterator.remove() ---");
        int removedCount = processor.cleanPayments();
        ArrayList<Payment> approvedPayments = processor.getPaymentsCopy();
        System.out.println("\n--- Схвалені платежі (залишилось "
                + approvedPayments.size() + ") ---");
        for (Payment p : approvedPayments) {
            System.out.println("  ✅ " + p.getId()
                    + " | " + p.getShopName()
                    + " | Сума: " + PaymentProcessor.format2(p.getAmount())
                    + " | Комісія: " + PaymentProcessor.format2(p.calculateFee())
                    + " | Нетто: " + PaymentProcessor.format2(p.getNetAmount())
                    + " грн");
        }
        System.out.println("\n--- Фінансовий підсумок ---");
        System.out.println("Видалено платежів: " + removedCount
                + " | Схвалено: " + approvedPayments.size());
        System.out.println("Загальна сума (брутто): "
                + PaymentProcessor.format2(processor.getTotalGross())
                + " грн");
        System.out.println("Загальна комісія:       "
                + PaymentProcessor.format2(processor.getTotalFees())
                + " грн");
        System.out.println("Чиста сума (нетто):     "
                + PaymentProcessor.format2(
                processor.getTotalGross() - processor.getTotalFees()
        ) + " грн");
        System.out.println("Унікальні магазини ["
                + processor.getApprovedShops().size() + "]: "
                + processor.getApprovedShops());
        System.out.println("====================================================================");
    }
}
