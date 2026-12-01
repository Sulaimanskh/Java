package optional_ecommerce;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

// مخزن بيانات تجريبي للعملاء يعيد Optional لتفادي إرجاع null مباشرة
public class CustomerRepository {
    private final List<Customer> database = Arrays.asList(
        new Customer(1, "أحمد", "AHMED@STORE.COM", new Coupon("SAVE20", 0.20, true)),
        new Customer(2, "سارة", null, new Coupon("EXPIRED10", 0.10, false)),
        new Customer(3, "خالد", "khaled@store.com", null)
    );

    public Optional<Customer> findById(int id) {
        return database.stream()
            .filter(customer -> customer.getId() == id)
            .findFirst();
    }
}