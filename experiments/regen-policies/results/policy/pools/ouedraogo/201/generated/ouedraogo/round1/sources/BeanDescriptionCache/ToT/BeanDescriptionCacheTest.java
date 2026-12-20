package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.*;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /**
     * Minimal stub implementation of {@link Context} that satisfies the compiler.
     * All methods return simple defaults – sufficient for the tests that only
     * need a non‑null context instance.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private String name = "simple";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null; // not required for the cache tests
        }

        @Override
        public ExecutorService getExecutorService() {
            return null; // not required for the cache tests
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Simple POJO used to verify that {@link BeanDescription} correctly
     * discovers getters, setters and adders.
     */
    public static class SampleBean {
        private String name;
        private int count;

        public String getName() { return name; }

        public void setName(String name) { this.name = name; }

        public int getCount() { return count; }

        public void setCount(int count) { this.count = count; }

        // an "adder" method – Logback treats methods named addXxx as adders
        public void addItem(String item) { /* no‑op for test */ }
    }

    /**
     * Verify that the cache creates a BeanDescription on first request,
     * stores it, and returns the same instance on subsequent calls.
     */
    @Test
    public void testGetBeanDescriptionCreatesAndCaches() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription bd1 = cache.getBeanDescription(SampleBean.class);
        assertNotNull("First call should create a BeanDescription", bd1);

        BeanDescription bd2 = cache.getBeanDescription(SampleBean.class);
        assertSame("Second call should return the cached instance", bd1, bd2);
    }

    /**
     * The {@link BeanDescriptionFactory} is lazily instantiated.
     * Before any call to {@code getBeanDescription} the internal field must be {@code null},
     * and after the first call it must be non‑null.
     */
    @Test
    public void testFactoryLazyInitialization() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        // Use reflection to inspect the private field
        java.lang.reflect.Field factoryField = BeanDescriptionCache.class
                .getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        assertNull("Factory should be null before first use", factoryField.get(cache));

        // Trigger creation
        cache.getBeanDescription(String.class);

        Object factoryInstance = factoryField.get(cache);
        assertNotNull("Factory should be instantiated after first use", factoryInstance);
        assertTrue("Factory should be of type BeanDescriptionFactory",
                factoryInstance instanceof BeanDescriptionFactory);
    }

    /**
     * Different classes must receive different {@link BeanDescription} objects.
     */
    @Test
    public void testDifferentClassesYieldDifferentDescriptions() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription bdString = cache.getBeanDescription(String.class);
        BeanDescription bdInteger = cache.getBeanDescription(Integer.class);

        assertNotSame("Different classes must not share the same BeanDescription", bdString, bdInteger);
    }

    /**
     * Passing {@code null} as the class argument should result in a
     * {@link NullPointerException} (the underlying factory will try to introspect it).
     */
    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrows() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        cache.getBeanDescription(null);
    }

    /**
     * Verify that the {@link BeanDescription} produced for {@link SampleBean}
     * contains the expected getter, setter and adder methods.
     */
    @Test
    public void testBeanDescriptionContentForSampleBean() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        BeanDescription bd = cache.getBeanDescription(SampleBean.class);

        assertEquals("BeanDescription should report the correct bean class",
                SampleBean.class, bd.getClazz());

        // Expected getters
        Method expectedGetName = SampleBean.class.getMethod("getName");
        Method expectedGetCount = SampleBean.class.getMethod("getCount");
        assertEquals("Getter map must contain 'name'", expectedGetName, bd.getGetter("name"));
        assertEquals("Getter map must contain 'count'", expectedGetCount, bd.getGetter("count"));

        // Expected setters
        Method expectedSetName = SampleBean.class.getMethod("setName", String.class);
        Method expectedSetCount = SampleBean.class.getMethod("setCount", int.class);
        assertEquals("Setter map must contain 'name'", expectedSetName, bd.getSetter("name"));
        assertEquals("Setter map must contain 'count'", expectedSetCount, bd.getSetter("count"));

        // Expected adder
        Method expectedAddItem = SampleBean.class.getMethod("addItem", String.class);
        assertEquals("Adder map must contain 'item'", expectedAddItem, bd.getAdder("item"));
    }

    /**
     * Edge case: a class without any bean‑style methods should still produce a
     * non‑null {@link BeanDescription} with empty accessor maps.
     */
    @Test
    public void testBeanDescriptionForClassWithoutProperties() {
        class EmptyBean { /* no methods */ }

        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        BeanDescription bd = cache.getBeanDescription(EmptyBean.class);

        assertNotNull("BeanDescription must not be null", bd);
        assertTrue("Getter map should be empty", bd.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map should be empty", bd.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map should be empty", bd.getPropertyNameToAdder().isEmpty());
    }
}
