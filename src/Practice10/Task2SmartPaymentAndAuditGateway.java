package Practice10;



interface CashbackCapable {

    double MAX_CASHBACK_UAH = 500.0;

    double getCashbackRate();

    default double calculateCashback(double amount) {

        double cashback = amount * getCashbackRate();

        if (cashback > MAX_CASHBACK_UAH) {
            cashback = MAX_CASHBACK_UAH;
        }

        return cashback;
    }
}

interface Refundable {

    boolean requestRefund(String reason);

    boolean isRefunded();
}

interface BlockchainVerifiable {

    String getTxHash();

    int getConfirmations();

    default boolean isFinalized() {
        return getConfirmations() >= 12;
    }
}

abstract class AbstractPaymentTransaction {

    private final String txId;
    private final double baseAmountUah;
    private boolean processed;

    public AbstractPaymentTransaction(String txId, double baseAmountUah) {
        this.txId = txId;
        this.baseAmountUah = baseAmountUah;
    }

    public abstract double calculateFee();

    public abstract String getPaymentChannel();

    public final boolean process() {

        if (baseAmountUah <= 0 || processed) {
            return false;
        }

        processed = true;
        return true;
    }

    public final double getTotalCharged() {
        return baseAmountUah + calculateFee();
    }

    public String getTxId() {
        return txId;
    }

    public double getBaseAmountUah() {
        return baseAmountUah;
    }

    public boolean isProcessed() {
        return processed;
    }
}

class PremiumCardPayment extends AbstractPaymentTransaction
        implements CashbackCapable, Refundable {

    private String maskedPan;
    private boolean refunded;

    public PremiumCardPayment(String txId,
                              double amount,
                              String maskedPan) {

        super(txId, amount);
        this.maskedPan = maskedPan;
    }

    @Override
    public double calculateFee() {
        return getBaseAmountUah() * 0.01;
    }

    @Override
    public String getPaymentChannel() {
        return "Visa Infinite";
    }

    @Override
    public double getCashbackRate() {
        return 0.03;
    }

    @Override
    public boolean requestRefund(String reason) {

        if (isProcessed() && !refunded) {
            refunded = true;
            return true;
        }

        return false;
    }

    @Override
    public boolean isRefunded() {
        return refunded;
    }
}

class CryptoUsdtPayment extends AbstractPaymentTransaction
        implements CashbackCapable, BlockchainVerifiable {

    private String txHash;
    private int confirmations;

    public CryptoUsdtPayment(String txId,
                             double amount,
                             String txHash,
                             int confirmations) {

        super(txId, amount);
        this.txHash = txHash;
        this.confirmations = confirmations;
    }

    @Override
    public double calculateFee() {
        return 40.0;
    }

    @Override
    public String getPaymentChannel() {
        return "USDT TRC-20";
    }

    @Override
    public double getCashbackRate() {
        return 0.01;
    }

    @Override
    public String getTxHash() {
        return txHash;
    }

    @Override
    public int getConfirmations() {
        return confirmations;
    }
}

final class TaxTreasuryPayment extends AbstractPaymentTransaction
        implements Refundable {

    private boolean refunded;

    public TaxTreasuryPayment(String txId,
                              double amount) {

        super(txId, amount);
    }

    @Override
    public double calculateFee() {
        return 0;
    }

    @Override
    public String getPaymentChannel() {
        return "ДержКазначейство";
    }

    @Override
    public boolean requestRefund(String reason) {

        if (isProcessed() && !refunded) {
            refunded = true;
            return true;
        }

        return false;
    }

    @Override
    public boolean isRefunded() {
        return refunded;
    }
}

public class Task2SmartPaymentAndAuditGateway {

    public static void main(String[] args) {

        AbstractPaymentTransaction[] ledger = {

                new PremiumCardPayment(
                        "TX-101",
                        20000,
                        "4111********1111"),

                new CryptoUsdtPayment(
                        "TX-102",
                        8500,
                        "0x9f8a...c4",
                        18),

                new TaxTreasuryPayment(
                        "TX-103",
                        5000)
        };

        double totalTurnover = 0;
        double totalFees = 0;
        double totalCashback = 0;

        System.out.println("=============== ПРОЦЕСИНГОВИЙ ЦЕНТР FINTECH (POLYMORPHISM & INTERFACES) ===============");

        System.out.println();
        System.out.println("[1. ПРОВЕДЕННЯ ПАКЕТУ ТРАНЗАКЦІЙ (final process())]:");

        for (AbstractPaymentTransaction tx : ledger) {

            if (tx.process()) {

                System.out.println(
                        "✅ [" +
                                tx.getTxId() +
                                " | " +
                                tx.getPaymentChannel() +
                                "] Сума: " +
                                tx.getBaseAmountUah() +
                                " грн | Комісія: " +
                                tx.calculateFee() +
                                " грн | Всього: " +
                                tx.getTotalCharged() +
                                " грн"
                );

                totalTurnover += tx.getBaseAmountUah();
                totalFees += tx.calculateFee();
            }
        }

        System.out.println();
        System.out.println("[2. АВТОМАТИЧНИЙ АУДИТ МОЖЛИВОСТЕЙ (Pattern Matching instanceof)]:");

        for (AbstractPaymentTransaction tx : ledger) {

            if (tx instanceof CashbackCapable cashback) {

                double cash =
                        cashback.calculateCashback(
                                tx.getBaseAmountUah());

                totalCashback += cash;

                if (tx instanceof PremiumCardPayment) {

                    System.out.println(
                            "💰 [CashbackCapable] " +
                                    tx.getTxId() +
                                    ": розрахунковий 3% = 600 грн -> нараховано " +
                                    cash +
                                    " грн (Ліміт MAX_CASHBACK_UAH!)"
                    );
                } else {

                    System.out.println(
                            "💰 [CashbackCapable] " +
                                    tx.getTxId() +
                                    ": нараховано 1% крипто-бонусу = " +
                                    cash +
                                    " грн"
                    );
                }
            }

            if (tx instanceof BlockchainVerifiable blockchain) {

                System.out.println(
                        "⛓️ [BlockchainVerifiable] " +
                                tx.getTxId() +
                                ": Hash=" +
                                blockchain.getTxHash() +
                                ", Підтверджень=" +
                                blockchain.getConfirmations() +
                                " (Finalized: " +
                                blockchain.isFinalized() +
                                ")"
                );
            }

            if (tx instanceof Refundable refundable
                    && tx.getTxId().equals("TX-101")) {

                boolean refunded =
                        refundable.requestRefund(
                                "Подвійне списання");

                if (refunded) {

                    System.out.println(
                            "🔄 [Refundable] Спроба повернення TX-101 ('Подвійне списання'): УСПІШНО ПОВЕРНЕНО!"
                    );
                }
            }
        }

        System.out.println();
        System.out.println("[ПІДСУМКОВИЙ ЗВІТ ШЛЮЗУ]:");

        System.out.println(
                "Сумарний базовий оборот: "
                        + totalTurnover
                        + " грн"
        );

        System.out.println(
                "Сумарна комісія шлюзу: "
                        + totalFees
                        + " грн"
        );

        System.out.println(
                "Сумарний виплачений кешбек: "
                        + totalCashback
                        + " грн"
        );

        System.out.println("=========================================================================================");
    }
}
