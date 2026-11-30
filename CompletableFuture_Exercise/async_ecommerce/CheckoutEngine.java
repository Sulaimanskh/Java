package async_ecommerce;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// تنسيق خطوات إتمام الطلب بشكل غير متزامن والدمج بين النتائج
public class CheckoutEngine {
    private final OrderServices services;
    private final ExecutorService executor;

    public CheckoutEngine(OrderServices services, int threadPoolSize) {
        this.services = services;
        this.executor = Executors.newFixedThreadPool(threadPoolSize);
    }

    public CompletableFuture<Void> processCheckout(String userId, String productId, String city, boolean simulatePointsFailure) {

        // جلب السعر وتطبيق ضريبة 15%
        CompletableFuture<Double> taxedPriceFuture = CompletableFuture
            .supplyAsync(() -> services.fetchProductPrice(productId), executor)
            .thenApply(rawPrice -> {
                double taxed = rawPrice * 1.15;
                System.out.println("   [Pipeline-Tax]     Applied 15% tax. New price: $" + taxed);
                return taxed;
            });

        // حساب تكلفة الشحن بالتوازي
        CompletableFuture<Double> shippingFuture = CompletableFuture
            .supplyAsync(() -> services.calculateShipping(city), executor);

        // جلب قيمة الخصم مع قيمة افتراضية 0.0 عند تعذر الخدمة
        CompletableFuture<Double> discountFuture = CompletableFuture
            .supplyAsync(() -> services.fetchLoyaltyDiscount(userId, simulatePointsFailure), executor)
            .exceptionally(ex -> {
                String reason = (ex.getCause() != null) ? ex.getCause().getMessage() : ex.getMessage();
                System.out.println("   [WARNING-Fallback] Points service failed (" + reason + "). Applying $0.0 discount.");
                return 0.0;
            });

        // دمج السعر بعد الضريبة والشحن ثم طرح الخصم
        CompletableFuture<Double> finalTotalFuture = taxedPriceFuture
            .thenCombine(shippingFuture, (taxedPrice, shipping) -> taxedPrice + shipping)
            .thenCombine(discountFuture, (subTotal, discount) -> {
                double finalAmount = subTotal - discount;
                System.out.println("   [Pipeline-Calc]    Combined all 3 results. Final Total: $" + finalAmount);
                return finalAmount;
            });

        // طباعة الفاتورة وإرسال تأكيد الإشعار
        return finalTotalFuture
            .thenAccept(total -> {
                System.out.println("\n   ==========================================");
                System.out.println("   INVOICE READY FOR USER: " + userId);
                System.out.println("   TOTAL AMOUNT PAID:      $" + total);
                System.out.println("   ==========================================\n");
            })
            .thenRun(() ->
                System.out.println("   [Notification] Confirmation email/SMS sent to " + userId + "!")
            );
    }

    public void shutdown() {
        executor.shutdown();
    }
}