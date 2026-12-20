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
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertySetter}.
 *
 * The tests use real implementations of the Logback classes that are
 * required for the construction of {@link PropertySetter}.  A very small
 * {@link SimpleContext} implementation is provided so that we do not need
 * any external Logback infrastructure.
 *
 * A {@link TestablePropertySetter} subclass is used to capture the messages
 * that {@link PropertySetter} writes through {@code addWarn}/{@code addError}
 * so that the tests can assert on them.
 */
public class PropertySetterTest {

    /**
     * Minimal {@link Context} implementation needed for the tests.
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "simple"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Helper class that records warnings and errors emitted by {@link PropertySetter}.
     */
    private static class TestablePropertySetter extends PropertySetter {

        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();

        TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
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
    }

    /**
     * Simple bean used throughout the tests.  It contains a mixture of
     * setters, adders and collection fields so that the various {@code PropertySetter}
     * code paths can be exercised.
     */
    public static class TestBean {

        private String name;
        private int age;
        private boolean male;

        private final List<Child> children = new ArrayList<>();
        private final List<Integer> numbers = new ArrayList<>();

        private Config config;

        // ----- basic setters -------------------------------------------------
        public void setName(String name) { this.name = name; }
        public void setAge(int age)    { this.age = age; }
        public void setMale(boolean male) { this.male = male; }

        // ----- adder for a complex property ---------------------------------
        public void addChild(Child child) { this.children.add(child); }

        // ----- adder for a basic property (int) -----------------------------
        public void addNumber(int n) { this.numbers.add(n); }

        // ----- complex setter ------------------------------------------------
        public void setConfig(Config cfg) { this.config = cfg; }

        // getters for verification
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isMale() { return male; }
        public List<Child> getChildren() { return children; }
        public List<Integer> getNumbers() { return numbers; }
        public Config getConfig() { return config; }
    }

    /** Simple classes used as complex property values. */
    public static class Child {
        final String id;
        Child(String id) { this.id = id; }
        public String getId() { return id; }
    }

    public static class Config {
        final String value;
        Config(String v) { this.value = v; }
        public String getValue() { return value; }
    }

    private TestablePropertySetter createSetter(Object target) {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        return new TestablePropertySetter(cache, target);
    }

    // -------------------------------------------------------------------------
    //  setProperty() – basic conversion tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetPropertyString() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("name", "John Doe");
        assertEquals("John Doe", bean.getName());
        assertTrue(ps.warnings.isEmpty());
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testSetPropertyInt() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetPropertyBoolean() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("male", "true");
        assertTrue(bean.isMale());

        // also test false
        ps.setProperty("male", "false");
        assertFalse(bean.isMale());
    }

    @Test
    public void testSetPropertyNoSetterProducesWarning() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("nonExisting", "value");
        assertEquals(1, ps.warnings.size());
        assertTrue(ps.warnings.get(0).contains("No setter for property [nonExisting]"));
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        TestBean bean = new TestBean();
        bean.setName("initial");
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("name", null); // should do nothing
        assertEquals("initial", bean.getName());
        assertTrue(ps.warnings.isEmpty());
        assertTrue(ps.errors.isEmpty());
    }

    // -------------------------------------------------------------------------
    //  addComplexProperty() – adder method handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddComplexPropertySuccess() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        Child child = new Child("c1");
        ps.addComplexProperty("Child", child); // method name is addChild (capitalized first letter)
        assertEquals(1, bean.getChildren().size());
        assertSame(child, bean.getChildren().get(0));
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testAddComplexPropertyMissingAdderProducesError() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addComplexProperty("Missing", new Object());
        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("Could not find method [addMissing]"));
    }

    // -------------------------------------------------------------------------
    //  addBasicProperty() – basic type conversion via adder
    // -------------------------------------------------------------------------

    @Test
    public void testAddBasicPropertySuccess() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addBasicProperty("number", "7");
        assertEquals(1, bean.getNumbers().size());
        assertEquals(Integer.valueOf(7), bean.getNumbers().get(0));
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testAddBasicPropertyConversionFailureLogsError() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addBasicProperty("number", "notAnInt");
        assertTrue(bean.getNumbers().isEmpty());
        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("Conversion to type"));
    }

    @Test
    public void testAddBasicPropertyMissingAdderLogsError() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addBasicProperty("unknown", "value");
        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("No adder for property [Unknown]"));
    }

    // -------------------------------------------------------------------------
    //  setComplexProperty() – complex setter handling
    // -------------------------------------------------------------------------

    @Test
    public void testSetComplexPropertySuccess() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        Config cfg = new Config("cfg1");
        ps.setComplexProperty("Config", cfg); // method name is setConfig
        assertSame(cfg, bean.getConfig());
        assertTrue(ps.warnings.isEmpty());
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testSetComplexPropertyWrongTypeProducesError() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        // Passing a String where Config is expected
        ps.setComplexProperty("Config", "notAConfig");
        assertNull(bean.getConfig());
        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("A \"java.lang.String\" object is not assignable to a \"ch.qos.logback.core.joran.util.PropertySetterTest$Config\" variable."));
    }

    @Test
    public void testSetComplexPropertyMissingSetterLogsWarn() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setComplexProperty("Missing", new Object());
        assertEquals(1, ps.warnings.size());
        assertTrue(ps.warnings.get(0).contains("Not setter method for property [Missing]"));
    }

    // -------------------------------------------------------------------------
    //  computeAggregationType() – delegation test
    // -------------------------------------------------------------------------

    @Test
    public void testComputeAggregationTypeDelegatesToAssessor() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);

        // The bean has no collection‑type properties, therefore the assessor should
        // return NOT_FOUND for an unknown name.
        AggregationType type = ps.computeAggregationType("nonExisting");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    // -------------------------------------------------------------------------
    //  getClassNameViaImplicitRules() – simple delegation test
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassNameViaImplicitRulesReturnsNullWhenNoRule() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Class<?> result = ps.getClassNameViaImplicitRules("anyName", AggregationType.AS_BASIC_PROPERTY, registry);
        // With an empty registry there is no implicit rule, so null is expected.
        assertNull(result);
    }

    // -------------------------------------------------------------------------
    //  Miscellaneous getters
    // -------------------------------------------------------------------------

    @Test
    public void testGetObjAndObjClass() {
        TestBean bean = new TestBean();
        TestablePropertySetter ps = createSetter(bean);
        assertSame(bean, ps.getObj());
        assertEquals(TestBean.class, ps.getObjClass());
    }
}
