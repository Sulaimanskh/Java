package concurrency_ecommerce;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FlashSaleApp {

    public static void main(String[] args) throws InterruptedException {
        int totalTickets = 100;
        int totalUsers = 1000;
        int serverThreads = 50;

        PaymentGateway gateway = new PaymentGateway();
        TicketBookingService bookingService = new TicketBookingService(totalTickets, gateway);
        ExecutorService serverPool = Executors.newFixedThreadPool(serverThreads);

        System.out.println("FLASH SALE STARTED! " + totalUsers + " users competing for " + totalTickets + " tickets...");
        long startTime = System.currentTimeMillis();

        // إرسال 1000 طلب حجز بشكل متزامن عبر مسبح الخيوط
        for (int i = 1; i <= totalUsers; i++) {
            final String userId = "User_" + i;
            serverPool.execute(() -> bookingService.bookTicket(userId));
        }

        serverPool.shutdown();
        serverPool.awaitTermination(1, TimeUnit.MINUTES);

        long endTime = System.currentTimeMillis();
        System.out.println("All 1000 requests processed in: " + ((endTime - startTime) / 1000.0) + " seconds.");

        bookingService.printFinalReport();
    }
}