package mycraft.yuyears.neofavoriteitems.common.util;

import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReflectionHelperTest {
    @AfterEach
    void tearDown() {
        ReflectionHelper.setCacheTtlMillisForTesting(5 * 60 * 1000L);
        ReflectionHelper.clearCache();
    }

    @Test
    void readsInheritedMembersAndCachesThem() {
        Child child = new Child();

        assertEquals(7, ReflectionHelper.readIntField(child, "value"));
        assertEquals("hello", ReflectionHelper.invokeMethod(child, "text", String.class));
        assertEquals(1, ReflectionHelper.fieldCacheSizeForTesting());
        assertEquals(1, ReflectionHelper.methodCacheSizeForTesting());
    }

    @Test
    void negativeCacheEntriesCanBeInvalidatedAndExpired() {
        Child child = new Child();

        assertNull(ReflectionHelper.readIntField(child, "missing"));
        assertEquals(1, ReflectionHelper.fieldCacheSizeForTesting());

        ReflectionHelper.invalidateFieldCache(Child.class, "missing");
        assertEquals(0, ReflectionHelper.fieldCacheSizeForTesting());

        ReflectionHelper.setCacheTtlMillisForTesting(0L);
        assertNull(ReflectionHelper.readIntField(child, "missing"));
        ReflectionHelper.clearExpiredCacheEntries();
        assertEquals(0, ReflectionHelper.fieldCacheSizeForTesting());
    }

    @Test
    void missingOptionalMemberTypesDoNotBreakLookup() throws Exception {
        Class<?> screenClass = new OptionalScreenClassLoader().loadClass(OptionalScreen.class.getName());
        Object screen = screenClass.getDeclaredConstructor().newInstance();

        assertThrows(NoClassDefFoundError.class,
            () -> screenClass.getDeclaredMethod("findSlot", double.class, double.class));
        var method = ReflectionHelper.findMethodInHierarchy(screenClass, "findSlot", double.class, double.class);
        assertNotNull(method);
        assertEquals(ScreenBase.class, method.getDeclaringClass());
        assertEquals("parent", method.invoke(screen, 0.0, 0.0));
        assertNull(ReflectionHelper.invokeMethod(screen, "text", String.class));
    }

    @Test
    void keepsScreenSpecificSlotMethodBeforeParentMethod() throws Exception {
        CustomScreen screen = new CustomScreen();

        var method = ReflectionHelper.findMethodInHierarchy(screen.getClass(), "findSlot", double.class, double.class);

        assertNotNull(method);
        assertEquals(CustomScreen.class, method.getDeclaringClass());
        assertEquals("custom", method.invoke(screen, 0.0, 0.0));
    }

    private static class Parent {
        @SuppressWarnings("unused")
        private final int value = 7;

        public String text() {
            return "hello";
        }
    }

    private static final class Child extends Parent {
    }

    private static final class MissingOptionalType {
    }

    public static class ScreenBase {
        public Object findSlot(double mouseX, double mouseY) {
            return "parent";
        }
    }

    private static final class CustomScreen extends ScreenBase {
        @Override
        public Object findSlot(double mouseX, double mouseY) {
            return "custom";
        }
    }

    public static final class OptionalScreen extends ScreenBase {
        public String text() {
            return "available";
        }

        public void integrationMethod(MissingOptionalType type) {
        }
    }

    private static final class OptionalScreenClassLoader extends ClassLoader {
        private OptionalScreenClassLoader() {
            super(ReflectionHelperTest.class.getClassLoader());
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(MissingOptionalType.class.getName())) {
                throw new ClassNotFoundException(name);
            }
            if (!name.equals(OptionalScreen.class.getName())) {
                return super.loadClass(name, resolve);
            }

            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                String resourceName = "ReflectionHelperTest$OptionalScreen.class";
                try (InputStream resource = ReflectionHelperTest.class.getResourceAsStream(resourceName)) {
                    if (resource == null) {
                        throw new ClassNotFoundException(name);
                    }
                    byte[] classBytes = resource.readAllBytes();
                    loaded = defineClass(name, classBytes, 0, classBytes.length);
                } catch (IOException exception) {
                    throw new ClassNotFoundException(name, exception);
                }
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }
}
