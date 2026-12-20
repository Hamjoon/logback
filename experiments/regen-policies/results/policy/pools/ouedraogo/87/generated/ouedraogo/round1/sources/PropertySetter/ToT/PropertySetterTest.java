package ch.qos.logback.core.joran.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertySetter}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic property setting (String, int, boolean)</li>
 *   <li>null handling for {@code setProperty}</li>
 *   <li>behaviour when a setter is missing</li>
 *   <li>addition of basic (String) collection items via {@code addBasicProperty}</li>
 *   <li>addition of complex collection items via {@code addComplexProperty}</li>
 *   <li>setting of complex (non‑collection) properties via {@code setComplexProperty}</li>
 *   <li>aggregation type computation</li>
 *   <li>implicit class name resolution</li>
 * </ul>
 *
 * All auxiliary classes (a simple {@link Context} implementation,
 * a {@link StatusManager} implementation and bean classes used in the tests)
 * are defined inside this file to avoid any external mocking.
 */
public class PropertySetterTest {

    /* -------------------------------------------------------------
     *  Minimal infrastructure needed for the library classes
     * ------------------------------------------------------------- */

    /** Simple {@link Status} implementation that just stores the message. */
    private static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }
        @Override public String getOrigin() { return null; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0L; }
        @Override public Throwable getThrowable() { return null; }
    }

    /** Very small {@link StatusManager} that records the statuses that were added. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public void addInfo(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addError(String msg) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { statuses.add(new SimpleStatus(msg)); }
        @Override public void addStatus(Status status) { statuses.add(status); }
        @Override public void clear() { statuses.clear(); }
    }

    /** Minimal {@link Context} implementation – only the methods required by the tests are functional. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /* -------------------------------------------------------------
     *  Bean classes used in the tests
     * ------------------------------------------------------------- */

    /** Simple child bean – used as a complex property. */
    public static class Child {
        private String value;
        public Child() {}
        public Child(String v) { this.value = v; }
        public String getValue() { return value; }
        public void setValue(String v) { this.value = v; }
    }

    /** Main bean that the {@link PropertySetter} will manipulate. */
    public static class TestBean {
        private String name;
        private int age;
        private boolean male;
        private final List<String> items = new ArrayList<>();
        private final List<Child> children = new ArrayList<>();
        private Child singleChild;

        // ----- simple setters -------------------------------------------------
        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setMale(boolean male) { this.male = male; }

        // ----- collection adder ------------------------------------------------
        public void addItem(String item) { this.items.add(item); }
        public void addChild(Child child) { this.children.add(child); }

        // ----- complex setter -------------------------------------------------
        public void setChild(Child child) { this.singleChild = child; }

        // ----- getters used by assertions ------------------------------------
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isMale() { return male; }
        public List<String> getItems() { return items; }
        public List<Child> getChildren() { return children; }
        public Child getSingleChild() { return singleChild; }
    }

    /* -------------------------------------------------------------
     *  Test fixtures
     * ------------------------------------------------------------- */

    private SimpleContext context;
    private BeanDescriptionCache cache;
    private PropertySetter setter;
    private TestBean bean;

    @Before
    public void setUp() {
        context = new SimpleContext();
        cache = new BeanDescriptionCache(context);
        bean = new TestBean();
        setter = new PropertySetter(cache, bean);
        // make sure the PropertySetter inherits the same context (required for the
        // internal AggregationAssessor to work correctly)
        setter.setContext(context);
    }

    /* -------------------------------------------------------------
     *  1. setProperty – basic types and edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testSetPropertyString() {
        setter.setProperty("name", "Alice");
        assertEquals("Alice", bean.getName());
    }

    @Test
    public void testSetPropertyInt() {
        setter.setProperty("age", "30");
        assertEquals(30, bean.getAge());
    }

    @Test
    public void testSetPropertyBoolean() {
        setter.setProperty("male", "true");
        assertTrue(bean.isMale());
    }

    @Test
    public void testSetPropertyWithNullValueIsIgnored() {
        // the bean starts with default values (null / 0 / false)
        setter.setProperty("name", null);
        setter.setProperty("age", null);
        setter.setProperty("male", null);
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
        assertFalse(bean.isMale());
    }

    @Test
    public void testSetPropertyWhenSetterDoesNotExistEmitsWarning() {
        // No setter named setUnknown(...) exists – we only verify that no exception is thrown.
        setter.setProperty("unknownProperty", "someValue");
        // The bean must stay unchanged.
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
        assertFalse(bean.isMale());
        // The warning is recorded in the context's StatusManager.
        boolean warningFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("No setter for property [unknownProperty]"));
        assertTrue("Expected a warning about missing setter", warningFound);
    }

    /* -------------------------------------------------------------
     *  2. addBasicProperty – adding to a collection via an adder method
     * ------------------------------------------------------------- */

    @Test
    public void testAddBasicPropertyAddsStringToCollection() {
        setter.addBasicProperty("item", "first");
        setter.addBasicProperty("item", "second");
        assertEquals(2, bean.getItems().size());
        assertTrue(bean.getItems().contains("first"));
        assertTrue(bean.getItems().contains("second"));
    }

    @Test
    public void testAddBasicPropertyWithNullStringIsIgnored() {
        setter.addBasicProperty("item", null);
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicPropertyWhenAdderIsMissingEmitsError() {
        // "nonExisting" does not have an adder method.
        setter.addBasicProperty("nonExisting", "value");
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("No adder for property [NonExisting]"));
        assertTrue("Expected an error about missing adder", errorFound);
        assertTrue(bean.getItems().isEmpty());
    }

    /* -------------------------------------------------------------
     *  3. addComplexProperty – adding a complex object to a collection
     * ------------------------------------------------------------- */

    @Test
    public void testAddComplexPropertyAddsChildToCollection() {
        Child c1 = new Child("c1");
        Child c2 = new Child("c2");
        setter.addComplexProperty("Child", c1);
        setter.addComplexProperty("Child", c2);
        assertEquals(2, bean.getChildren().size());
        assertSame(c1, bean.getChildren().get(0));
        assertSame(c2, bean.getChildren().get(1));
    }

    @Test
    public void testAddComplexPropertyWhenAdderIsMissingEmitsError() {
        Child dummy = new Child("dummy");
        setter.addComplexProperty("NonExisting", dummy);
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Could not find method [addNonExisting]"));
        assertTrue("Expected an error about missing adder", errorFound);
        // collection must stay empty
        assertTrue(bean.getChildren().isEmpty());
    }

    @Test
    public void testAddComplexPropertyWithIncompatibleTypeEmitsError() {
        // The adder expects Child, we pass a String – should trigger a type‑mismatch error.
        setter.addComplexProperty("Child", "not-a-child");
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("object is not assignable"));
        assertTrue("Expected an error about type incompatibility", errorFound);
        assertTrue(bean.getChildren().isEmpty());
    }

    /* -------------------------------------------------------------
     *  4. setComplexProperty – setting a non‑collection complex property
     * ------------------------------------------------------------- */

    @Test
    public void testSetComplexPropertySetsSingleChild() {
        Child child = new Child("single");
        setter.setComplexProperty("Child", child);
        assertSame(child, bean.getSingleChild());
    }

    @Test
    public void testSetComplexPropertyWhenSetterIsMissingEmitsWarning() {
        Child child = new Child("orphan");
        setter.setComplexProperty("NonExisting", child);
        boolean warningFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Not setter method for property [NonExisting]"));
        assertTrue("Expected a warning about missing setter", warningFound);
        assertNull(bean.getSingleChild());
    }

    @Test
    public void testSetComplexPropertyWithWrongTypeEmitsError() {
        // The setter expects Child, we supply a String.
        setter.setComplexProperty("Child", "wrong-type");
        boolean errorFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("object is not assignable"));
        assertTrue("Expected an error about type incompatibility", errorFound);
        assertNull(bean.getSingleChild());
    }

    /* -------------------------------------------------------------
     *  5. computeAggregationType – delegating to AggregationAssessor
     * ------------------------------------------------------------- */

    @Test
    public void testComputeAggregationTypeForSimpleProperty() {
        AggregationType type = setter.computeAggregationType("name");
        // For a simple scalar property the expected type is AS_BASIC_PROPERTY.
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationTypeForCollectionProperty() {
        AggregationType type = setter.computeAggregationType("item");
        // The "item" property is a collection (adder exists) → basic collection.
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeForComplexProperty() {
        AggregationType type = setter.computeAggregationType("Child");
        // The "Child" property can be both a collection (adder) and a complex setter.
        // The assessor prefers the collection form when both exist.
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, type);
    }

    /* -------------------------------------------------------------
     *  6. getClassNameViaImplicitRules – implicit component resolution
     * ------------------------------------------------------------- */

    @Test
    public void testGetClassNameViaImplicitRulesResolvesRegisteredComponent() {
        // Register a default component type for the tag "myChild" under TestBean.
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(TestBean.class, "myChild", Child.class);

        Class<?> resolved = setter.getClassNameViaImplicitRules("myChild",
                AggregationType.AS_COMPLEX_PROPERTY, registry);
        assertEquals(Child.class, resolved);
    }

    @Test
    public void testGetClassNameViaImplicitRulesReturnsNullWhenNotRegistered() {
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();
        Class<?> resolved = setter.getClassNameViaImplicitRules("unknownTag",
                AggregationType.AS_COMPLEX_PROPERTY, emptyRegistry);
        assertNull(resolved);
    }

    /* -------------------------------------------------------------
     *  7. Miscellaneous getters
     * ------------------------------------------------------------- */

    @Test
    public void testGetObjClassReturnsCorrectClass() {
        assertEquals(TestBean.class, setter.getObjClass());
    }

    @Test
    public void testGetObjReturnsTheOriginalInstance() {
        assertSame(bean, setter.getObj());
    }
}
