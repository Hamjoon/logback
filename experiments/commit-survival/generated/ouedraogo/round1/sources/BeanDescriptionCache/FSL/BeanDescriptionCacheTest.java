package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return harmless defaults – the cache does not depend on any
     * context behaviour.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * A {@link BeanDescriptionFactory} that counts how many times {@code create}
     * is invoked and returns a trivial {@link BeanDescription} instance.
     */
    private static class CountingBeanDescriptionFactory extends BeanDescriptionFactory {
        private int createCallCount = 0;

        public CountingBeanDescriptionFactory(Context context) {
            super();
            setContext(context);
        }

        public int getCreateCallCount() {
            return createCallCount;
        }

        @Override
        public BeanDescription create(Class<?> clazz) {
            createCallCount++;
            // All maps are empty – the cache tests do not need real property data.
            Map<String, Method> empty = Collections.emptyMap();
            return new BeanDescription(clazz, empty, empty, empty);
        }
    }

    /**
     * Verify that the cache returns the same {@link BeanDescription} instance
     * for repeated requests of the same class.
     */
    @Test
    public void testCacheReturnsSameInstanceForSameClass() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription first = cache.getBeanDescription(String.class);
        BeanDescription second = cache.getBeanDescription(String.class);

        assertNotNull(first);
        assertSame("Repeated call for the same class should return the cached instance",
                first, second);
    }

    /**
     * Verify that different classes receive different {@link BeanDescription}
     * objects.
     */
    @Test
    public void testCacheSeparatesDifferentClasses() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription forString = cache.getBeanDescription(String.class);
        BeanDescription forInteger = cache.getBeanDescription(Integer.class);

        assertNotNull(forString);
        assertNotNull(forInteger);
        assertNotSame("Different classes must not share the same BeanDescription",
                forString, forInteger);
    }

    /**
     * Ensure that the internal {@link BeanDescriptionFactory} is only invoked
     * once per distinct class.
     */
    @Test
    public void testFactoryCreateCalledOnlyOncePerClass() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        // Replace the lazy‑initialised factory with our counting version via reflection.
        CountingBeanDescriptionFactory countingFactory =
                new CountingBeanDescriptionFactory(new SimpleContext());

        java.lang.reflect.Field factoryField = BeanDescriptionCache.class
                .getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        factoryField.set(cache, countingFactory);

        // First request for String.class – factory should be called.
        cache.getBeanDescription(String.class);
        assertEquals("Factory should have been called once after first request",
                1, countingFactory.getCreateCallCount());

        // Second request for the same class – no additional call.
        cache.getBeanDescription(String.class);
        assertEquals("Factory must not be called again for the same class",
                1, countingFactory.getCreateCallCount());

        // Request for a different class – factory called again.
        cache.getBeanDescription(Integer.class);
        assertEquals("Factory should be called a second time for a new class",
                2, countingFactory.getCreateCallCount());
    }

    /**
     * The cache does not guard against a {@code null} argument – the expected
     * behaviour is a {@link NullPointerException} from the underlying map.
     */
    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrowsException() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        cache.getBeanDescription(null);
    }
}
