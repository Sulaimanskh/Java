package concurrency_ecommerce;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

// بوابة دفع تستخدم قفلاً عادلاً (fair) مع مهلة انتظار لتجنب التعليق الطويل
public class PaymentGateway {
    private final ReentrantLock paymentLock = new ReentrantLock(true);

    public boolean processPayment(String userId) {
        boolean isLocked = false;
        try {
            // محاولة الحصول على القفل خلال 500 مللي ثانية
            isLocked = paymentLock.tryLock(500, TimeUnit.MILLISECONDS);

            if (isLocked) {
                Thread.sleep(10);
                return true;
            } else {
                System.out.println("   [Payment-Timeout] Gateway busy for " + userId + ". Retrying later...");
                return false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (isLocked) {
                paymentLock.unlock();
            }
        }
    }
}