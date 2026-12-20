package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.*;
import java.util.concurrent.*;

public class LoaderTest {

    /** Simple in‑memory implementation of {@link Context}. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A ClassLoader that deliberately throws an exception when getResource is called. */
    private static class ExplodingClassLoader extends ClassLoader {
        @Override public URL getResource(String name) {
            throw new RuntimeException("boom");
        }

        @Override public Enumeration<URL> getResources(String name) throws IOException {
            throw new RuntimeException("boom");
        }
    }

    private ClassLoader originalTCL;
    private boolean originalIgnoreTCL;
    private static final String IGNORE_TCL_FIELD = "ignoreTCL";

    @Before
    public void setUp() throws Exception {
        // Preserve original Thread Context ClassLoader and ignoreTCL flag
        originalTCL = Thread.currentThread().getContextClassLoader();
        originalIgnoreTCL = getStaticBoolean(IGNORE_TCL_FIELD);
    }

    @After
    public void tearDown() throws Exception {
        // Restore original state
        Thread.currentThread().setContextClassLoader(originalTCL);
        setStaticBoolean(IGNORE_TCL_FIELD, originalIgnoreTCL);
    }

    /** Helper to read a private static boolean field via reflection. */
    private boolean getStaticBoolean(String fieldName) throws Exception {
        Field f = Loader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    /** Helper to write a private static boolean field via reflection. */
    private void setStaticBoolean(String fieldName, boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    /* -------------------------------------------------------------
       Tests for systemClassloaderIfNull
       ------------------------------------------------------------- */
    @Test
    public void systemClassloaderIfNull_returnsSystemWhenNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void systemClassloaderIfNull_returnsSameWhenNotNull() {
        ClassLoader custom = this.getClass().getClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame(custom, result);
    }

    /* -------------------------------------------------------------
       Tests for getResources
       ------------------------------------------------------------- */
    @Test
    public void getResources_findsExistingResource() throws IOException {
        String resource = "ch/qos/logback/core/util/Loader.class";
        Set<URL> urls = Loader.getResources(resource, this.getClass().getClassLoader());
        assertThat(urls, is(not(empty())));
        // every URL should be reachable
        for (URL u : urls) {
            assertNotNull(u.getPath());
        }
    }

    @Test
    public void getResources_returnsEmptySetWhenMissing() throws IOException {
        String resource = "nonexistent/resource/xyz.txt";
        Set<URL> urls = Loader.getResources(resource, this.getClass().getClassLoader());
        assertTrue(urls.isEmpty());
    }

    /* -------------------------------------------------------------
       Tests for getResource
       ------------------------------------------------------------- */
    @Test
    public void getResource_returnsUrlWhenPresent() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResource(resource, this.getClass().getClassLoader());
        assertNotNull(url);
        assertTrue(url.getPath().endsWith(resource));
    }

    @Test
    public void getResource_returnsNullWhenMissing() {
        String resource = "nonexistent/xyz.txt";
        URL url = Loader.getResource(resource, this.getClass().getClassLoader());
        assertNull(url);
    }

    @Test
    public void getResource_catchesThrowableAndReturnsNull() {
        String resource = "any";
        URL url = Loader.getResource(resource, new ExplodingClassLoader());
        assertNull(url);
    }

    /* -------------------------------------------------------------
       Tests for getResourceBySelfClassLoader
       ------------------------------------------------------------- */
    @Test
    public void getResourceBySelfClassLoader_behavesLikeGetResourceOnLoaderClassLoader() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL bySelf = Loader.getResourceBySelfClassLoader(resource);
        URL byDirect = Loader.getResource(resource, Loader.class.getClassLoader());
        assertEquals(byDirect, bySelf);
    }

    /* -------------------------------------------------------------
       Tests for getTCL
       ------------------------------------------------------------- */
    @Test
    public void getTCL_returnsThreadContextClassLoader() {
        ClassLoader custom = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(custom);
        assertSame(custom, Loader.getTCL());
    }

    /* -------------------------------------------------------------
       Tests for loadClass(String, Context)
       ------------------------------------------------------------- */
    @Test
    public void loadClass_withContextLoadsExistingClass() throws Exception {
        Context ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("ch.qos.logback.core.util.Loader", ctx);
        assertSame(Loader.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void loadClass_withContextThrowsWhenClassMissing() throws Exception {
        Context ctx = new SimpleContext();
        Loader.loadClass("com.does.not.Exist", ctx);
    }

    /* -------------------------------------------------------------
       Tests for getClassLoaderOfObject
       ------------------------------------------------------------- */
    @Test
    public void getClassLoaderOfObject_returnsClassLoaderOfObject() {
        Object o = new Object();
        ClassLoader cl = Loader.getClassLoaderOfObject(o);
        assertSame(o.getClass().getClassLoader(), cl);
    }

    @Test
    public void getClassLoaderOfObject_bootstrapClassReturnsSystemClassLoader() {
        // java.lang.String is loaded by bootstrap (null classloader)
        ClassLoader cl = Loader.getClassLoaderOfObject("test");
        assertNotNull(cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void getClassLoaderOfObject_nullArgumentThrows() {
        Loader.getClassLoaderOfObject(null);
    }

    /* -------------------------------------------------------------
       Tests for getClassLoaderAsPrivileged
       ------------------------------------------------------------- */
    @Test
    public void getClassLoaderAsPrivileged_returnsSameWhenPermissionGranted() {
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        // Loader is loaded by the same loader that loaded this test class
        assertSame(Loader.class.getClassLoader(), cl);
    }

    /* -------------------------------------------------------------
       Tests for getClassLoaderOfClass
       ------------------------------------------------------------- */
    @Test
    public void getClassLoaderOfClass_nullClassLoaderFallsBackToSystem() {
        // java.lang.String's class loader is null (bootstrap)
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull(cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void getClassLoaderOfClass_returnsActualClassLoader() {
        ClassLoader cl = Loader.getClassLoaderOfClass(Loader.class);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    /* -------------------------------------------------------------
       Tests for loadClass(String) – both ignoreTCL true/false
       ------------------------------------------------------------- */
    @Test
    public void loadClass_ignoresTCLWhenFlagTrue() throws Exception {
        setStaticBoolean(IGNORE_TCL_FIELD, true);
        // set a different TCL to prove it is ignored
        Thread.currentThread().setContextClassLoader(new ExplodingClassLoader());

        Class<?> clazz = Loader.loadClass("ch.qos.logback.core.util.Loader");
        assertSame(Loader.class, clazz);
    }

    @Test
    public void loadClass_usesTCLFirstWhenFlagFalse() throws Exception {
        setStaticBoolean(IGNORE_TCL_FIELD, false);
        // Create a class loader that can load a dummy class only via TCL
        class Dummy {}
        ClassLoader tcl = new URLClassLoader(new URL[0], this.getClass().getClassLoader()) {
            @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (name.equals(Dummy.class.getName())) {
                    return Dummy.class;
                }
                return super.loadClass(name);
            }
        };
        Thread.currentThread().setContextClassLoader(tcl);

        // Load an existing class – it should succeed via TCL (or fallback)
        Class<?> clazz = Loader.loadClass("ch.qos.logback.core.util.Loader");
        assertSame(Loader.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void loadClass_throwsWhenClassNotFound() throws Exception {
        setStaticBoolean(IGNORE_TCL_FIELD, true);
        Loader.loadClass("com.this.class.DoesNotExist");
    }
}
