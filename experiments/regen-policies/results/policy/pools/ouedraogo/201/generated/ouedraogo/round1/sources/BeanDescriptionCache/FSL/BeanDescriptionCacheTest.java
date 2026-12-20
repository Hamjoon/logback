package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /**
     * Minimal {@link Context} implementation required to instantiate
     * {@link BeanDescriptionCache} and {@link BeanDescriptionFactory}.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Simple concrete subclass of {@link BeanDescription} exposing a public ctor.
     */
    private static class TestBeanDescription extends BeanDescription {
        public TestBeanDescription(Class<?> clazz) {
            super(clazz,
                  Collections.emptyMap(),
                  Collections.emptyMap(),
                  Collections.emptyMap());
        }
    }

    /**
     * Test factory that counts how many times {@code create} is invoked and
     * returns a new {@link TestBeanDescription} each time.
     */
    private static class CountingBeanDescriptionFactory extends BeanDescriptionFactory {
        private int createCallCount = 0;

        public CountingBeanDescriptionFactory(Context context) {
            super();
            setContext(context);
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            createCallCount++;
            return new TestBeanDescription(clazz);
        }

        public int getCreateCallCount() {
            return createCallCount;
        }
    }

    /**
     * Helper to inject a custom {@link BeanDescriptionFactory} into a
     * {@link BeanDescriptionCache} instance via reflection.
     */
    private static void injectFactory(BeanDescriptionCache cache,
                                       BeanDescriptionFactory factory) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        f.set(cache, factory);
    }

    /**
     * Verify that the lazy‑initialisation of {@code beanDescriptionFactory}
     * works: the field is {@code null} before the first call and becomes
     * non‑null afterwards.
     */
    @Test
    public void testLazyFactoryInitialization() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Verify the private field is initially null
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        assertNull("factory should be null before first use", factoryField.get(cache));

        // Trigger getBeanDescription – this should create the default factory
        BeanDescription bd = cache.getBeanDescription(String.class);
        assertNotNull("BeanDescription must not be null", bd);

        // Now the factory field must be non‑null
        Object factory = factoryField.get(cache);
        assertNotNull("factory should have been lazily initialised", factory);
        assertTrue("factory must be an instance of BeanDescriptionFactory",
                factory instanceof BeanDescriptionFactory);
    }

    /**
     * The cache must return the *same* {@link BeanDescription} instance for
     * subsequent calls with the same class.
     */
    @Test
    public void testCacheReturnsSameInstanceForSameClass() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        CountingBeanDescriptionFactory countingFactory = new CountingBeanDescriptionFactory(ctx);
        injectFactory(cache, countingFactory);

        Class<?> target = java.util.Date.class;

        BeanDescription first = cache.getBeanDescription(target);
        BeanDescription second = cache.getBeanDescription(target);

        assertSame("Second call should return the cached instance", first, second);
        assertEquals("Factory should have been invoked exactly once",
                1, countingFactory.getCreateCallCount());
    }

    /**
     * Different classes must yield different {@link BeanDescription}
     * instances, and the factory must be invoked once per distinct class.
     */
    @Test
    public void testCacheHandlesMultipleClasses() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        CountingBeanDescriptionFactory countingFactory = new CountingBeanDescriptionFactory(ctx);
        injectFactory(cache, countingFactory);

        BeanDescription bdString = cache.getBeanDescription(String.class);
        BeanDescription bdInteger = cache.getBeanDescription(Integer.class);
        BeanDescription bdStringAgain = cache.getBeanDescription(String.class);

        // Different classes → different descriptions
        assertNotSame("String and Integer descriptions must differ", bdString, bdInteger);
        // Same class → same description (cached)
        assertSame("Repeated request for String must return cached instance", bdString, bdStringAgain);

        // Factory should have been called exactly twice (once per distinct class)
        assertEquals("Factory create() should be called once per distinct class",
                2, countingFactory.getCreateCallCount());
    }

    /**
     * Verify that the internal map really stores the mappings.
     * This uses reflection to inspect the private map.
     */
    @Test
    public void testInternalMapContent() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Use a real factory (no injection) – we only need to check the map content
        BeanDescription bd = cache.getBeanDescription(HashMap.class);
        assertNotNull(bd);

        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);

        assertTrue("Map must contain the requested class as key", internalMap.containsKey(HashMap.class));
        assertSame("Map value must be the same instance returned by getBeanDescription",
                bd, internalMap.get(HashMap.class));
    }

    /**
     * Edge case: requesting a description for {@code null} should result in a
     * {@link NullPointerException} from the underlying factory. The cache
     * itself does not guard against null, so the exception propagates.
     */
    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClass() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // This call is expected to throw NPE because BeanDescriptionFactory.create(null) will fail.
        cache.getBeanDescription(null);
    }
}
