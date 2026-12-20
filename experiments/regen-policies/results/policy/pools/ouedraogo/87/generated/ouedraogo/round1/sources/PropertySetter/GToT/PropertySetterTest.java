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

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used by the tests
     *  ---------------------------------------------------------------------*/

    /** Minimal Context implementation – only the methods required for the
     *  construction of BeanDescriptionCache and AggregationAssessor are
     *  needed. All other methods return harmless defaults. */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean that has a variety of setters and adder methods. */
    public static class SimpleBean {
        private String name;
        private int age;
        private boolean active;
        private final List<String> items = new ArrayList<>();

        public void setName(String name) { this.name = name; }
        public String getName() { return name; }

        public void setAge(int age) { this.age = age; }
        public int getAge() { return age; }

        public void setActive(boolean active) { this.active = active; }
        public boolean isActive() { return active; }

        // adder for a basic (String) property collection
        public void addItem(String item) { items.add(item); }
        // adder for a complex property (here just another String for demo)
        public void addComplex(String complex) { items.add("C:" + complex); }

        public List<String> getItems() { return items; }

        // setter for a complex property
        public void setComplex(String complex) { items.add("S:" + complex); }
    }

    private BeanDescriptionCache beanDescriptionCache;
    private SimpleContext simpleContext;

    @Before
    public void setUp() {
        simpleContext = new SimpleContext();
        beanDescriptionCache = new BeanDescriptionCache(simpleContext);
    }

    /** -----------------------------------------------------------------------
     *  1.  Tests for setProperty(String, String)
     *  ---------------------------------------------------------------------*/

    @Test
    public void testSetProperty_stringSuccess() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("name", "John Doe");
        assertEquals("John Doe", bean.getName());
    }

    @Test
    public void testSetProperty_intConversionSuccess() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetProperty_booleanConversionSuccess() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("active", "true");
        assertTrue(bean.isActive());
    }

    @Test
    public void testSetProperty_unknownPropertyIsIgnored() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // there is no setter called setFoo
        ps.setProperty("foo", "bar");
        // bean state must stay at defaults
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
        assertFalse(bean.isActive());
    }

    @Test
    public void testSetProperty_nullValueIsIgnored() {
        SimpleBean bean = new SimpleBean();
        bean.setName("initial");
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("name", null);
        assertEquals("initial", bean.getName());
    }

    @Test
    public void testSetProperty_invalidIntConversionDoesNotChangeValue() {
        SimpleBean bean = new SimpleBean();
        bean.setAge(10);
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setProperty("age", "notANumber");
        // age must stay unchanged because conversion failed
        assertEquals(10, bean.getAge());
    }

    /** -----------------------------------------------------------------------
     *  2.  Tests for addComplexProperty(String, Object)
     *  ---------------------------------------------------------------------*/

    @Test
    public void testAddComplexProperty_successfulAdder() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addComplexProperty("Complex", "value");
        // the adder adds a marker "C:" to the stored string
        assertTrue(bean.getItems().contains("C:value"));
    }

    @Test
    public void testAddComplexProperty_missingAdderDoesNothing() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // there is no addMissing method
        ps.addComplexProperty("Missing", "any");
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddComplexProperty_typeMismatchIsRejected() {
        // create a bean with adder that expects String, pass Integer
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addComplexProperty("Item", 123); // Integer not assignable to String
        // nothing should be added
        assertTrue(bean.getItems().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testAddComplexProperty_nullComplexObjectThrowsNPE() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // This will cause a NPE when complexProperty.getClass() is invoked
        ps.addComplexProperty("Item", null);
    }

    /** -----------------------------------------------------------------------
     *  3.  Tests for addBasicProperty(String, String)
     *  ---------------------------------------------------------------------*/

    @Test
    public void testAddBasicProperty_successfulAdder() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // name will be capitalized to "Item" and the adder "addItem" will be found
        ps.addBasicProperty("item", "basicValue");
        assertTrue(bean.getItems().contains("basicValue"));
    }

    @Test
    public void testAddBasicProperty_nullStringIsIgnored() {
        SimpleBean bean = new SimpleBean();
        bean.addItem("preExisting");
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addBasicProperty("item", null);
        // collection must stay unchanged
        assertEquals(1, bean.getItems().size());
        assertTrue(bean.getItems().contains("preExisting"));
    }

    @Test
    public void testAddBasicProperty_missingAdderDoesNothing() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // there is no adder called addMissing
        ps.addBasicProperty("missing", "value");
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testAddBasicProperty_conversionFailureLeavesStateUnchanged() {
        // adder expects String, conversion will never fail, so we simulate a failure
        // by using a bean with an adder that expects an int (not present in SimpleBean)
        // Instead we rely on the fact that if conversion throws, the method logs error
        // and does not add anything. Here we pass a value that cannot be converted to
        // an int for a hypothetical adder; because SimpleBean does not have such setter,
        // the test simply ensures no exception is thrown.
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.addBasicProperty("age", "notANumber"); // no adder for "age", should be a no‑op
        assertTrue(bean.getItems().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  4.  Tests for setComplexProperty(String, Object)
     *  ---------------------------------------------------------------------*/

    @Test
    public void testSetComplexProperty_successfulSetter() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setComplexProperty("Complex", "cvalue");
        // The setter adds a marker "S:" to the list
        assertTrue(bean.getItems().contains("S:cvalue"));
    }

    @Test
    public void testSetComplexProperty_missingSetterDoesNothing() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        ps.setComplexProperty("Missing", "any");
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void testSetComplexProperty_typeMismatchIsRejected() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // setComplex expects String, we pass an Integer
        ps.setComplexProperty("Complex", 123);
        assertTrue(bean.getItems().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  5.  Tests for computeAggregationType(String) and getClassNameViaImplicitRules
     *  ---------------------------------------------------------------------*/

    @Test
    public void testComputeAggregationType_returnsNotNull() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        AggregationType type = ps.computeAggregationType("name");
        assertNotNull(type);
    }

    @Test
    public void testGetClassNameViaImplicitRules_delegatesWithoutException() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> clazz = ps.getClassNameViaImplicitRules("name", AggregationType.AS_BASIC_PROPERTY, registry);
        // The method may legitimately return null if no rule applies – we only verify that
        // the call does not throw.
        // (No assertions on the value itself.)
    }

    /** -----------------------------------------------------------------------
     *  6.  Tests for auxiliary public methods
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGetObjClassReturnsCorrectClass() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        assertEquals(SimpleBean.class, ps.getObjClass());
    }

    @Test
    public void testGetObjReturnsOriginalObject() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        assertSame(bean, ps.getObj());
    }

    @Test
    public void testSetContextPropagatesToAggregationAssessor() {
        SimpleBean bean = new SimpleBean();
        PropertySetter ps = new PropertySetter(beanDescriptionCache, bean);
        // use the same SimpleContext instance as context
        ps.setContext(simpleContext);
        // No exception means delegation succeeded.
        // (We cannot directly inspect the internal AggregationAssessor, but the call must not fail.)
    }
}
