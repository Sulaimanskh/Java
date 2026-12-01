package optional_ecommerce;

// يمثل بيانات العميل وقد يتوفر لديه بريد إلكتروني أو كوبون نشط أو لا
public class Customer {
    private int id;
    private String name;
    private String email;
    private Coupon activeCoupon;

    public Customer(int id, String name, String email, Coupon activeCoupon) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.activeCoupon = activeCoupon;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Coupon getActiveCoupon() {
        return activeCoupon;
    }
}