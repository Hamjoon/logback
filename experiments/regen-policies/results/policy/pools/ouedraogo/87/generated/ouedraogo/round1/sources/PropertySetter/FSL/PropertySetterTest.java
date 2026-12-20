package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /** -----------------------------------------------------------------
     *  Helper classes used only for the tests
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required
     *  by the classes under test are implemented. */
    private static class StubContext implements Context {
        private final StatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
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

    /** Minimal {@link StatusManager} – stores messages in a list for later inspection. */
    private static class StubStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void add(Status status, int depth) { statusList.add(status); }
        @Override public void add(Status status, int depth, boolean addOrigin) { statusList.add(status); }
        @Override public void add(Status status, int depth, boolean addOrigin, boolean addException) { statusList.add(status); }
        @Override public void add(Status status, int depth, boolean addOrigin, boolean addException, boolean addCallerData) { statusList.add(status); }
        @Override public void add(Status status, int depth, boolean addOrigin, boolean addException, boolean addCallerData, boolean addThreadName) { statusList.add(status); }
        @Override public int getCount() { return statusList.size(); }
        @Override public List<Status> getCopyOfStatusList(int depth) { return new ArrayList<>(statusList); }
        @Override public List<Status> getCopyOfStatusList(int depth, boolean filter) { return new ArrayList<>(statusList); }
        @Override public void add(Status status, boolean addOrigin) {}
    }

    /** Simple bean used throughout the tests. */
    public static class SimpleBean {
        private String name;
        private int age;
        private boolean active;
        private final List<String> items = new ArrayList<>();
        private Child child;

        public void setName(String name) { this.name = name; }
        public String getName() { return name; }

        public void setAge(int age) { this.age = age; }
        public int getAge() { return age; }

        public void setActive(boolean active) { this.active = active; }
        public boolean isActive() { return active; }

        /** Adder for a collection – used by addBasicProperty. */
        public void addItem(String item) { this.items.add(item); }
        public List<String> getItems() { return items; }

        /** Setter for a complex property – used by setComplexProperty. */
        public void setChild(Child child) { this.child = child; }
        public Child getChild() { return child; }

        /** Adder for a complex property – used by addComplexProperty. */
        public void addChild(Child child) { this.child = child; }
    }

    /** Simple complex property class. */
    public static class Child {
        private final String value;
        public Child(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** Subclass of {@link PropertySetter} that records warnings and errors
     *  instead of sending them to the real {@link ContextAwareBase}. */
    private static class RecordingPropertySetter extends PropertySetter {
        private final List<String> warnings = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        public RecordingPropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " : " + ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        public List<String> getWarnings() { return warnings; }
        public List<String> getErrors()   { return errors; }
    }

    /** -----------------------------------------------------------------
     *  1. Basic property setting (String, int, boolean)
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetBasicProperties() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);

        setter.setProperty("name", "John");
        setter.setProperty("age", "42");
        setter.setProperty("active", "true");

        assertEquals("John", bean.getName());
        assertEquals(42, bean.getAge());
        assertTrue(bean.isActive());
    }

    /** -----------------------------------------------------------------
     *  2. Unknown property – a warning must be emitted.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetPropertyWithUnknownNameEmitsWarning() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        RecordingPropertySetter setter = new RecordingPropertySetter(cache, bean);
        setter.setProperty("nonExisting", "value");

        assertFalse(setter.getWarnings().isEmpty());
        assertTrue(setter.getWarnings().get(0).contains("No setter for property [nonExisting]"));
    }

    /** -----------------------------------------------------------------
     *  3. Adding a basic (String) property to a collection via an adder method.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddBasicPropertyAddsToCollection() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);

        // the PropertySetter expects the *capitalised* property name when searching
        // for the adder method (see addBasicProperty implementation)
        setter.addBasicProperty("item", "first");
        setter.addBasicProperty("item", "second");

        List<String> items = bean.getItems();
        assertEquals(2, items.size());
        assertEquals("first", items.get(0));
        assertEquals("second", items.get(1));
    }

    /** -----------------------------------------------------------------
     *  4. Setting a complex property (object) via a normal setter.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetComplexProperty() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);
        Child child = new Child("payload");

        setter.setComplexProperty("child", child);

        assertSame(child, bean.getChild());
    }

    /** -----------------------------------------------------------------
     *  5. Adding a complex property via an adder method.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddComplexProperty() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);
        Child child = new Child("adder");

        // The name that AggregationAssessor expects is the *capitalised* property name.
        setter.addComplexProperty("Child", child);

        assertSame(child, bean.getChild());
    }

    /** -----------------------------------------------------------------
     *  6. Sanity‑check failure – wrong type supplied to a complex setter.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetComplexPropertyWithWrongTypeLogsError() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        RecordingPropertySetter setter = new RecordingPropertySetter(cache, bean);

        // Trying to set a Child property with a plain String – should trigger the
        // assignability sanity check and log an error.
        setter.setComplexProperty("child", "I am not a Child instance");

        assertFalse(setter.getErrors().isEmpty());
        assertTrue(setter.getErrors().get(0).contains("is not assignable"));
    }

    /** -----------------------------------------------------------------
     *  7. computeAggregationType – basic vs. complex property detection.
     *  ----------------------------------------------------------------- */
    @Test
    public void testComputeAggregationType() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);

        // "name" is a simple (String) property
        AggregationType t1 = setter.computeAggregationType("name");
        assertNotNull(t1);
        // "child" is a complex object property
        AggregationType t2 = setter.computeAggregationType("child");
        assertNotNull(t2);
        // Both must be different enum constants (basic vs complex)
        assertNotEquals(t1, t2);
    }

    /** -----------------------------------------------------------------
     *  8. Simple getters – getObjClass, getObj.
     *  ----------------------------------------------------------------- */
    @Test
    public void testObjectAccessors() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);

        assertSame(SimpleBean.class, setter.getObjClass());
        assertSame(bean, setter.getObj());
    }

    /** -----------------------------------------------------------------
     *  9. getClassNameViaImplicitRules – exercised with a dummy registry.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetClassNameViaImplicitRules() {
        StubContext context = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        SimpleBean bean = new SimpleBean();

        PropertySetter setter = new PropertySetter(cache, bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register a mapping so that the implicit‑rule lookup can succeed.
        registry.add(SimpleBean.class, "child", Child.class);

        Class<?> result = setter.getClassNameViaImplicitRules(
                "child",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);

        // The method should resolve to the Child class we registered.
        assertEquals(Child.class, result);
    }
}
