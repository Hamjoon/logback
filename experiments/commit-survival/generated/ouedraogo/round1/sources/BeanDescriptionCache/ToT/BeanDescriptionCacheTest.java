package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanDescriptionCache}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>lazy creation of {@link BeanDescriptionFactory}</li>
 *   <li>caching semantics – the same class yields the same {@link BeanDescription}</li>
 *   <li>different classes receive distinct {@link BeanDescription} instances</li>
 *   <li>basic error handling when a {@code null} class is supplied</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied source or the listed signatures are used.
 * No external mocking frameworks are employed for library types; a tiny concrete
 * {@code SimpleContext} implementation is provided instead of mocking {@link Context}.
 */
public class BeanDescriptionCacheTest {

    /* --------------------------------------------------------------------- *
     *  Minimal stub for the {@link Context} interface – sufficient for the
     *  cache and the factory used in the tests.
     * --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* --------------------------------------------------------------------- *
     *  Test‑specific {@link BeanDescription} subclass exposing a public ctor.
     * --------------------------------------------------------------------- */
    private static class TestBeanDescription extends BeanDescription {
        public TestBeanDescription(Class<?> clazz) {
            super(clazz,
                  Collections.emptyMap(),
                  Collections.emptyMap(),
                  Collections.emptyMap());
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test‑specific factory that returns a predictable {@link BeanDescription}
     *  without touching the real implementation.
     * --------------------------------------------------------------------- */
    private static class TestBeanDescriptionFactory extends BeanDescriptionFactory {
        public TestBeanDescriptionFactory(Context context) {
            // ContextAwareBase does not have a public ctor that accepts Context,
            // so we construct via the default ctor and then set the context.
            super();
            setContext(context);
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            // Simulate the real factory by returning a simple description.
            return new TestBeanDescription(clazz);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to read (or write) private fields via reflection.
     * --------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        // remove final modifier if present (only needed for JDK >= 12)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~Modifier.FINAL);
        f.set(target, value);
    }

    /* --------------------------------------------------------------------- *
     *  1. Verify that the factory is lazily instantiated.
     * --------------------------------------------------------------------- */
    @Test
    public void lazyFactoryCreation_isDeferredUntilFirstUse() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        // At construction the factory must be null.
        assertNull("Factory should be null before any call", getPrivateField(cache, "beanDescriptionFactory"));

        // First call triggers creation.
        BeanDescription desc = cache.getBeanDescription(String.class);
        assertNotNull("Factory must have been created after first getBeanDescription", getPrivateField(cache, "beanDescriptionFactory"));
        assertNotNull("Returned description must not be null", desc);
        assertEquals("Returned description must refer to the requested class",
                     String.class, desc.getClazz());
    }

    /* --------------------------------------------------------------------- *
     *  2. The same class must always return the identical cached instance.
     * --------------------------------------------------------------------- */
    @Test
    public void sameClass_returnsSameBeanDescriptionInstance() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription first = cache.getBeanDescription(Integer.class);
        BeanDescription second = cache.getBeanDescription(Integer.class);

        assertSame("Subsequent calls for the same class must return the same instance", first, second);
    }

    /* --------------------------------------------------------------------- *
     *  3. Different classes receive different cached instances.
     * --------------------------------------------------------------------- */
    @Test
    public void differentClasses_getDistinctBeanDescriptions() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription descString = cache.getBeanDescription(String.class);
        BeanDescription descObject = cache.getBeanDescription(Object.class);

        assertNotSame("Different classes must not share the same BeanDescription", descString, descObject);
        assertEquals(String.class, descString.getClazz());
        assertEquals(Object.class, descObject.getClazz());
    }

    /* --------------------------------------------------------------------- *
     *  4. Inject a custom factory to make the test deterministic and verify
     *     that the cache really stores the instance supplied by the factory.
     * --------------------------------------------------------------------- */
    @Test
    public void customFactory_isUsedAndResultIsCached() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        // Replace the lazy‑created factory with our test factory.
        TestBeanDescriptionFactory testFactory = new TestBeanDescriptionFactory(new SimpleContext());
        setPrivateField(cache, "beanDescriptionFactory", testFactory);

        // Request a description – the factory will return our TestBeanDescription.
        BeanDescription desc = cache.getBeanDescription(Double.class);
        assertTrue("Returned description should be instance of TestBeanDescription",
                   desc instanceof TestBeanDescription);
        assertEquals(Double.class, desc.getClazz());

        // Second request must yield the exact same instance (cached).
        BeanDescription cachedAgain = cache.getBeanDescription(Double.class);
        assertSame("Cache must return the same instance on subsequent calls", desc, cachedAgain);
    }

    /* --------------------------------------------------------------------- *
     *  5. Edge case – passing {@code null} as the class argument.
     *     The implementation does not guard against null, so a NPE is expected
     *     from the underlying factory. The test asserts that the exception is
     *     indeed thrown.
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getBeanDescription_nullClass_throwsNPE() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        cache.getBeanDescription(null);   // should propagate NPE from factory.create(null)
    }
}
