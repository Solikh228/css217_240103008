interface PaymentGateway {
    String charge(String accountId, long amountCents);
    boolean refund(String transactionId);
}

class StripeSdk {
    public String makePayment(String customer, double dollars) {
        if (dollars <= 0) throw new IllegalArgumentException("Invalid amount");
        return "stripe_tx_" + customer + "_" + (long)(dollars * 100);
    }

    public int reversePayment(String txId) {
        return 200;
    }
}

class PayPalLegacySdk {
    public String sendMoney(String email, String amountStr) {
        return "pp_tx_" + email + "_" + amountStr;
    }

    public String cancelTransaction(String id) {
        return "SUCCESS";
    }
}

class StripeSdkAdapter implements PaymentGateway {
    private StripeSdk stripe = new StripeSdk();

    public String charge(String accountId, long amountCents) {
        try {
            return stripe.makePayment(accountId, amountCents / 100.0);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Stripe charge failed: " + e.getMessage());
        }
    }

    public boolean refund(String transactionId) {
        return stripe.reversePayment(transactionId) == 200;
    }
}

class PayPalLegacyAdapter implements PaymentGateway {
    private PayPalLegacySdk paypal = new PayPalLegacySdk();

    public String charge(String accountId, long amountCents) {
        String dollars = String.format("%.2f", amountCents / 100.0);
        return paypal.sendMoney(accountId, dollars);
    }

    public boolean refund(String transactionId) {
        return "SUCCESS".equals(paypal.cancelTransaction(transactionId));
    }
}

public class Task10 {
    public static void main(String[] args) {
        PaymentGateway stripe = new StripeSdkAdapter();
        PaymentGateway paypal = new PayPalLegacyAdapter();

        String tx1 = stripe.charge("user_1", 1599);
        System.out.println("Stripe TX: " + tx1 + ", refunded: " + stripe.refund(tx1));

        String tx2 = paypal.charge("user@mail.com", 2500);
        System.out.println("PayPal TX: " + tx2 + ", refunded: " + paypal.refund(tx2));
    }
}