import java.util.List;

interface CartCalculator {
    double calculateTotal(List<Double> items);
}

class BaseCartCalculator implements CartCalculator {
    public double calculateTotal(List<Double> items) {
        double sum = 0;
        for (double price : items) sum += price;
        return sum;
    }
}

class PercentageCouponDecorator implements CartCalculator {
    private CartCalculator next;
    private double percent;

    public PercentageCouponDecorator(CartCalculator next, double percent) {
        this.next = next;
        this.percent = percent;
    }

    public double calculateTotal(List<Double> items) {
        return next.calculateTotal(items) * (1 - percent / 100.0);
    }
}

class FlatVoucherDecorator implements CartCalculator {
    private CartCalculator next;
    private double discount;

    public FlatVoucherDecorator(CartCalculator next, double discount) {
        this.next = next;
        this.discount = discount;
    }

    public double calculateTotal(List<Double> items) {
        return Math.max(0, next.calculateTotal(items) - discount);
    }
}

class RegionalTaxDecorator implements CartCalculator {
    private CartCalculator next;
    private double taxRate;

    public RegionalTaxDecorator(CartCalculator next, double taxRate) {
        this.next = next;
        this.taxRate = taxRate;
    }

    public double calculateTotal(List<Double> items) {
        return next.calculateTotal(items) * (1 + taxRate / 100.0);
    }
}

class FreeShippingThresholdDecorator implements CartCalculator {
    private CartCalculator next;
    private double threshold;
    private double shippingFee;

    public FreeShippingThresholdDecorator(CartCalculator next, double threshold, double shippingFee) {
        this.next = next;
        this.threshold = threshold;
        this.shippingFee = shippingFee;
    }

    public double calculateTotal(List<Double> items) {
        double subtotal = next.calculateTotal(items);
        return subtotal >= threshold ? subtotal : subtotal + shippingFee;
    }
}

public class Task07 {
    public static void main(String[] args) {
        List<Double> cart = List.of(50.0, 40.0, 30.0); 

        
        CartCalculator calc = new BaseCartCalculator();
        calc = new PercentageCouponDecorator(calc, 10);       
        calc = new FlatVoucherDecorator(calc, 15);           
        calc = new FreeShippingThresholdDecorator(calc, 100, 10); 
        calc = new RegionalTaxDecorator(calc, 12);            

        System.out.printf("Final total: $%.2f%n", calc.calculateTotal(cart));
    }
}