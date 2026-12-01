package concurrency_ecommerce;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// إدارة حجز التذاكر وحماية المخزون والعدادات أثناء التنافس المتزامن
public class TicketBookingService {
    private int availableTickets;
    private final List<String> bookedUsers = new ArrayList<>();

    private final AtomicInteger totalAttempts = new AtomicInteger(0);
    private final AtomicInteger rejectedRequests = new AtomicInteger(0);
    private final AtomicInteger successfulPayments = new AtomicInteger(0);

    // قفل مستقل لحماية حالة المخزون وقائمة الحجوزات فقط
    private final Object inventoryLock = new Object();
    private final PaymentGateway paymentGateway;

    public TicketBookingService(int initialTickets, PaymentGateway paymentGateway) {
        this.availableTickets = initialTickets;
        this.paymentGateway = paymentGateway;
    }

    public void bookTicket(String userId) {
        totalAttempts.incrementAndGet();

        boolean ticketReserved = false;

        // حجز مؤقت داخل منطقة حرجة قصيرة لتقليل فترة الانتظار
        synchronized (inventoryLock) {
            if (availableTickets > 0) {
                availableTickets--;
                bookedUsers.add(userId);
                ticketReserved = true;
            }
        }

        if (!ticketReserved) {
            rejectedRequests.incrementAndGet();
            return;
        }

        // تنفيذ الدفع خارج قفل المخزون
        boolean paid = paymentGateway.processPayment(userId);
        if (paid) {
            successfulPayments.incrementAndGet();
        } else {
            // إعادة التذكرة للمخزون في حال تعذر إتمام الدفع
            synchronized (inventoryLock) {
                bookedUsers.remove(userId);
                availableTickets++;
            }
            rejectedRequests.incrementAndGet();
        }
    }

    public void printFinalReport() {
        System.out.println("\n==================================================");
        System.out.println("           FLASH SALE FINAL AUDIT REPORT          ");
        System.out.println("==================================================");
        System.out.println("Total Requests Received : " + totalAttempts.get());
        System.out.println("Tickets Remaining       : " + availableTickets);
        System.out.println("Booked Users Count      : " + bookedUsers.size());
        System.out.println("Successful Payments     : " + successfulPayments.get());
        System.out.println("Rejected / Failed       : " + rejectedRequests.get());
        System.out.println("Math Check (Booked+Rej) : " + (bookedUsers.size() + rejectedRequests.get()) + " (Must equal Total)");
        System.out.println("==================================================");
    }
}