package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanDescriptionCache}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correct handling of the {@code Context} supplied to the constructor.</li>
 *   <li>Lazy initialisation of the internal {@link BeanDescriptionFactory}.</li>
 *   <li>Cache behaviour – the same {@link BeanDescription} instance is returned for repeated calls with the same class.</li>
 *   <li>Factory delegation – a custom {@link BeanDescriptionFactory} is exercised to verify that it is invoked exactly once per class.</li>
 *   <li>Edge cases such as {@code null} arguments and distinct classes.</li>
 * </ul>
 *
 * <p>Only public APIs and concrete classes present in the supplied source are used.
 * No mocking frameworks are employed for library interfaces (the {@link Context}
 * interface is implemented by a lightweight test stub).
 */
public class BeanDescriptionCacheTest {

    /* -------------------------------------------------------------
     *  Minimal stub implementation of the Context interface.
     * ------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* -------------------------------------------------------------
     *  Test‑specific BeanDescription subclass exposing its ctor.
     * ------------------------------------------------------------- */
    private static class TestBeanDescription extends BeanDescription {
        TestBeanDescription(Class<?> clazz) {
            super(clazz,
                  Collections.emptyMap(),
                  Collections.emptyMap(),
                  Collections.emptyMap());
        }
    }

    /* -------------------------------------------------------------
     *  Test‑specific BeanDescriptionFactory that counts invocations.
     * ------------------------------------------------------------- */
    private static class CountingBeanDescriptionFactory extends BeanDescriptionFactory {
        private int invocationCount = 0;

        public CountingBeanDescriptionFactory(Context context) {
            // ContextAwareBase constructor does not need arguments; we just set the context.
            setContext(context);
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            invocationCount++;
            return new TestBeanDescription(clazz);
        }

        int getInvocationCount() {
            return invocationCount;
        }
    }

    /**
     * Helper to read the private {@code beanDescriptionFactory} field via reflection.
     */
    private static BeanDescriptionFactory getInternalFactory(BeanDescriptionCache cache) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        return (BeanDescriptionFactory) f.get(cache);
    }

    /**
     * Helper to read the private {@code classToBeanDescription} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, BeanDescription> getInternalCacheMap(BeanDescriptionCache cache) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        f.setAccessible(true);
        return (Map<Class<?>, BeanDescription>) f.get(cache);
    }

    /* -------------------------------------------------------------
     *  Test 1 – constructor correctly stores the supplied Context.
     * ------------------------------------------------------------- */
    @Test
    public void constructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        assertSame("Context supplied to constructor must be retrievable via getContext()",
                ctx, cache.getContext());
    }

    /* -------------------------------------------------------------
     *  Test 2 – lazy initialisation of BeanDescriptionFactory.
     * ------------------------------------------------------------- */
    @Test
    public void beanDescriptionFactory_isLazilyCreated() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Before any call, the factory field must be null.
        assertNull("Factory should be null before first use",
                getInternalFactory(cache));

        // Trigger creation by requesting a description.
        cache.getBeanDescription(String.class);

        // After the call, the factory must be non‑null.
        assertNotNull("Factory must be instantiated after first getBeanDescription() call",
                getInternalFactory(cache));
    }

    /* -------------------------------------------------------------
     *  Test 3 – cache returns the same BeanDescription for repeated calls.
     * ------------------------------------------------------------- */
    @Test
    public void getBeanDescription_returnsCachedInstance() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        BeanDescription first = cache.getBeanDescription(Integer.class);
        BeanDescription second = cache.getBeanDescription(Integer.class);

        assertSame("Repeated calls for the same class must return the identical BeanDescription instance",
                first, second);
    }

    /* -------------------------------------------------------------
     *  Test 4 – factory is invoked exactly once per distinct class.
     * ------------------------------------------------------------- */
    @Test
    public void factory_isInvokedOnlyOncePerClass() throws Exception {
        SimpleContext ctx = new SimpleContext();
        CountingBeanDescriptionFactory countingFactory = new CountingBeanDescriptionFactory(ctx);
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Inject our counting factory via reflection.
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        f.set(cache, countingFactory);

        // First request for String.class – factory should be called.
        BeanDescription bdString1 = cache.getBeanDescription(String.class);
        assertEquals("Factory should have been called once after first request",
                1, countingFactory.getInvocationCount());
        assertNotNull(bdString1);

        // Second request for String.class – factory must NOT be called again.
        BeanDescription bdString2 = cache.getBeanDescription(String.class);
        assertEquals("Factory must not be called again for the same class",
                1, countingFactory.getInvocationCount());
        assertSame(bdString1, bdString2);

        // Request for a different class – factory should be called again.
        BeanDescription bdInteger = cache.getBeanDescription(Integer.class);
        assertEquals("Factory should be called a second time for a new class",
                2, countingFactory.getInvocationCount());
        assertNotNull(bdInteger);
        assertNotSame(bdString1, bdInteger);
    }

    /* -------------------------------------------------------------
     *  Test 5 – internal cache map reflects inserted entries.
     * ------------------------------------------------------------- */
    @Test
    public void internalCacheMap_containsEntriesAfterCalls() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        cache.getBeanDescription(Double.class);
        cache.getBeanDescription(Float.class);

        Map<Class<?>, BeanDescription> map = getInternalCacheMap(cache);
        assertTrue("Cache map must contain Double.class entry", map.containsKey(Double.class));
        assertTrue("Cache map must contain Float.class entry", map.containsKey(Float.class));
        assertEquals("Cache map size must be 2 after two distinct requests", 2, map.size());
    }

    /* -------------------------------------------------------------
     *  Test 6 – passing null as the class argument results in NPE.
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void getBeanDescription_nullArgumentThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        cache.getBeanDescription(null); // should throw NPE because HashMap permits null key but factory.create(null) will NPE.
    }

    /* -------------------------------------------------------------
     *  Test 7 – distinct classes receive distinct BeanDescription objects.
     * ------------------------------------------------------------- */
    @Test
    public void distinctClassesYieldDistinctBeanDescriptions() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        BeanDescription bdString = cache.getBeanDescription(String.class);
        BeanDescription bdObject = cache.getBeanDescription(Object.class);

        assertNotSame("Different classes must produce different BeanDescription instances", bdString, bdObject);
        assertEquals("BeanDescription for String must reference String.class",
                String.class, bdString.getClazz());
        assertEquals("BeanDescription for Object must reference Object.class",
                Object.class, bdObject.getClazz());
    }
}
