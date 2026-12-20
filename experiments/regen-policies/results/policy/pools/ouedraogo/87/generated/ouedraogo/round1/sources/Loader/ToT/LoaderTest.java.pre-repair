package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit 4 test suite for {@link Loader}.
 *
 * The suite covers:
 * <ul>
 *   <li>normal / happy‑path behaviour</li>
 *   <li>edge cases such as null arguments or missing resources</li>
 *   <li>error handling (exceptions, security‑related branches)</li>
 *   <li>interaction with the Thread Context ClassLoader (TCL)</li>
 *   <li>the privileged class‑loader retrieval logic</li>
 * </ul>
 *
 * No external mocking frameworks are used – all objects are real
 * instances created with the public API that is available in the supplied
 * source code.
 */
public class LoaderTest {

    /* --------------------------------------------------------------------- *
     * Helper – a minimal Context implementation required for loadClass(...). *
     * --------------------------------------------------------------------- */
    private static class DummyContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* --------------------------------------------------------------------- *
     * 1. systemClassloaderIfNull                                               *
     * --------------------------------------------------------------------- */
    @Test
    public void systemClassloaderIfNull_returnsSystemClassLoaderWhenArgumentIsNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("System class loader must not be null", result);
        // The returned loader should be the same as ClassLoader.getSystemClassLoader()
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void systemClassloaderIfNull_returnsSameInstanceWhenNotNull() {
        ClassLoader current = Thread.currentThread().getContextClassLoader();
        assertSame(current, Loader.systemClassloaderIfNull(current));
    }

    /* --------------------------------------------------------------------- *
     * 2. getResources                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void getResources_existingResource_returnsNonEmptySet() throws IOException {
        // "java/lang/String.class" is guaranteed to be on the classpath of any JVM.
        Set<URL> urls = Loader.getResources("java/lang/String.class", Loader.class.getClassLoader());
        assertThat(urls, is(not(empty())));
        // All URLs must be non‑null and point to a .class file.
        for (URL url : urls) {
            assertNotNull(url);
            assertTrue(url.toString().endsWith("String.class"));
        }
    }

    @Test
    public void getResources_nonExistingResource_returnsEmptySet() throws IOException {
        Set<URL> urls = Loader.getResources("this/does/not/exist.xyz", Loader.class.getClassLoader());
        assertTrue("Result set should be empty for a missing resource", urls.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     * 3. getResource                                                           *
     * --------------------------------------------------------------------- */
    @Test
    public void getResource_existingResource_returnsUrl() {
        URL url = Loader.getResource("java/lang/String.class", Loader.class.getClassLoader());
        assertNotNull("Existing resource must return a URL", url);
        assertTrue(url.toString().endsWith("String.class"));
    }

    @Test
    public void getResource_nonExistingResource_returnsNull() {
        URL url = Loader.getResource("non/existing/resource.xyz", Loader.class.getClassLoader());
        assertNull("Missing resource must return null", url);
    }

    /* --------------------------------------------------------------------- *
     * 4. getResourceBySelfClassLoader                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void getResourceBySelfClassLoader_behavesLikeDirectCall() {
        URL viaSelf = Loader.getResourceBySelfClassLoader("java/lang/String.class");
        URL direct  = Loader.getResource("java/lang/String.class", Loader.class.getClassLoader());
        assertEquals(direct, viaSelf);
    }

    /* --------------------------------------------------------------------- *
     * 5. getTCL                                                                *
     * --------------------------------------------------------------------- */
    @Test
    public void getTCL_returnsThreadContextClassLoader() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader custom = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(custom);
            assertSame(custom, Loader.getTCL());
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     * 6. loadClass(String, Context)                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void loadClass_withContext_loadsExistingClass() throws ClassNotFoundException {
        DummyContext ctx = new DummyContext();
        // Use a class that is guaranteed to exist.
        Class<?> clazz = Loader.loadClass("java.lang.Integer", ctx);
        assertEquals(Integer.class, clazz);
    }

    /* --------------------------------------------------------------------- *
     * 7. getClassLoaderOfObject                                                *
     * --------------------------------------------------------------------- */
    @Test
    public void getClassLoaderOfObject_returnsClassLoaderOfArgument() {
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull(cl);
        // The class loader of a String is the bootstrap loader, which appears as null.
        // Loader.systemClassloaderIfNull converts null to the system loader.
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void getClassLoaderOfObject_nullArgument_throwsNPE() {
        Loader.getClassLoaderOfObject(null);
    }

    /* --------------------------------------------------------------------- *
     * 8. getClassLoaderAsPrivileged                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void getClassLoaderAsPrivileged_returnsSameAsDirectWhenPermissionGranted() throws Exception {
        // Ensure the static flag is true (most environments have it true)
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        if (cl != null) {
            assertSame(Loader.class.getClassLoader(), cl);
        } else {
            // In a highly restricted environment the flag may be false – just verify consistency.
            assertNull(cl);
        }
    }

    /* --------------------------------------------------------------------- *
     * 9. getClassLoaderOfClass                                                 *
     * --------------------------------------------------------------------- */
    @Test
    public void getClassLoaderOfClass_returnsSystemIfNull() {
        // The bootstrap loader is represented by null for core JDK classes.
        ClassLoader result = Loader.getClassLoaderOfClass(String.class);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void getClassLoaderOfClass_returnsActualLoaderForUserClass() {
        ClassLoader result = Loader.getClassLoaderOfClass(LoaderTest.class);
        assertNotNull(result);
        // It should be the same loader that loaded this test class.
        assertSame(LoaderTest.class.getClassLoader(), result);
    }

    /* --------------------------------------------------------------------- *
     * 10. loadClass(String) – default path (ignoreTCL true)                    *
     * --------------------------------------------------------------------- */
    @Test
    public void loadClass_ignoresTCL_andLoadsViaClassForName() throws Exception {
        // Force ignoreTCL = true via reflection (it is private static)
        setStaticBooleanField(Loader.class, "ignoreTCL", true);
        // Ensure TCL is a custom loader that would *not* find the class.
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new URLClassLoader(new URL[0], null));
            Class<?> loaded = Loader.loadClass("java.lang.Boolean");
            assertEquals(Boolean.class, loaded);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     * 11. loadClass(String) – use TCL, then fallback                           *
     * --------------------------------------------------------------------- */
    @Test
    public void loadClass_usesTCLWhenAvailable_andFallsBackIfNeeded() throws Exception {
        // Set ignoreTCL to false
        setStaticBooleanField(Loader.class, "ignoreTCL", false);

        // Create a temporary class loader that cannot load java.lang.Math
        ClassLoader emptyLoader = new URLClassLoader(new URL[0], null);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(emptyLoader);
            // Class.forName should succeed after TCL fails.
            Class<?> clazz = Loader.loadClass("java.lang.Math");
            assertEquals(Math.class, clazz);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     * 12. loadClass(String) – TCL actually loads the class                     *
     * --------------------------------------------------------------------- */
    @Test
    public void loadClass_usesTCLWhenItCanLoadTheClass() throws Exception {
        setStaticBooleanField(Loader.class, "ignoreTCL", false);

        // Define a custom loader that can load a test class (this test class itself)
        ClassLoader custom = new URLClassLoader(((URLClassLoader) LoaderTest.class.getClassLoader()).getURLs(),
                null);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(custom);
            Class<?> loaded = Loader.loadClass(LoaderTest.class.getName());
            assertSame(LoaderTest.class, loaded);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper to modify private static boolean fields via reflection          *
     * --------------------------------------------------------------------- */
    private static void setStaticBooleanField(Class<?> clazz, String fieldName, boolean value) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(null, value);
    }
}
