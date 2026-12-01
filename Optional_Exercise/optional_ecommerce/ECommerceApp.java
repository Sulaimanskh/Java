package optional_ecommerce;

public class ECommerceApp {

    public static void main(String[] args) {
        CustomerRepository repo = new CustomerRepository();
        OrderService service = new OrderService(repo);

        System.out.println("--- اختبار 1: عميل بكوبون صالح وإيميل ---");
        System.out.println("إيميل أحمد: " + service.getCustomerNotificationEmail(1));
        System.out.println("سعر طلب أحمد (الأصلي 100): " + service.calculateFinalPrice(1, 100.0));

        System.out.println("\n--- اختبار 2: عميلة بدون إيميل وكوبون منتهي ---");
        System.out.println("إيميل سارة: " + service.getCustomerNotificationEmail(2));
        System.out.println("سعر طلب سارة (الأصلي 100): " + service.calculateFinalPrice(2, 100.0));

        System.out.println("\n--- اختبار 3: عميل بدون كوبون ---");
        System.out.println("إيميل خالد: " + service.getCustomerNotificationEmail(3));
        System.out.println("سعر طلب خالد (الأصلي 100): " + service.calculateFinalPrice(3, 100.0));

        System.out.println("\n--- اختبار 4: الإشعارات ومعالجة الأخطاء ---");
        service.notifyCustomerIfExists(1);
        service.notifyCustomerIfExists(99);

        try {
            service.calculateFinalPrice(99, 100.0);
        } catch (RuntimeException e) {
            System.out.println("نجح الاختبار في صيد الخطأ: " + e.getMessage());
        }
    }
}