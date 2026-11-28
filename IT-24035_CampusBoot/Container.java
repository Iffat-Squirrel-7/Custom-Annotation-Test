import java.lang.reflect.Field;
import java.util.*;

public class Container {

    private final Map<String, Object> beans = new LinkedHashMap<>();

    public void scan(Class<?>... classes) {
        for (Class<?> cls : classes) {
            if (!cls.isAnnotationPresent(Component.class)) {
                System.out.println("[Container] Skipped: " + cls.getSimpleName() + " (no @Component)");
                continue;
            }
            String name = cls.getAnnotation(Component.class).value();
            if (name.isEmpty()) {
                String simple = cls.getSimpleName();
                name = Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
            }
            try {
                Object instance = cls.getDeclaredConstructor().newInstance();
                beans.put(name, instance);
                System.out.println("[Container] Registered: " + name + " (" + cls.getSimpleName() + ")");
            } catch (Exception e) {
                System.out.println("[Container] Skipped: " + cls.getSimpleName() + " (cannot instantiate: " + e + ")");
            }
        }
    }

    public void injectValues(Map<String, String> config) {
        for (Object bean : beans.values()) {
            Class<?> cls = bean.getClass();
            for (Field field : cls.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Value.class)) continue;

                String key = field.getAnnotation(Value.class).value();
                String raw = config.get(key);
                if (raw == null) {
                    System.out.println("[Container] Skipped: no config for key " + key);
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (type == int.class || type == Integer.class) {
                        field.set(bean, Integer.parseInt(raw.trim()));
                    } else if (type == String.class) {
                        field.set(bean, raw);
                    } else {
                        System.out.println("[Container] Skipped: unsupported type " + type.getSimpleName()
                                + " for " + cls.getSimpleName() + "." + field.getName());
                        continue;
                    }
                    System.out.println("[Container] Injected: " + key + " -> "
                            + cls.getSimpleName() + "." + field.getName());
                } catch (NumberFormatException e) {
                    System.out.println("[Container] Skipped: '" + raw + "' is not an int for " + key);
                } catch (IllegalAccessException e) {
                    System.out.println("[Container] Failed to inject " + key + ": " + e);
                }
            }
        }
    }

    public Object getBean(String name) {
        return beans.get(name);
    }

    // Helper used by Router
    public Collection<Object> getBeans() {
        return beans.values();
    }
}
