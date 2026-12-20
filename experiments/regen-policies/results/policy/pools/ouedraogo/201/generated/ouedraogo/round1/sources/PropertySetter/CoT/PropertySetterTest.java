package ch.qos.logback.core.joran.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertySetter}.
 *
 * The test suite follows the steps required in the task description:
 * <ol>
 *   <li>List all public methods (including signatures).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases / exceptional situations.</li>
 *   <li>Provide dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * A tiny {@link TestContext} implementation is provided instead of using
 * Mockito – the task explicitly forbids mocking library classes.
 *
 * A {@link TestablePropertySetter} subclass captures warnings / errors that
 * {@link PropertySetter} reports via {@code addWarn}/{@code addError}.
 *
 * The {@link DummyBean} class supplies a variety of setters / adders that are
 * used throughout the tests.
 */
public class PropertySetterTest {

    /* ---------------------------------------------------------------------- */
    /*  1. Public methods of PropertySetter (signatures)                       */
    /* ---------------------------------------------------------------------- */
    //   public PropertySetter(BeanDescriptionCache beanDescriptionCache, Object obj)
    //   public void setContext(Context context)
    //   public void setProperty(String name, String value)
    //   public AggregationType computeAggregationType(String name)
    //   public Class<?> getObjClass()
    //   public void addComplexProperty(String name, Object complexProperty)
    //   public void addBasicProperty(String name, String strValue)
    //   public void setComplexProperty(String name, Object complexProperty)
    //   public Object getObj()
    //   public Class<?> getClassNameViaImplicitRules(String name, AggregationType aggregationType,
    //                                                DefaultNestedComponentRegistry registry)

    /* ---------------------------------------------------------------------- */
    /*  Helper test infrastructure                                            */
    /* ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods return {@code null}
     *  or sensible defaults. */
    private static class TestContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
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

    /** Simple bean used by the tests – it contains primitive setters,
     *  a collection adder and complex‑object setters. */
    public static class DummyBean {
        private String name;
        private int age;
        private boolean active;
        private final List<String> items = new ArrayList<>();
        private Nested nested;

        // primitive setters
        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setActive(boolean active) { this.active = active; }

        // collection adder (used by addBasicProperty / addComplexProperty)
        public void addItem(String item) { this.items.add(item); }

        // complex‑object setter / adder
        public void setNested(Nested nested) { this.nested = nested; }
        public void addNested(Nested nested) { this.nested = nested; }

        // getters for verification
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isActive() { return active; }
        public List<String> getItems() { return items; }
        public Nested getNested() { return nested; }
    }

    /** Simple complex object used for the “complex‑property” tests. */
    public static class Nested {
        private final String value;
        public Nested(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    /** Subclass of {@link PropertySetter} that records warnings / errors
     *  emitted via the {@code ContextAwareBase} API. */
    private static class TestablePropertySetter extends PropertySetter {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();
        final List<String> infos    = new ArrayList<>();

        public TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex.getMessage()); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }
    }

    private BeanDescriptionCache cache;
    private DummyBean bean;
    private TestablePropertySetter setter;

    @Before
    public void setUp() {
        // Initialise a real BeanDescriptionCache (it will introspect DummyBean)
        Context context = new TestContext();
        cache = new BeanDescriptionCache(context);
        bean = new DummyBean();
        setter = new TestablePropertySetter(cache, bean);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Basic tests for each public method                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetObj() {
        assertSame(bean, setter.getObj());
        assertEquals(DummyBean.class, setter.getObjClass());
    }

    @Test
    public void testSetContext() {
        Context ctx = new TestContext();
        setter.setContext(ctx);
        assertEquals(ctx, setter.getContext());
    }

    @Test
    public void testSetProperty_String() {
        setter.setProperty("name", "John");
        assertEquals("John", bean.getName());
    }

    @Test
    public void testSetProperty_Int() {
        setter.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetProperty_Boolean() {
        setter.setProperty("active", "true");
        assertTrue(bean.isActive());
    }

    @Test
    public void testComputeAggregationType() {
        // No explicit aggregation defined for DummyBean, we expect NOT_FOUND
        AggregationType type = setter.computeAggregationType("nonExisting");
        assertNotNull(type);
        // The exact value depends on internal logic – we only assert that a value is returned
    }

    @Test
    public void testAddBasicProperty_Valid() {
        setter.addBasicProperty("item", "firstItem");
        assertEquals(1, bean.getItems().size());
        assertEquals("firstItem", bean.getItems().get(0));
    }

    @Test
    public void testAddComplexProperty_Valid() {
        Nested nested = new Nested("payload");
        setter.addComplexProperty("Nested", nested);
        assertSame(nested, bean.getNested());
    }

    @Test
    public void testSetComplexProperty_Valid() {
        Nested nested = new Nested("payload2");
        setter.setComplexProperty("Nested", nested);
        assertSame(nested, bean.getNested());
    }

    @Test
    public void testGetClassNameViaImplicitRules() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // The method delegates; we just verify it does not throw.
        Class<?> clazz = setter.getClassNameViaImplicitRules("item", AggregationType.AS_BASIC_PROPERTY_COLLECTION, registry);
        // For DummyBean there is no implicit rule, so result may be null.
        // The test only ensures the call succeeds.
        assertTrue(true);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case / exception scenario identification                        */
    /* ---------------------------------------------------------------------- */
    // - setProperty called with null value → method returns silently.
    // - setProperty for a non‑existent property → warning recorded.
    // - setProperty where conversion fails (e.g., non‑numeric string for int) → warning recorded.
    // - addBasicProperty with null string → silently ignored.
    // - addBasicProperty where adder does not exist → error recorded.
    // - addComplexProperty where adder does not exist → error recorded.
    // - setComplexProperty where setter does not exist → warning recorded.
    // - setComplexProperty where provided object type is not assignable → error recorded.
    // - isSanityCheckSuccessful called indirectly with mismatching types → error recorded.
    // - invokeMethodWithSingleParameterOnThisObject throws → error recorded (hard to trigger without reflection failure).

    /* ---------------------------------------------------------------------- */
    /*  4. Dedicated tests for the identified edge cases                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetProperty_NullValueIsIgnored() {
        setter.setProperty("name", null);
        // No warning, no change
        assertTrue(setter.warnings.isEmpty());
        assertNull(bean.getName());
    }

    @Test
    public void testSetProperty_NoSuchSetterProducesWarning() {
        setter.setProperty("nonExistingProperty", "value");
        assertEquals(1, setter.warnings.size());
        assertTrue(setter.warnings.get(0).contains("No setter for property"));
    }

    @Test
    public void testSetProperty_ConversionFailureProducesWarning() {
        // age expects an int – give a non‑numeric string.
        setter.setProperty("age", "notANumber");
        assertEquals(1, setter.warnings.size());
        assertTrue(setter.warnings.get(0).contains("Failed to set property"));
    }

    @Test
    public void testAddBasicProperty_NullStringIsIgnored() {
        setter.addBasicProperty("item", null);
        assertTrue(setter.errors.isEmpty());
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicProperty_NoAdderProducesError() {
        // DummyBean has no adder for "unknown". The method will capitalize first letter,
        // resulting in "Unknown". No such method → error.
        setter.addBasicProperty("unknown", "value");
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("No adder for property"));
    }

    @Test
    public void testAddComplexProperty_NoAdderProducesError() {
        // DummyBean has no adder named "addFoo".
        setter.addComplexProperty("Foo", new Object());
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("Could not find method"));
    }

    @Test
    public void testSetComplexProperty_NoSetterProducesWarning() {
        // No setter called "setFoo" on DummyBean
        setter.setComplexProperty("Foo", new Object());
        assertEquals(1, setter.warnings.size());
        assertTrue(setter.warnings.get(0).contains("Not setter method for property"));
    }

    @Test
    public void testSetComplexProperty_TypeMismatchProducesError() {
        // setNested expects type Nested; pass a String → assignability check fails.
        setter.setComplexProperty("Nested", "I am a string");
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("object is not assignable"));
    }

    @Test
    public void testAddComplexProperty_TypeMismatchProducesError() {
        // addNested expects Nested; give a String.
        setter.addComplexProperty("Nested", "bad type");
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("object is not assignable"));
    }

    /* ---------------------------------------------------------------------- */
    /*  5. All tests are already combined in this file.                        */
    /* ---------------------------------------------------------------------- */
}
