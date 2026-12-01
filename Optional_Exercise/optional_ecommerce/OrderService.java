package optional_ecommerce;

import java.util.Optional;

// منطق حساب السعر النهائي وتجهيز الإشعارات بالاعتماد على Optional
public class OrderService {
    private final CustomerRepository customerRepository;

    public OrderService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // استخراج البريد وتوحيده بحروف صغيرة، أو إرجاع بريد افتراضي عند غيابه
    public String getCustomerNotificationEmail(int customerId) {
        return customerRepository.findById(customerId)
            .flatMap(customer -> Optional.ofNullable(customer.getEmail()))
            .map(String::toLowerCase)
            .orElse("no-email@store.com");
    }

    // تطبيق الكوبون الصالح فقط على السعر الأصلي، أو رمي استثناء إذا لم يوجد العميل
    public double calculateFinalPrice(int customerId, double originalPrice) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new RuntimeException("العميل غير موجود"));

        return Optional.ofNullable(customer.getActiveCoupon())
            .filter(Coupon::isValid)
            .map(coupon -> originalPrice - (originalPrice * coupon.getDiscountPercentage()))
            .orElse(originalPrice);
    }

    // تنفيذ إجراء الإشعار فقط في حال وجود العميل
    public void notifyCustomerIfExists(int customerId) {
        customerRepository.findById(customerId)
            .ifPresent(customer -> System.out.println("تم تأكيد طلب العميل: " + customer.getName()));
    }
}