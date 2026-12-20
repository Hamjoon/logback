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
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link BeanDescriptionCache}.
 *
 * <p>The tests verify:</p>
 * <ul>
 *   <li>Lazy creation of {@link BeanDescriptionFactory}.</li>
 *   <li>Caching behaviour – the same {@link BeanDescription} instance is returned for repeated calls with the same class.</li>
 *   <li>Distinct {@link BeanDescription} instances for different classes.</li>
 *   <li>That the created {@link BeanDescription} correctly reflects the bean's public getter/setter methods.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used; a minimal {@link Context}
 * implementation is provided because {@link BeanDescriptionFactory}
 * requires a real {@code Context} instance.</p>
 */
public class BeanDescriptionCacheTest {

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean with a getter and setter – used to verify the description content. */
    public static class SampleBean {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /** Another bean with only a getter – ensures distinct descriptions are cached separately. */
    public static class AnotherBean {
        private int value;

        public int getValue() { return value; }
    }

    /** Helper to read the private {@code beanDescriptionFactory} field via reflection. */
    private BeanDescriptionFactory getFactoryViaReflection(BeanDescriptionCache cache) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        f.setAccessible(true);
        return (BeanDescriptionFactory) f.get(cache);
    }

    /** Helper to read the private {@code classToBeanDescription} map via reflection. */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, BeanDescription> getCacheMapViaReflection(BeanDescriptionCache cache) throws Exception {
        Field f = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        f.setAccessible(true);
        return (Map<Class<?>, BeanDescription>) f.get(cache);
    }

    @Test
    public void testLazyFactoryInitialization() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        // Before any call, the factory should be null.
        assertNull("Factory must be null before first use", getFactoryViaReflection(cache));

        // Trigger creation.
        BeanDescription desc = cache.getBeanDescription(SampleBean.class);
        assertNotNull("Factory should be instantiated after first getBeanDescription", getFactoryViaReflection(cache));
        assertNotNull("Returned BeanDescription must not be null", desc);
    }

    @Test
    public void testCachingSameInstance() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription first = cache.getBeanDescription(SampleBean.class);
        BeanDescription second = cache.getBeanDescription(SampleBean.class);

        assertSame("Repeated calls with the same class must return the same BeanDescription instance",
                first, second);

        // Verify that the internal map contains exactly one entry for SampleBean.
        Map<Class<?>, BeanDescription> internalMap = getCacheMapViaReflection(cache);
        assertEquals("Cache map should contain a single entry for SampleBean", 1, internalMap.size());
        assertTrue("Cache map must contain SampleBean as key", internalMap.containsKey(SampleBean.class));
    }

    @Test
    public void testDifferentClassesYieldDifferentDescriptions() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription desc1 = cache.getBeanDescription(SampleBean.class);
        BeanDescription desc2 = cache.getBeanDescription(AnotherBean.class);

        assertNotSame("Different classes must yield different BeanDescription instances", desc1, desc2);

        Map<Class<?>, BeanDescription> internalMap = getCacheMapViaReflection(cache);
        assertEquals("Cache should now contain two entries", 2, internalMap.size());
        assertTrue(internalMap.containsKey(SampleBean.class));
        assertTrue(internalMap.containsKey(AnotherBean.class));
    }

    @Test
    public void testBeanDescriptionReflectsBeanStructure() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription description = cache.getBeanDescription(SampleBean.class);
        assertEquals("BeanDescription#getClazz must return the original class", SampleBean.class,
                description.getClazz());

        // Verify getter map contains "name" and points to the correct Method.
        Method expectedGetter = SampleBean.class.getMethod("getName");
        Method actualGetter = description.getGetter("name");
        assertNotNull("Getter for property 'name' must be present", actualGetter);
        assertEquals("Getter method must match the real method", expectedGetter, actualGetter);

        // Verify setter map contains "name" and points to the correct Method.
        Method expectedSetter = SampleBean.class.getMethod("setName", String.class);
        Method actualSetter = description.getSetter("name");
        assertNotNull("Setter for property 'name' must be present", actualSetter);
        assertEquals("Setter method must match the real method", expectedSetter, actualSetter);

        // No adder expected for this bean.
        assertTrue("Adder map should be empty for SampleBean", description.getPropertyNameToAdder().isEmpty());
    }

    @Test
    public void testBeanDescriptionForBeanWithoutSetter() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription description = cache.getBeanDescription(AnotherBean.class);
        assertEquals(AnotherBean.class, description.getClazz());

        // Should have a getter for 'value'.
        Method getter = description.getGetter("value");
        assertNotNull("Getter for property 'value' must be present", getter);
        assertEquals(AnotherBean.class.getMethod("getValue"), getter);

        // No setter for 'value'.
        assertNull("Setter for property 'value' should be null when not present", description.getSetter("value"));
    }
}
