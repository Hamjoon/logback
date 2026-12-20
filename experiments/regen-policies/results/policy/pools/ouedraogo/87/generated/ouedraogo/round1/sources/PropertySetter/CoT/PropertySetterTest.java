package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertySetter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic happy‑path usage)</li>
 *   <li>Edge cases such as null arguments, missing setters/adders, and conversion failures</li>
 *   <li>Exception handling paths inside the private {@code setProperty(Method, String)} method</li>
 * </ul>
 *
 * A tiny {@code DummyContext} and {@code DummyStatusManager} are supplied so that the
 * {@code ContextAwareBase} super‑class can operate without a full Logback environment.
 */
public class PropertySetterTest {

    /** Simple bean used as the target of property setting. */
    public static class TestBean {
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

        // adder for a basic (String) property collection
        public void addItem(String item) { items.add(item); }
        public List<String> getItems() { return items; }

        // adder for a complex property (Child)
        public void addChild(Child child) { this.child = child; }
        public Child getChild() { return child; }

        // setter for a complex property
        public void setChild(Child child) { this.child = child; }
    }

    /** Simple complex type used by {@link TestBean}. */
    public static class Child {
        private final String value;
        public Child(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** Minimal {@link Context} implementation required by Logback base classes. */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
        // default methods from the interface are inherited automatically
    }

    /** Minimal {@link StatusManager} implementation – simply discards messages. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
    }

    private BeanDescriptionCache beanDescriptionCache;
    private DummyContext dummyContext;

    @Before
    public void setUp() {
        dummyContext = new DummyContext();
        beanDescriptionCache = new BeanDescriptionCache(dummyContext);
    }

    /** -----------------------------------------------------------------------
     *  List of public methods (extracted from PropertySetter):
     *  -----------------------------------------------------------------------
     *  1. PropertySetter(BeanDescriptionCache beanDescriptionCache, Object obj)
     *  2. void setContext(Context context)
     *  3. void setProperty(String name, String value)
     *  4. AggregationType computeAggregationType(String name)
     *  5. Class<?> getObjClass()
     *  6. void addComplexProperty(String name, Object complexProperty)
     *  7. void addBasicProperty(String name, String strValue)
     *  8. void setComplexProperty(String name, Object complexProperty)
     *  9. Object getObj()
     * 10. Class<?> getClassNameViaImplicitRules(String name,
     *                                            AggregationType aggregationType,
     *                                            DefaultNestedComponentRegistry registry)
     *  ----------------------------------------------------------------------- */

    /* -----------------------------------------------------------------------
     *  Basic happy‑path tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testSetProperty_StringSetter() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("name", "Alice");
        assertEquals("Alice", bean.getName());
    }

    @Test
    public void testSetProperty_IntSetter() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetProperty_BooleanSetter() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("active", "true");
        assertTrue(bean.isActive());
    }

    @Test
    public void testAddComplexProperty_ValidAdder() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addComplexProperty("Child", new Child("c1"));
        // The adder method addChild(Child) should have been invoked
        assertNotNull(bean.getChild());
        assertEquals("c1", bean.getChild().getValue());
    }

    @Test
    public void testAddBasicProperty_ValidAdder() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addBasicProperty("item", "first");
        assertEquals(1, bean.getItems().size());
        assertEquals("first", bean.getItems().get(0));
    }

    @Test
    public void testSetComplexProperty_ValidSetter() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        Child child = new Child("c2");
        ps.setComplexProperty("Child", child);
        assertSame(child, bean.getChild());
    }

    @Test
    public void testComputeAggregationType_DelegatesToAssessor() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // The default assessor will treat unknown names as NOT_FOUND
        assertEquals(AggregationType.NOT_FOUND, ps.computeAggregationType("nonExisting"));
    }

    @Test
    public void testGetObjClass() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        assertEquals(TestBean.class, ps.getObjClass());
    }

    @Test
    public void testGetObj() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        assertSame(bean, ps.getObj());
    }

    @Test
    public void testGetClassNameViaImplicitRules() {
        // Register an implicit component type for property "child"
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(TestBean.class, "child", Child.class);

        PropertySetter ps = new PropertySetter(beanDescriptionCache, new TestBean());
        Class<?> result = ps.getClassNameViaImplicitRules(
                "child",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);
        assertEquals(Child.class, result);
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testSetProperty_NullValueIsIgnored() {
        TestBean bean = new TestBean();
        bean.setName("initial");
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("name", null); // should be ignored
        assertEquals("initial", bean.getName());
    }

    @Test
    public void testSetProperty_UnknownPropertyDoesNotThrow() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // No setter named "unknown" – should simply log a warning and leave bean unchanged
        ps.setProperty("unknown", "value");
        // Verify that none of the known fields were modified
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
        assertFalse(bean.isActive());
    }

    @Test
    public void testSetProperty_ConversionFailureDoesNotSetField() {
        TestBean bean = new TestBean();
        bean.setAge(10); // initial value
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // Attempt to set integer field with a non‑numeric string
        ps.setProperty("age", "notANumber");
        // The original value must remain unchanged
        assertEquals(10, bean.getAge());
    }

    @Test
    public void testAddComplexProperty_MissingAdderIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // "NonExisting" has no adder method; should not throw
        ps.addComplexProperty("NonExisting", new Child("c3"));
        // Bean remains unchanged
        assertNull(bean.getChild());
    }

    @Test
    public void testAddComplexProperty_TypeMismatchIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // The adder addItem expects String, we pass a Child – mismatch
        ps.addComplexProperty("Item", new Child("c4"));
        // No item should have been added
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicProperty_NullStringIsIgnored() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addBasicProperty("item", null); // should be ignored
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicProperty_MissingAdderIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // No adder for "nonExisting"
        ps.addBasicProperty("nonExisting", "value");
        // No exception, bean unchanged
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicProperty_ConversionFailureIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // The adder addItem expects a String, conversion will never fail, so we force a failure
        // by using a property whose setter expects an int (e.g., "age") but we call addBasicProperty.
        // Since there is no adder for "age", the method will log an error and return.
        ps.addBasicProperty("age", "notAnInt");
        // No change to bean's age
        assertEquals(0, bean.getAge());
    }

    @Test
    public void testSetComplexProperty_MissingSetterIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // No setter named "NonExisting"
        ps.setComplexProperty("NonExisting", new Child("c5"));
        // Bean unchanged
        assertNull(bean.getChild());
    }

    @Test
    public void testSetComplexProperty_TypeMismatchIsHandledGracefully() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // The setter setChild expects Child, we pass a String – mismatch
        ps.setComplexProperty("Child", "I am not a Child");
        // Child must stay null
        assertNull(bean.getChild());
    }

    @Test
    public void testSetContext_PropagationToAggregationAssessor() {
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setContext(dummyContext);
        // No direct observable effect, but the call must not throw.
        // (The test simply ensures the method exists and is callable.)
    }
}
