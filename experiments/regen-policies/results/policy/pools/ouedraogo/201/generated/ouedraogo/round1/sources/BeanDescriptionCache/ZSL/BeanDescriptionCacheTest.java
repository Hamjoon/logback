package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * Only the methods used by {@link ContextAwareBase} are provided.
     */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Minimal {@link StatusManager} implementation – does nothing.
     */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { }
        @Override public void add(Status status, int i) { }
        @Override public void add(Status status, int i, String s) { }
        @Override public void add(Status status, int i, String s, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1) { }
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, Throwable throwable, String s1) { }
        @Override public void add(Status status, int i, String s, Throwable throwable, String s1, String s2) { }
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable, String s2) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, Throwable throwable) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) { }
        @Override public void add(Status status, int i, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, Throwable throwable) { }
        @Override public void add(Status status) { }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public java.util.List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) { }
        @Override public void reset() { }
    }

    /**
     * Dummy {@link BeanDescription} that simply stores the class and empty maps.
     */
    private static class DummyBeanDescription extends BeanDescription {
        public DummyBeanDescription(Class<?> clazz) {
            super(clazz,
                  Collections.emptyMap(),
                  Collections.emptyMap(),
                  Collections.emptyMap());
        }
    }

    /**
     * Stub {@link BeanDescriptionFactory} that counts how many times {@code create}
     * is invoked and returns a {@link DummyBeanDescription}.
     */
    private static class StubBeanDescriptionFactory extends BeanDescriptionFactory {
        private int createCallCount = 0;

        @Override
        public BeanDescription create(Class<?> clazz) {
            createCallCount++;
            return new DummyBeanDescription(clazz);
        }

        public int getCreateCallCount() {
            return createCallCount;
        }
    }

    /**
     * Helper to inject a stub factory into a {@link BeanDescriptionCache} instance
     * via reflection.
     */
    private void injectFactory(BeanDescriptionCache cache, StubBeanDescriptionFactory factory) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        f.set(cache, factory);
    }

    /**
     * Helper to read the internal cache map for assertions.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, BeanDescription> getInternalMap(BeanDescriptionCache cache) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        f.setAccessible(true);
        return (Map<Class<?>, BeanDescription>) f.get(cache);
    }

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        assertSame("Context supplied to constructor must be returned by getContext()", ctx, cache.getContext());
    }

    @Test
    public void testGetBeanDescriptionCreatesAndCaches() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        StubBeanDescriptionFactory stubFactory = new StubBeanDescriptionFactory();
        injectFactory(cache, stubFactory);

        // First request for String.class – factory should be invoked.
        BeanDescription bd1 = cache.getBeanDescription(String.class);
        assertNotNull("BeanDescription should not be null", bd1);
        assertEquals("Returned BeanDescription must refer to the requested class",
                     String.class, bd1.getClazz());
        assertEquals("Factory.create should have been called once", 1, stubFactory.getCreateCallCount());

        Map<Class<?>, BeanDescription> map = getInternalMap(cache);
        assertEquals("Cache map should contain exactly one entry after first retrieval", 1, map.size());
        assertTrue("Cache must contain the key String.class", map.containsKey(String.class));
        assertSame("Cached instance must be the same as the one returned", bd1, map.get(String.class));

        // Second request for the same class – should hit cache, no new factory call.
        BeanDescription bd2 = cache.getBeanDescription(String.class);
        assertSame("Subsequent call for same class must return the cached instance", bd1, bd2);
        assertEquals("Factory.create should still have been called only once", 1, stubFactory.getCreateCallCount());

        // Request a different class – factory should be invoked again.
        BeanDescription bd3 = cache.getBeanDescription(Integer.class);
        assertNotNull(bd3);
        assertEquals(Integer.class, bd3.getClazz());
        assertEquals("Factory.create should have been called twice after distinct class", 2, stubFactory.getCreateCallCount());

        assertEquals("Cache map should now contain two entries", 2, getInternalMap(cache).size());
        assertTrue("Cache must contain Integer.class key", getInternalMap(cache).containsKey(Integer.class));
    }

    @Test
    public void testCacheIsIndependentForDifferentClasses() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        StubBeanDescriptionFactory factory = new StubBeanDescriptionFactory();
        injectFactory(cache, factory);

        Class<?>[] classes = { java.util.List.class, java.util.Set.class, java.util.Map.class };
        BeanDescription[] descriptions = new BeanDescription[classes.length];

        for (int i = 0; i < classes.length; i++) {
            descriptions[i] = cache.getBeanDescription(classes[i]);
            assertNotNull("Description for " + classes[i] + " should not be null", descriptions[i]);
            assertEquals(classes[i], descriptions[i].getClazz());
        }

        assertEquals("Factory should have been called once per distinct class", classes.length, factory.getCreateCallCount());

        // Verify that each cached instance is distinct and correctly stored.
        Map<Class<?>, BeanDescription> map = getInternalMap(cache);
        assertEquals("Cache size must match number of distinct classes", classes.length, map.size());
        for (int i = 0; i < classes.length; i++) {
            assertSame("Cached instance must match returned instance for " + classes[i],
                       descriptions[i], map.get(classes[i]));
        }
    }
}
