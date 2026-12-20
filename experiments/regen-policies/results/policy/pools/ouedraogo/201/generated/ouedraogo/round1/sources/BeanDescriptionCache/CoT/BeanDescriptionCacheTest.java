package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link BeanDescriptionCache}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional behaviour (creation and caching)</li>
 *   <li>Edge cases such as {@code null} arguments</li>
 *   <li>Lazy initialisation of the internal {@link BeanDescriptionFactory}</li>
 * </ul>
 */
public class BeanDescriptionCacheTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the test suite
     * ----------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required by the
     *  classes under test are given concrete (but trivial) behaviour. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return null; }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}

        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}

        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple Java bean used for introspection by {@link BeanDescriptionFactory}. */
    public static class SampleBean {
        private String value;

        public String getValue() { return value; }

        public void setValue(String value) { this.value = value; }
    }

    /** Another bean to ensure the cache distinguishes different classes. */
    public static class AnotherBean {
        private int number;

        public int getNumber() { return number; }

        public void setNumber(int number) { this.number = number; }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including inherited ones) of BeanDescriptionCache
     * ----------------------------------------------------------------------- */
    // Constructor
    //   public BeanDescriptionCache(Context context)
    // Public method defined in this class
    //   public BeanDescription getBeanDescription(Class<?> clazz)

    // Inherited public methods (from ContextAwareBase) are also available, e.g.
    //   public void setContext(Context context)
    //   public Context getContext()
    //   public void addInfo(String msg) … etc.
    // The tests below focus on the two methods that belong to BeanDescriptionCache.

    /** -----------------------------------------------------------------------
     *  2. Basic functional test cases
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        assertSame("Context should be stored correctly", ctx, cache.getContext());
    }

    @Test
    public void testGetBeanDescriptionCreatesAndCachesInstance() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // First request – should create a new BeanDescription
        BeanDescription bd1 = cache.getBeanDescription(SampleBean.class);
        assertNotNull("BeanDescription must not be null on first request", bd1);
        assertEquals("BeanDescription should refer to the correct class",
                SampleBean.class, bd1.getClazz());

        // Second request for the same class – must return the cached instance
        BeanDescription bd2 = cache.getBeanDescription(SampleBean.class);
        assertSame("Subsequent calls must return the cached BeanDescription", bd1, bd2);

        // Request for a different class – must produce a distinct BeanDescription
        BeanDescription bdOther = cache.getBeanDescription(AnotherBean.class);
        assertNotNull("BeanDescription for another class must not be null", bdOther);
        assertNotSame("BeanDescriptions for different classes must be distinct", bd1, bdOther);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrowsException() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // The factory will receive a null argument and is expected to NPE.
        cache.getBeanDescription(null);
    }

    @Test
    public void testLazyInitialisationOfBeanDescriptionFactory() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Use reflection to inspect the private field 'beanDescriptionFactory'
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        Object factoryBefore = factoryField.get(cache);
        assertNull("Factory should be null before first use", factoryBefore);

        // Trigger creation
        cache.getBeanDescription(SampleBean.class);

        Object factoryAfter = factoryField.get(cache);
        assertNotNull("Factory must be instantiated lazily on first use", factoryAfter);
        assertTrue("Factory should be an instance of BeanDescriptionFactory",
                factoryAfter instanceof BeanDescriptionFactory);
    }

    @Test
    public void testCacheMapIsPopulatedAfterFirstLookup() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Access the private map field
        Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);
        assertTrue("Cache map should be empty initially", internalMap.isEmpty());

        // Perform a lookup
        cache.getBeanDescription(SampleBean.class);

        assertEquals("Cache map should contain exactly one entry after lookup",
                1, internalMap.size());
        assertTrue("Cache map must contain the SampleBean key",
                internalMap.containsKey(SampleBean.class));
    }
}
