package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /** -----------------------------------------------------------------------
     *  Minimal {@link Context} implementation required for the tests.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** -----------------------------------------------------------------------
     *  Simple bean used to verify that {@link BeanDescriptionFactory} correctly
     *  discovers getters and setters.
     *  -------------------------------------------------------------------- */
    public static class SampleBean {
        private String name;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /** -----------------------------------------------------------------------
     *  Bean without any Java‑Bean properties – used for an edge‑case test.
     *  -------------------------------------------------------------------- */
    public static class EmptyBean { }

    /** -----------------------------------------------------------------------
     *  Test the public constructor – it should simply store the supplied
     *  {@link Context}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testConstructorStoresContext() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        assertSame("Context set via constructor must be retrievable", ctx, cache.getContext());
    }

    /** -----------------------------------------------------------------------
     *  Basic functionality: first call creates a BeanDescription, second call
     *  returns the cached instance.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetBeanDescriptionCreatesAndCaches() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());

        BeanDescription first = cache.getBeanDescription(SampleBean.class);
        assertNotNull("BeanDescription must not be null on first request", first);
        assertEquals("Returned BeanDescription must refer to the correct class",
                     SampleBean.class, first.getClazz());

        BeanDescription second = cache.getBeanDescription(SampleBean.class);
        assertSame("Subsequent calls must return the same cached instance", first, second);
    }

    /** -----------------------------------------------------------------------
     *  Verify that the BeanDescription contains the expected getter and setter
     *  for a known property.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBeanDescriptionContainsGetterAndSetter() throws NoSuchMethodException {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        BeanDescription bd = cache.getBeanDescription(SampleBean.class);

        // Expected methods obtained via reflection
        java.lang.reflect.Method expectedGetter = SampleBean.class.getMethod("getName");
        java.lang.reflect.Method expectedSetter = SampleBean.class.getMethod("setName", String.class);

        assertEquals("Getter map must contain property 'name'",
                     expectedGetter, bd.getGetter("name"));
        assertEquals("Setter map must contain property 'name'",
                     expectedSetter, bd.getSetter("name"));
    }

    /** -----------------------------------------------------------------------
     *  Edge case – request a description for a class without bean properties.
     *  The factory should still return a non‑null BeanDescription with empty maps.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetBeanDescriptionForClassWithoutProperties() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        BeanDescription bd = cache.getBeanDescription(EmptyBean.class);
        assertNotNull("BeanDescription must be created even for classes without properties", bd);
        assertTrue("Getter map should be empty for EmptyBean",
                   bd.getPropertyNameToGetter().isEmpty());
        assertTrue("Setter map should be empty for EmptyBean",
                   bd.getPropertyNameToSetter().isEmpty());
        assertTrue("Adder map should be empty for EmptyBean",
                   bd.getPropertyNameToAdder().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  Edge case – passing {@code null} as the class argument.
     *  The underlying factory will attempt to introspect a null class and is
     *  expected to throw a {@link NullPointerException}.
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetBeanDescriptionWithNullClassThrowsException() {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        cache.getBeanDescription(null);
    }

    /** -----------------------------------------------------------------------
     *  Verify that the internal cache map actually stores the description.
     *  Accessed via reflection because the field is private.
     *  -------------------------------------------------------------------- */
    @Test
    public void testInternalCachePopulation() throws Exception {
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        cache.getBeanDescription(SampleBean.class);

        java.lang.reflect.Field mapField = BeanDescriptionCache.class
                .getDeclaredField("classToBeanDescription");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, BeanDescription> internalMap =
                (Map<Class<?>, BeanDescription>) mapField.get(cache);

        assertTrue("Internal cache must contain the SampleBean key after lookup",
                   internalMap.containsKey(SampleBean.class));
        assertSame("The cached value must be the same instance returned by getBeanDescription",
                   internalMap.get(SampleBean.class), cache.getBeanDescription(SampleBean.class));
    }
}
