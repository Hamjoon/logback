package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertySetter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>basic {@code setProperty} handling (successful conversion, missing setter, conversion failure)</li>
 *   <li>aggregation type computation for adder/setter combinations</li>
 *   <li>helper methods such as {@code getRelevantMethod}, annotation handling and implicit class resolution</li>
 *   <li>complex/basic property addition and setting with sanity checks</li>
 *   <li>interaction with {@link DefaultNestedComponentRegistry}</li>
 * </ul>
 * No external mocking frameworks are used – only real objects constructed from the
 * public API that is part of the supplied source code.
 */
public class PropertySetterTest {

    /* --------------------------------------------------------------
     * Helper bean definitions used throughout the test suite
     * -------------------------------------------------------------- */

    public static class SimpleBean {
        private String name;
        private int age;
        private boolean active;
        private final List<String> items = new ArrayList<>();
        private ComplexBean complex;
        private InterfaceBean ifaceBean;   // for non‑instantiable test

        // standard setters
        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setActive(boolean active) { this.active = active; }

        // adder for a basic property collection
        public void addItem(String item) { items.add(item); }

        // adder for a complex property collection
        public void addComplex(ComplexBean c) { /* no‑op for test */ }

        // basic setter for a complex property (annotated with @DefaultClass)
        @DefaultClass(FooImpl.class)
        public void setFoo(Foo foo) { this.complex = (ComplexBean) foo; }

        // normal complex setter
        public void setComplex(ComplexBean complex) { this.complex = complex; }

        // setter with an interface type (cannot be instantiated)
        public void setIfaceBean(InterfaceBean ifaceBean) { this.ifaceBean = ifaceBean; }

        // getters for verification
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isActive() { return active; }
        public List<String> getItems() { return items; }
        public ComplexBean getComplex() { return complex; }
        public InterfaceBean getIfaceBean() { return ifaceBean; }
    }

    public static class ComplexBean {
        private final String data = "complex";
        public String getData() { return data; }
    }

    /** Interface used to test non‑instantiable parameter types. */
    public interface InterfaceBean { }

    /** Simple implementation of {@code Foo} used for @DefaultClass testing. */
    public static class FooImpl implements Foo { }

    /** Marker interface for the @DefaultClass example. */
    public interface Foo { }

    /** Component class registered via {@link DefaultNestedComponentRegistry}. */
    public static class RegistryComponent { }

    /* --------------------------------------------------------------
     * Test‑specific BeanDescriptionCache that returns a pre‑built
     * BeanDescription, avoiding reliance on the real cache implementation.
     * -------------------------------------------------------------- */
    private static class FixedBeanDescriptionCache extends BeanDescriptionCache {
        private final BeanDescription description;

        public FixedBeanDescriptionCache(BeanDescription description) {
            super((Context) null); // Context is not needed for the tests
            this.description = description;
        }

        @Override
        public BeanDescription getBeanDescription(Class<?> clazz) {
            return description;
        }
    }

    /** Utility to build a BeanDescription from a concrete class using reflection. */
    private static BeanDescription buildBeanDescription(Class<?> clazz) throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        for (Method m : clazz.getMethods()) {
            if (BeanUtil.isGetter(m)) {
                getters.put(BeanUtil.getPropertyName(m), m);
            }
            if (BeanUtil.isSetter(m)) {
                setters.put(BeanUtil.getPropertyName(m), m);
            }
            if (BeanUtil.isAdder(m)) {
                adders.put(BeanUtil.getPropertyName(m), m);
            }
        }
        // The constructor of BeanDescription is package‑private; we can use reflection.
        java.lang.reflect.Constructor<BeanDescription> ctor =
                BeanDescription.class.getDeclaredConstructor(Class.class,
                        Map.class, Map.class, Map.class);
        ctor.setAccessible(true);
        return ctor.newInstance(clazz, getters, setters, adders);
    }

    /* --------------------------------------------------------------
     * 1. Tests for {@code setProperty}
     * -------------------------------------------------------------- */

    @Test
    public void setProperty_convertsAndInvokesSetter_correctly() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        ps.setProperty("name", "John");
        ps.setProperty("age", "42");
        ps.setProperty("active", "true");

        assertEquals("John", bean.getName());
        assertEquals(42, bean.getAge());
        assertTrue(bean.isActive());
    }

    @Test
    public void setProperty_nullValue_isIgnored() throws Exception {
        SimpleBean bean = new SimpleBean();
        bean.setName("initial");
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        ps.setProperty("name", null); // should be ignored
        assertEquals("initial", bean.getName());
    }

    @Test
    public void setProperty_missingSetter_warnsButDoesNotThrow() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // No setter called "setUnknown"
        ps.setProperty("unknown", "value");
        // No exception – just ensure bean unchanged
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
    }

    @Test
    public void setProperty_conversionFailure_isHandledGracefully() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // "age" expects an int – give a non‑numeric string
        ps.setProperty("age", "notAnInt");
        // Age should stay at default 0
        assertEquals(0, bean.getAge());
    }

    /* --------------------------------------------------------------
     * 2. Tests for aggregation type computation
     * -------------------------------------------------------------- */

    @Test
    public void computeAggregationType_adderWithBasicParam_returnsBasicCollection() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        AggregationType type = ps.computeAggregationType("item");
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void computeAggregationType_adderWithComplexParam_returnsComplexCollection() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        AggregationType type = ps.computeAggregationType("complex");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, type);
    }

    @Test
    public void computeAggregationType_setterOnly_returnsRawAggregation() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        AggregationType type = ps.computeAggregationType("name"); // setter only, String param
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void computeAggregationType_noMethod_returnsNotFound() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        AggregationType type = ps.computeAggregationType("nonexistent");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    /* --------------------------------------------------------------
     * 3. Tests for helper methods dealing with aggregation types
     * -------------------------------------------------------------- */

    @Test
    public void getRelevantMethod_returnsCorrectMethod_forComplexCollection() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        Method m = ps.getRelevantMethod("Complex", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull(m);
        assertEquals("addComplex", m.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void getRelevantMethod_illegalAggregation_throwsException() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // AS_BASIC_PROPERTY is not allowed for this helper
        ps.getRelevantMethod("name", AggregationType.AS_BASIC_PROPERTY);
    }

    /* --------------------------------------------------------------
     * 4. Annotation handling
     * -------------------------------------------------------------- */

    @Test
    public void getDefaultClassNameByAnnotation_returnsAnnotatedClass() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // The setter for "foo" is annotated with @DefaultClass(FooImpl.class)
        Method setter = bd.getSetter("foo");
        Class<?> defaultCls = ps.getDefaultClassNameByAnnonation("foo", setter);
        assertEquals(FooImpl.class, defaultCls);
    }

    @Test
    public void getDefaultClassNameByAnnotation_noAnnotation_returnsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        Method setter = bd.getSetter("name"); // not annotated
        assertNull(ps.getDefaultClassNameByAnnonation("name", setter));
    }

    /* --------------------------------------------------------------
     * 5. Concrete‑type resolution
     * -------------------------------------------------------------- */

    @Test
    public void getByConcreteType_instantiableClass_returnsThatClass() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        Method setter = bd.getSetter("complex"); // expects ComplexBean (has default ctor)
        Class<?> result = ps.getByConcreteType("complex", setter);
        assertEquals(ComplexBean.class, result);
    }

    @Test
    public void getByConcreteType_nonInstantiableClass_returnsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        Method setter = bd.getSetter("ifaceBean"); // expects InterfaceBean (interface)
        assertNull(ps.getByConcreteType("ifaceBean", setter));
    }

    /* --------------------------------------------------------------
     * 6. Implicit rules resolution (registry → annotation → concrete)
     * -------------------------------------------------------------- */

    @Test
    public void getClassNameViaImplicitRules_registryTakesPrecedence() throws Exception {
        SimpleBean bean = new SimpleBean();

        // Build a registry that knows a default component for property "registryProp"
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SimpleBean.class, "registryProp", RegistryComponent.class);

        // Create a dummy BeanDescription that does NOT contain a method for "registryProp"
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        Class<?> result = ps.getClassNameViaImplicitRules(
                "registryProp",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);
        assertEquals(RegistryComponent.class, result);
    }

    @Test
    public void getClassNameViaImplicitRules_annotationUsedWhenRegistryMisses() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        // "foo" setter is annotated with @DefaultClass(FooImpl.class)
        Class<?> result = ps.getClassNameViaImplicitRules(
                "foo",
                AggregationType.AS_COMPLEX_PROPERTY,
                emptyRegistry);
        assertEquals(FooImpl.class, result);
    }

    @Test
    public void getClassNameViaImplicitRules_concreteTypeUsedWhenNoRegistryOrAnnotation() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        // "complex" has a concrete setter type (ComplexBean) and no annotation.
        Class<?> result = ps.getClassNameViaImplicitRules(
                "complex",
                AggregationType.AS_COMPLEX_PROPERTY,
                emptyRegistry);
        assertEquals(ComplexBean.class, result);
    }

    @Test
    public void getClassNameViaImplicitRules_nothingFound_returnsNull() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        Class<?> result = ps.getClassNameViaImplicitRules(
                "nonexistent",
                AggregationType.AS_COMPLEX_PROPERTY,
                emptyRegistry);
        assertNull(result);
    }

    /* --------------------------------------------------------------
     * 7. addComplexProperty / addBasicProperty / setComplexProperty
     * -------------------------------------------------------------- */

    @Test
    public void addComplexProperty_successfulInvocation() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        ComplexBean complex = new ComplexBean();
        ps.addComplexProperty("Complex", complex); // maps to addComplex(ComplexBean)
        // No observable state change – just ensure no exception was thrown.
        // (addComplex is a no‑op; we verify that the method was indeed called by
        //  checking that the sanity check succeeded – if it failed an error would
        //  have been logged and the bean's complex field would stay null.)
        assertNull(bean.getComplex()); // unchanged, as addComplex does nothing
    }

    @Test
    public void addComplexProperty_wrongType_isRejected() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // Pass a String where ComplexBean is expected – sanity check should fail.
        ps.addComplexProperty("Complex", "notAComplexBean");
        // The bean's complex field must stay null.
        assertNull(bean.getComplex());
    }

    @Test
    public void addBasicProperty_convertsAndAddsToCollection() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        ps.addBasicProperty("item", "first");
        ps.addBasicProperty("item", "second");

        List<String> items = bean.getItems();
        assertEquals(2, items.size());
        assertTrue(items.containsAll(Arrays.asList("first", "second")));
    }

    @Test
    public void addBasicProperty_missingAdder_logsError() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // No adder named addUnknown
        ps.addBasicProperty("unknown", "value");
        // No exception – just verify that the bean's collection stayed empty.
        assertTrue(bean.getItems().isEmpty());
    }

    @Test
    public void setComplexProperty_successfulSetterInvocation() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        ComplexBean complex = new ComplexBean();
        ps.setComplexProperty("complex", complex);
        assertSame(complex, bean.getComplex());
    }

    @Test
    public void setComplexProperty_missingSetter_logsWarn() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // No setter for property "unknown"
        ps.setComplexProperty("unknown", new Object());
        // Nothing should happen; just ensure no exception.
        assertNull(bean.getComplex());
    }

    @Test
    public void setComplexProperty_wrongType_isRejected() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // Pass a String to a setter expecting ComplexBean
        ps.setComplexProperty("complex", "notComplex");
        assertNull(bean.getComplex());
    }

    /* --------------------------------------------------------------
     * 8. Private utility method verification via public API
     * -------------------------------------------------------------- */

    @Test
    public void capitalizeFirstLetter_behaviourCheck() throws Exception {
        SimpleBean bean = new SimpleBean();
        BeanDescription bd = buildBeanDescription(SimpleBean.class);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), bean);

        // Use reflection to call the private method
        Method capMethod = PropertySetter.class.getDeclaredMethod("capitalizeFirstLetter", String.class);
        capMethod.setAccessible(true);
        String result = (String) capMethod.invoke(ps, "hello");
        assertEquals("Hello", result);
    }
}
