package ch.qos.logback.core.joran.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /** Simple POJO used as the target of PropertySetter */
    public static class TestObj {
        private String name;
        private int age;
        private boolean male;
        private final List<String> tags = new ArrayList<>();
        private final List<Child> children = new ArrayList<>();
        private Child child;   // single complex property

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public void setMale(boolean male) {
            this.male = male;
        }

        public void addTag(String tag) {
            this.tags.add(tag);
        }

        public void addChild(Child child) {
            this.children.add(child);
        }

        public void setChild(Child child) {
            this.child = child;
        }

        // getters for verification
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isMale() { return male; }
        public List<String> getTags() { return tags; }
        public List<Child> getChildren() { return children; }
        public Child getChild() { return child; }
    }

    /** Simple complex property used by TestObj */
    public static class Child {
        private final String id;
        public Child(String id) { this.id = id; }
        public String getId() { return id; }
    }

    /** Minimal Context implementation – only the methods used by the classes under test are required */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private PropertySetter propertySetter;
    private TestObj testObj;

    @Before
    public void setUp() {
        // BeanDescriptionCache needs a Context; SimpleContext is sufficient for the tests
        BeanDescriptionCache cache = new BeanDescriptionCache(new SimpleContext());
        testObj = new TestObj();
        propertySetter = new PropertySetter(cache, testObj);
    }

    @Test
    public void testSetPropertyString() {
        propertySetter.setProperty("name", "John Doe");
        assertEquals("John Doe", testObj.getName());
    }

    @Test
    public void testSetPropertyInt() {
        propertySetter.setProperty("age", "42");
        assertEquals(42, testObj.getAge());
    }

    @Test
    public void testSetPropertyBoolean() {
        propertySetter.setProperty("male", "true");
        assertTrue(testObj.isMale());
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        testObj.setName("initial");
        propertySetter.setProperty("name", null);
        assertEquals("initial", testObj.getName());
    }

    @Test
    public void testSetPropertyUnknownPropertyIsIgnored() {
        // No exception should be thrown even though no setter exists
        propertySetter.setProperty("nonExisting", "value");
        // Verify that existing fields are untouched
        assertNull(testObj.getName());
        assertEquals(0, testObj.getAge());
    }

    @Test
    public void testAddComplexProperty() {
        Child child = new Child("c1");
        propertySetter.addComplexProperty("Child", child);
        assertEquals(1, testObj.getChildren().size());
        assertSame(child, testObj.getChildren().get(0));
    }

    @Test
    public void testAddBasicProperty() {
        propertySetter.addBasicProperty("tag", "alpha");
        assertEquals(1, testObj.getTags().size());
        assertEquals("alpha", testObj.getTags().get(0));
    }

    @Test
    public void testSetComplexProperty() {
        Child child = new Child("single");
        propertySetter.setComplexProperty("child", child);
        assertSame(child, testObj.getChild());
    }

    @Test
    public void testComputeAggregationTypeReturnsNonNull() {
        AggregationType type = propertySetter.computeAggregationType("name");
        assertNotNull(type);
    }

    @Test
    public void testGetObjClass() {
        assertSame(TestObj.class, propertySetter.getObjClass());
    }

    @Test
    public void testGetObj() {
        assertSame(testObj, propertySetter.getObj());
    }

    @Test
    public void testGetClassNameViaImplicitRulesReturnsNullWhenNoMapping() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> result = propertySetter.getClassNameViaImplicitRules(
                "unknown", AggregationType.NOT_FOUND, registry);
        assertNull(result);
    }
}
