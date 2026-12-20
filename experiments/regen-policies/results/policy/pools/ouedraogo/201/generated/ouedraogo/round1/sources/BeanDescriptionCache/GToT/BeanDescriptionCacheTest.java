package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanDescriptionCache}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Extraction of public API (constructor and {@code getBeanDescription}).</li>
 *   <li>Basic functionality – creation and caching of {@link BeanDescription} objects.</li>
 *   <li>Edge‑case handling – {@code null} arguments, multiple distinct classes.</li>
 *   <li>Internal lazy‑initialisation of {@link BeanDescriptionFactory} (via reflection).</li>
 * </ul>
 *
 * <p>All tests use only the classes and methods that appear in the supplied source
 * code or in the listed public APIs.  No mocking frameworks are employed – a
 * lightweight {@link SimpleContext} implementation is provided for the required
 * {@link Context} contract.
 */
public class BeanDescriptionCacheTest {

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     */
    private static class SimpleContext extends ContextAwareBase implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "testContext";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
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
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op for test purposes
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op for test purposes
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test purposes
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test purposes
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for test purposes
        }

        // The default methods from the interface are sufficient for the remaining contract.
    }

    /**
     * A simple JavaBean used to verify that {@link BeanDescription} is created
     * correctly and cached.
     */
    public static class SimpleBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        // an adder style method (not used directly but present for completeness)
        public void addValue(String extra) {
            this.value = (this.value == null ? "" : this.value) + extra;
        }
    }

    /**
     * Verify that the public constructor stores the supplied {@link Context}
     * and that the cache works for a normal bean class.
     */
    @Test
    public void testGetBeanDescriptionCreatesAndCaches() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // First call – description should be created
        BeanDescription bd1 = cache.getBeanDescription(SimpleBean.class);
        assertNotNull("BeanDescription should not be null on first request", bd1);
        assertEquals("Returned BeanDescription must refer to SimpleBean class",
                SimpleBean.class, bd1.getClazz());

        // Second call – should return the *same* cached instance
        BeanDescription bd2 = cache.getBeanDescription(SimpleBean.class);
        assertSame("Subsequent calls must return the cached BeanDescription instance", bd1, bd2);
    }

    /**
     * Ensure that different classes receive distinct {@link BeanDescription}
     * instances.
     */
    @Test
    public void testCacheSeparatesDifferentClasses() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        BeanDescription bdString = cache.getBeanDescription(String.class);
        BeanDescription bdInteger = cache.getBeanDescription(Integer.class);

        assertNotNull(bdString);
        assertNotNull(bdInteger);
        assertNotSame("Different classes must not share the same BeanDescription",
                bdString, bdInteger);
        assertEquals(String.class, bdString.getClazz());
        assertEquals(Integer.class, bdInteger.getClazz());
    }

    /**
     * Passing {@code null} as the class argument should result in a
     * {@link NullPointerException}.  The implementation eventually delegates to
     * {@link BeanDescriptionFactory#create(Class)} which is expected to reject a
     * null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrowsNPE() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        cache.getBeanDescription(null);
    }

    /**
     * Verify lazy initialisation of the internal {@link BeanDescriptionFactory}.
     * The factory should be created only after the first successful call to
     * {@code getBeanDescription}.
     */
    @Test
    public void testBeanDescriptionFactoryIsLazilyInitialised() throws Exception {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Access the private field via reflection before any call – should be null
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        assertNull("Factory must be null before first use", factoryField.get(cache));

        // Trigger creation
        cache.getBeanDescription(SimpleBean.class);

        // After the call the factory should have been instantiated
        Object factoryInstance = factoryField.get(cache);
        assertNotNull("Factory must be instantiated after first getBeanDescription call", factoryInstance);
        assertTrue("Factory instance must be of type BeanDescriptionFactory",
                factoryInstance instanceof BeanDescriptionFactory);
    }
}
