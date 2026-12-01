package optional_ecommerce;

// يمثل كوبون خصم مع نسبة الخصم وحالة صلاحيته
public class Coupon {
    private String code;
    private double discountPercentage;
    private boolean isValid;

    public Coupon(String code, double discountPercentage, boolean isValid) {
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.isValid = isValid;
    }

    public String getCode() {
        return code;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public boolean isValid() {
        return isValid;
    }
}