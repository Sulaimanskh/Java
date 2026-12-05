package singleton_config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Constructor;

public class Main {

    public static void main(String[] args) {

        System.out.println("--- 1. اختبار الوصول العادي وتشارك البيانات ---");
        AppConfigManager config1 = AppConfigManager.getInstance();
        System.out.println("اسم التطبيق: " + config1.getSetting("app.name"));
        config1.updateSetting("app.name", "SpringBoot_Prep_App");

        AppConfigManager config2 = AppConfigManager.getInstance();
        System.out.println("الاسم بعد التعديل من مكان آخر: " + config2.getSetting("app.name"));
        System.out.println("هل المرجعان متطابقان؟ " + (config1 == config2));

        System.out.println("\n--- 2. اختبار تعدد المهام (Multi-threading) ---");
        Runnable task = () -> {
            AppConfigManager threadConfig = AppConfigManager.getInstance();
            System.out.println(Thread.currentThread().getName() + " -> HashCode: " + threadConfig.hashCode());
        };

        new Thread(task, "Thread-1").start();
        new Thread(task, "Thread-2").start();
        new Thread(task, "Thread-3").start();

        System.out.println("\n--- 3. اختبار الحماية ضد التسلسل (Serialization / Deserialization) ---");
        File tempFile = new File("config.ser");
        try {
            // حفظ الكائن في ملف
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tempFile))) {
                out.writeObject(config1);
            }

            // استرجاع الكائن والتحقق من بقاء نفس المرجع بفضل readResolve
            AppConfigManager deserializedConfig;
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(tempFile))) {
                deserializedConfig = (AppConfigManager) in.readObject();
            }

            System.out.println("HashCode الأصل: " + config1.hashCode());
            System.out.println("HashCode المسترجع: " + deserializedConfig.hashCode());
            System.out.println("هل نجحت الحماية وبقيت نسخة واحدة؟ " + (config1 == deserializedConfig));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }

        System.out.println("\n--- 4. اختبار محاولة اختراق الكلاس عبر Reflection ---");
        try {
            Constructor<AppConfigManager> constructor = AppConfigManager.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            AppConfigManager hackedInstance = constructor.newInstance();
            System.out.println("تم إنشاء نسخة إضافية: " + hackedInstance.hashCode());
        } catch (Exception e) {
            String message = (e.getCause() != null) ? e.getCause().getMessage() : e.getMessage();
            System.out.println("تم صد الاختراق بنجاح! السبب: " + message);
        }
    }
}