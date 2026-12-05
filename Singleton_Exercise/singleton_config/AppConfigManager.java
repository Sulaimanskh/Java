package singleton_config;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// مدير إعدادات بنمط Singleton آمن مع تعدد الخيوط والتسلسل والـ Reflection
public class AppConfigManager implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // volatile لضمان رؤية التحديثات والمراجعة الصحيحة للنسخة بين الخيوط
    private static volatile AppConfigManager instance;

    private final Map<String, String> settings = new ConcurrentHashMap<>();

    private AppConfigManager() {
        // منع إنشاء نسخة إضافية عبر Reflection إذا تم تهيئة الكائن مسبقاً
        if (instance != null) {
            throw new IllegalStateException("Use getInstance() to access the single instance.");
        }
        settings.put("app.name", "ECommerce_Core");
        settings.put("app.env", "dev");
    }

    public static AppConfigManager getInstance() {
        if (instance == null) {
            synchronized (AppConfigManager.class) {
                if (instance == null) {
                    instance = new AppConfigManager();
                }
            }
        }
        return instance;
    }

    public String getSetting(String key) {
        return settings.get(key);
    }

    public void updateSetting(String key, String value) {
        settings.put(key, value);
    }

    // إعادة النسخة الوحيدة القائمة أثناء Deserialization لمنع تعدد النسخ
    @Serial
    private Object readResolve() {
        return getInstance();
    }
}