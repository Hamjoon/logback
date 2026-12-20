package ch.qos.logback.core.joran.util;
import ch.qos.logback.core.joran.util.AggregationAssessor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationAssessor;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /* -------------------------------------------------------------
     *  Helper classes used only for the tests
     * ------------------------------------------------------------- */

    /** Minimal implementation of the Context interface – all methods
     *  return null or no‑op because the tests never need a real context. */
    static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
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

    /** Simple bean used as the target of PropertySetter. */
    public static class SimpleBean {
        private int age;
        private Item item;
        private final List<Item> items = new ArrayList<>();
        private final List<String> tags = new ArrayList<>();

        public void setAge(int age) { this.age = age; }
        public int getAge() { return age; }

        public void setItem(Item item) { this.item = item; }
        public Item getItem() { return item; }

        public void addItem(Item i) { items.add(i); }
        public List<Item> getItems() { return items; }

        public void addTag(String tag) { tags.add(tag); }
        public List<String> getTags() { return tags; }

        public void addNumber(int n) { /* deliberately empty – used to test conversion failure */ }
    }

    /** Simple class used as a complex property. */
    public static class Item { }

    /** Sub‑class of BeanDescription that makes the protected constructor accessible. */
    static class TestBeanDescription extends BeanDescription {
        public TestBeanDescription(Class<?> clazz,
                                   Map<String, Method> getterMap,
                                   Map<String, Method> setterMap,
                                   Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    /** BeanDescriptionCache that returns a pre‑built BeanDescription for SimpleBean. */
    static class TestBeanDescriptionCache extends BeanDescriptionCache {
        private final BeanDescription beanDescription;

        public TestBeanDescriptionCache(Context ctx) {
            super(ctx);
            this.beanDescription = buildBeanDescription();
        }

        private BeanDescription buildBeanDescription() {
            try {
                Map<String, Method> getters = new HashMap<>();
                Map<String, Method> setters = new HashMap<>();
                Map<String, Method> adders = new HashMap<>();

                // setters
                setters.put("age", SimpleBean.class.getMethod("setAge", int.class));
                setters.put("item", SimpleBean.class.getMethod("setItem", Item.class));

                // adders
                adders.put("item", SimpleBean.class.getMethod("addItem", Item.class));
                adders.put("tag", SimpleBean.class.getMethod("addTag", String.class));
                adders.put("number", SimpleBean.class.getMethod("addNumber", int.class));

                return new TestBeanDescription(SimpleBean.class, getters, setters, adders);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public BeanDescription getBeanDescription(Class<?> clazz) {
            if (clazz == SimpleBean.class) {
                return beanDescription;
            }
            return null;
        }
    }

    /** A PropertySetter that records warnings and errors instead of delegating to a StatusManager. */
    static class TestablePropertySetter extends PropertySetter {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();

        public TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " | " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " | " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Actual test cases – one test per public method of PropertySetter
     * ------------------------------------------------------------- */

    @Test
    public void testSetProperty_withValidIntConversion() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.setProperty("age", "27");

        assertEquals(27, bean.getAge());
        assertTrue(ps.warnings.isEmpty());
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testSetProperty_missingSetterProducesWarning() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.setProperty("nonExisting", "value");

        assertEquals(1, ps.warnings.size());
        assertTrue(ps.warnings.get(0).contains("No setter for property [nonExisting]"));
    }

    @Test
    public void testSetProperty_invalidConversionProducesWarning() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.setProperty("age", "notANumber");

        // conversion fails – age must stay at its default value (0)
        assertEquals(0, bean.getAge());
        assertEquals(1, ps.warnings.size());
        assertTrue(ps.warnings.get(0).contains("Failed to set property [age]"));
    }

    @Test
    public void testAddComplexProperty_successfulAdder() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        Item item = new Item();
        ps.addComplexProperty("Item", item);

        assertEquals(1, bean.getItems().size());
        assertSame(item, bean.getItems().get(0));
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testAddComplexProperty_missingAdderProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.addComplexProperty("Missing", new Object());

        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("Could not find method [addMissing]"));
    }

    @Test
    public void testAddBasicProperty_successfulConversionAndAdder() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.addBasicProperty("tag", "alpha");

        assertEquals(1, bean.getTags().size());
        assertEquals("alpha", bean.getTags().get(0));
        assertTrue(ps.errors.isEmpty());
    }

    @Test
    public void testAddBasicProperty_conversionFailureProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        // addNumber expects an int, passing a non‑numeric string should fail
        ps.addBasicProperty("number", "abc");

        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("Conversion to type"));
    }

    @Test
    public void testSetComplexProperty_successfulSetter() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        Item item = new Item();
        ps.setComplexProperty("Item", item);

        assertSame(item, bean.getItem());
        assertTrue(ps.errors.isEmpty());
        assertTrue(ps.warnings.isEmpty());
    }

    @Test
    public void testSetComplexProperty_missingSetterProducesWarning() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        ps.setComplexProperty("NonExisting", new Item());

        assertEquals(1, ps.warnings.size());
        assertTrue(ps.warnings.get(0).contains("Not setter method for property [NonExisting]"));
    }

    @Test
    public void testSetComplexProperty_typeMismatchProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        // The setter expects an Item, we give a String -> type mismatch
        ps.setComplexProperty("Item", "I am not an Item");

        assertEquals(1, ps.errors.size());
        assertTrue(ps.errors.get(0).contains("is not assignable"));
    }

    @Test
    public void testComputeAggregationType_delegatesToAssessor() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        AggregationType type = ps.computeAggregationType("age");
        // The exact value depends on AggregationAssessor implementation, but it must be non‑null
        assertNotNull(type);
    }

    @Test
    public void testGetObjClass_returnsCorrectClass() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        assertEquals(SimpleBean.class, ps.getObjClass());
    }

    @Test
    public void testGetObj_returnsOriginalObject() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        assertSame(bean, ps.getObj());
    }

    @Test
    public void testGetClassNameViaImplicitRules_executesWithoutException() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = new TestablePropertySetter(
                new TestBeanDescriptionCache(new SimpleContext()), bean);

        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // No explicit rules are added – we only verify that the method can be called
        Class<?> result = ps.getClassNameViaImplicitRules("item", AggregationType.AS_COMPLEX_PROPERTY, registry);
        // Result may be null depending on the internal rules; the important part is that no exception is thrown
        assertTrue(result == null || result == Item.class);
    }
}
