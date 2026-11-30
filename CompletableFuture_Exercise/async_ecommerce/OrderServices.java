package async_ecommerce;

// خدمات محاكاة لجلب السعر، حساب الشحن، وجلب نقاط الولاء
public class OrderServices {

    public double fetchProductPrice(String productId) {
        System.out.println("   [Service-Price]    Fetching price for " + productId + " on -> " + Thread.currentThread().getName());
        simulateDelay(1500);
        return 200.0;
    }

    public double calculateShipping(String city) {
        System.out.println("   [Service-Shipping] Calculating shipping to " + city + " on -> " + Thread.currentThread().getName());
        simulateDelay(1500);
        return 25.0;
    }

    public double fetchLoyaltyDiscount(String userId, boolean simulateFailure) {
        System.out.println("   [Service-Points]   Fetching loyalty points for " + userId + " on -> " + Thread.currentThread().getName());
        simulateDelay(1000);

        if (simulateFailure) {
            throw new RuntimeException("Loyalty Points Microservice is DOWN!");
        }
        return 15.0;
    }

    private void simulateDelay(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}