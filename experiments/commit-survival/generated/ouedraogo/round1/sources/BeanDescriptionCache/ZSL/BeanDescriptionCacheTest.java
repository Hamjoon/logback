package ch.qos.logback.core.joran.util.beans;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class BeanDescriptionCacheTest {

    /** A very small stub implementation of {@link Context}.  
     *  Only the methods required by the production code are implemented;
     *  most of them return {@code null} or empty values because the
     *  {@link BeanDescriptionFactory} used by {@link BeanDescriptionCache}
     *  does not depend on any concrete behaviour of the context for the
     *  aspects we are testing. */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple POJO used to verify that a {@link BeanDescription}
     *  correctly discovers getters and setters. */
    public static class SampleBean {
        private String name;
        private int age;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        // No adder methods – the adder map should stay empty.
    }

    private Context dummyContext;
    private BeanDescriptionCache cache;

    @Before
    public void setUp() {
        dummyContext = new DummyContext();
        cache = new BeanDescriptionCache(dummyContext);
    }

    @Test
    public void constructorShouldStoreContext() {
        assertSame("Context passed to constructor must be returned by getContext()", dummyContext, cache.getContext());
    }

    @Test
    public void beanDescriptionFactoryIsLazilyInitialised() throws Exception {
        // Access the private field 'beanDescriptionFactory' via reflection.
        java.lang.reflect.Field factoryField = BeanDescriptionCache.class.getDeclaredField("beanDescriptionFactory");
        factoryField.setAccessible(true);

        // Initially it must be null.
        assertNull("Factory should be null before any getBeanDescription call", factoryField.get(cache));

        // Trigger creation.
        cache.getBeanDescription(SampleBean.class);

        // After the first call it must be non‑null and of the expected type.
        Object factoryInstance = factoryField.get(cache);
        assertNotNull("Factory must be instantiated after first getBeanDescription", factoryInstance);
        assertTrue("Factory must be an instance of BeanDescriptionFactory",
                factoryInstance instanceof BeanDescriptionFactory);
    }

    @Test
    public void repeatedCallsForSameClassReturnSameBeanDescriptionInstance() {
        BeanDescription first = cache.getBeanDescription(SampleBean.class);
        BeanDescription second = cache.getBeanDescription(SampleBean.class);
        assertSame("Cache must return the exact same BeanDescription instance for repeated calls", first, second);
    }

    @Test
    public void differentClassesYieldDifferentBeanDescriptionInstances() {
        BeanDescription beanDesc1 = cache.getBeanDescription(SampleBean.class);
        BeanDescription beanDesc2 = cache.getBeanDescription(String.class); // a completely unrelated class
        assertNotSame("Different classes must produce different BeanDescription instances", beanDesc1, beanDesc2);
    }

    @Test
    public void beanDescriptionContainsCorrectGetterAndSetterMappings() throws Exception {
        BeanDescription description = cache.getBeanDescription(SampleBean.class);

        // Basic class check
        assertEquals("BeanDescription should report the original class", SampleBean.class, description.getClazz());

        // Expected getter methods
        Method expectedGetName = SampleBean.class.getMethod("getName");
        Method expectedGetAge = SampleBean.class.getMethod("getAge");

        // Expected setter methods
        Method expectedSetName = SampleBean.class.getMethod("setName", String.class);
        Method expectedSetAge = SampleBean.class.getMethod("setAge", int.class);

        // Verify getter map
        Map<String, Method> getters = description.getPropertyNameToGetter();
        assertEquals("There should be exactly two getters", 2, getters.size());
        assertSame("Getter for 'name' must match the reflected method", expectedGetName, getters.get("name"));
        assertSame("Getter for 'age' must match the reflected method", expectedGetAge, getters.get("age"));

        // Verify setter map
        Map<String, Method> setters = description.getPropertyNameToSetter();
        assertEquals("There should be exactly two setters", 2, setters.size());
        assertSame("Setter for 'name' must match the reflected method", expectedSetName, setters.get("name"));
        assertSame("Setter for 'age' must match the reflected method", expectedSetAge, setters.get("age"));

        // Verify adder map is empty (SampleBean has no adder methods)
        assertTrue("Adder map should be empty for SampleBean", description.getPropertyNameToAdder().isEmpty());

        // Direct accessor methods should also work
        assertSame("getGetter('name') should return the same method as map entry", expectedGetName,
                description.getGetter("name"));
        assertSame("getSetter('age') should return the same method as map entry", expectedSetAge,
                description.getSetter("age"));
        assertNull("getAdder('anything') should be null when no adder exists", description.getAdder("name"));
    }

    @Test(expected = NullPointerException.class)
    public void getBeanDescriptionShouldThrowNPEWhenClassIsNull() {
        cache.getBeanDescription(null);
    }
}
