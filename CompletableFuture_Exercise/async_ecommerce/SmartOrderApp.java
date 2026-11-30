package async_ecommerce;

import java.util.concurrent.CompletableFuture;

public class SmartOrderApp {

    public static void main(String[] args) {
        OrderServices services = new OrderServices();
        CheckoutEngine engine = new CheckoutEngine(services, 4);

        // حالة 1: جميع الخدمات تستجيب بشكل طبيعي
        System.out.println(">>> TEST 1: Normal Checkout (All Services Healthy) <<<");
        long start1 = System.currentTimeMillis();

        CompletableFuture<Void> order1 = engine.processCheckout("User_Ahmed", "Laptop_Pro", "Sanaa", false);
        System.out.println("[Main Thread] I triggered Order 1 and I am completely FREE!\n");

        order1.join();
        long end1 = System.currentTimeMillis();
        System.out.println("==> Order 1 Total Execution Time: " + ((end1 - start1) / 1000.0) + " seconds.\n");

        // حالة 2: فشل خدمة الخصومات والاعتماد على قيمة بديلة
        System.out.println(">>> TEST 2: Resilient Checkout (Points Service Crashes!) <<<");
        long start2 = System.currentTimeMillis();

        CompletableFuture<Void> order2 = engine.processCheckout("User_Sara", "Phone_X", "Aden", true);
        order2.join();

        long end2 = System.currentTimeMillis();
        System.out.println("==> Order 2 Total Execution Time: " + ((end2 - start2) / 1000.0) + " seconds.");

        engine.shutdown();
    }
}