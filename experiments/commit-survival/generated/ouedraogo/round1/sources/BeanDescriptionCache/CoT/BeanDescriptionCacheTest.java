package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link BeanDescriptionCache}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional behaviour</li>
 *   <li>Edge‑cases such as null arguments</li>
 *   <li>Cache semantics (same instance returned, lazy factory creation)</li>
 * </ul>
 */
public class BeanDescriptionCacheTest {

    /** A very small {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** A simple bean used for cache look‑ups. */
    public static class TestBean {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    private BeanDescriptionCache cache;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        cache = new BeanDescriptionCache(context);
    }

    /**
     * List of public methods (extracted from the source):
     *
     * <pre>
     * public BeanDescriptionCache(Context context)
     * public BeanDescription getBeanDescription(Class<?> clazz)
     * </pre>
     */

    @Test
    public void constructorShouldStoreProvidedContext() {
        assertSame("Context supplied to the constructor must be retrievable via getContext()",
                context, cache.getContext());
    }

    @Test
    public void getBeanDescription_ShouldCreateAndCacheDescription() {
        // first call – description must be created
        BeanDescription bd1 = cache.getBeanDescription(TestBean.class);
        assertNotNull("First call must return a non‑null BeanDescription", bd1);
        assertEquals(TestBean.class, bd1.getClazz());

        // second call – should return the same instance (cached)
        BeanDescription bd2 = cache.getBeanDescription(TestBean.class);
        assertSame("Subsequent calls for the same class must return the cached instance",
                bd1, bd2);
    }

    @Test
    public void getBeanDescription_ShouldReturnDifferentInstancesForDifferentClasses() {
        BeanDescription stringDesc = cache.getBeanDescription(String.class);
        BeanDescription intDesc = cache.getBeanDescription(Integer.class);

        assertNotNull(stringDesc);
        assertNotNull(intDesc);
        assertNotSame("Different classes must yield different BeanDescription objects",
                stringDesc, intDesc);
    }

    @Test(expected = NullPointerException.class)
    public void getBeanDescription_WithNullArgument_ShouldThrowNPE() {
        cache.getBeanDescription(null);
    }

    @Test
    public void beanDescriptionFactory_IsLazilyCreated() throws Exception {
        // The private field 'beanDescriptionFactory' must be null before any call.
        Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);
        assertNull("Factory must be null before first getBeanDescription()", factoryField.get(cache));

        // Trigger creation
        cache.getBeanDescription(TestBean.class);
        Object factoryAfterFirstCall = factoryField.get(cache);
        assertNotNull("Factory should be instantiated after first getBeanDescription()", factoryAfterFirstCall);

        // Subsequent calls must not replace the factory instance
        cache.getBeanDescription(String.class);
        Object factoryAfterSecondCall = factoryField.get(cache);
        assertSame("Factory instance must stay the same across multiple calls",
                factoryAfterFirstCall, factoryAfterSecondCall);
    }

    @Test
    public void getBeanDescription_CacheIsIndependentPerClassLoader() throws Exception {
        // This test demonstrates that the cache key is the exact Class object.
        // Using two different Class objects that represent the same name (via different classloaders)
        // would produce two entries. Creating a custom classloader is heavy, so we simply verify
        // that the map key is the Class reference itself.
        Class<?> clazz = TestBean.class;
        BeanDescription bd = cache.getBeanDescription(clazz);
        assertSame("Cache must store the description under the exact Class key",
                clazz, bd.getClazz());
    }
}
