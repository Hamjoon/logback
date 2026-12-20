package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link BeanDescriptionCache}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API verification (constructor and {@code getBeanDescription}).</li>
 *   <li>Correct lazy initialisation of {@link BeanDescriptionFactory}.</li>
 *   <li>Cache behaviour – the same {@link BeanDescription} instance is returned for
 *       repeated requests for the same class.</li>
 *   <li>Handling of distinct classes.</li>
 *   <li>Edge cases such as {@code null} argument and classes without Java‑Bean
 *       properties.</li>
 * </ul>
 *
 * A minimal {@link Context} implementation is provided as an inner class because
 * the library does not expose a concrete implementation.  The implementation
 * only satisfies the methods required by the cache and the factory; all other
 * methods throw {@link UnsupportedOperationException}.
 */
public class BeanDescriptionCacheTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used in the tests
     *  -----------------------------------------------------------------------
     */

    /** Simple {@link Context} stub – only the methods required by the cache are
     *  implemented.  Everything else throws {@code UnsupportedOperationException}
     *  to keep the stub minimal.
     */
    private static class SimpleContext implements Context {

        private final ContextAwareBase base = new ContextAwareBase();

        @Override public void setContext(Context context) { base.setContext(context); }
        @Override public Context getContext() { return base.getContext(); }
        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** A bean with one readable/writable property – used to verify that the
     *  {@link BeanDescription} contains the expected getter and setter.
     */
    public static class ExampleBean {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /** A bean without any Java‑Bean style accessor methods – used to test that
     *  the description maps are empty.
     */
    public static class NoPropsBean {
        private int value;
        // No getter / setter following the Java‑Bean naming convention
    }

    /** -----------------------------------------------------------------------
     *  Tests
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        assertSame("Context supplied to the constructor must be stored", ctx, cache.getContext());
    }

    @Test
    public void testGetBeanDescriptionCreatesAndCaches() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // first call – description must be created
        BeanDescription desc1 = cache.getBeanDescription(ExampleBean.class);
        assertNotNull("BeanDescription must not be null for a valid class", desc1);
        assertEquals("Description must refer to the correct class",
                ExampleBean.class, desc1.getClazz());

        // verify that getter and setter are correctly discovered
        Method getter = desc1.getGetter("name");
        assertNotNull("Getter for property 'name' should be present", getter);
        assertEquals("Getter method name mismatch", "getName", getter.getName());

        Method setter = desc1.getSetter("name");
        assertNotNull("Setter for property 'name' should be present", setter);
        assertEquals("Setter method name mismatch", "setName", setter.getName());

        // second call – should return the same instance (cached)
        BeanDescription desc2 = cache.getBeanDescription(ExampleBean.class);
        assertSame("Subsequent calls must return the cached instance", desc1, desc2);
    }

    @Test
    public void testGetBeanDescriptionDifferentClassesReturnDifferentInstances() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        BeanDescription descExample = cache.getBeanDescription(ExampleBean.class);
        BeanDescription descNoProps = cache.getBeanDescription(NoPropsBean.class);

        assertNotSame("Descriptions for different classes must be distinct", descExample, descNoProps);
        assertEquals("Class stored in description must match request",
                NoPropsBean.class, descNoProps.getClazz());

        // NoPropsBean has no bean properties – the maps should be empty
        assertTrue("Getter map must be empty for a class without properties",
                descNoProps.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map must be empty for a class without properties",
                descNoProps.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map must be empty for a class without properties",
                descNoProps.getPropertyNameToAdder().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrows() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        cache.getBeanDescription(null);
    }

    @Test
    public void testBeanDescriptionFactoryIsLazilyInitialised() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        // Access the private field before any call – it must be null
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        Object before = factoryField.get(cache);
        assertNull("Factory should be null before first use", before);

        // Trigger creation
        cache.getBeanDescription(ExampleBean.class);

        // After first use the field must contain a non‑null instance
        Object after = factoryField.get(cache);
        assertNotNull("Factory must be initialised after first use", after);
        assertTrue("Factory must be an instance of BeanDescriptionFactory",
                after instanceof BeanDescriptionFactory);
    }

    @Test
    public void testCacheHandlesMultipleCallsConcurrentlyInSameThread() {
        // Although the cache is documented as non‑thread‑safe, we verify that
        // repeated sequential calls do not corrupt the cache.
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);

        for (int i = 0; i < 10; i++) {
            BeanDescription desc = cache.getBeanDescription(ExampleBean.class);
            assertNotNull(desc);
            assertEquals(ExampleBean.class, desc.getClazz());
        }

        // The internal map should contain exactly one entry
        try {
            Field mapField = BeanDescriptionCache.class.getDeclaredField("classToBeanDescription");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, BeanDescription> internalMap = (Map<Class<?>, BeanDescription>) mapField.get(cache);
            assertEquals("Cache should contain a single entry after repeated calls", 1, internalMap.size());
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking internal map: " + e);
        }
    }
}
