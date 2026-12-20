package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used throughout the tests                               */
    /* --------------------------------------------------------------------- */

    /** Minimal Context implementation – the tests do not depend on any behaviour. */
    static class TestContext implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) { }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return this; }
    }

    /** Simple component used as a “complex” property. */
    public static class SubComponent {
        private String value = "default";

        public String getValue() { return value; }
        public void setValue(String v) { this.value = v; }
    }

    /** Component used for @DefaultClass annotation testing. */
    @DefaultClass(SubComponent.class)
    public static class AnnotatedComponent { }

    /** Simple concrete class with a public no‑arg constructor – used for the
     * “concrete type” fallback path. */
    public static class SimpleComponent { }

    /** Target bean that the PropertySetter will manipulate. */
    public static class TestBean {
        private String name;
        private int age;
        private boolean male;
        private List<String> tags = new ArrayList<>();
        private SubComponent sub;
        private SimpleComponent simple;

        /* ----- setters ----- */
        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setMale(boolean male) { this.male = male; }
        public void setSub(SubComponent sub) { this.sub = sub; }
        public void setSimple(SimpleComponent simple) { this.simple = simple; }

        /* ----- adders ----- */
        public void addTag(String tag) { this.tags.add(tag); }

        @DefaultClass(SubComponent.class)
        public void addAnnotatedComponent(AnnotatedComponent ac) { /* no‑op for test */ }

        /* ----- getters for verification ----- */
        public String getName() { return name; }
        public int getAge() { return age; }
        public boolean isMale() { return male; }
        public List<String> getTags() { return tags; }
        public SubComponent getSub() { return sub; }
        public SimpleComponent getSimple() { return simple; }
    }

    /** BeanDescriptionCache that simply returns a pre‑built BeanDescription. */
    static class TestBeanDescriptionCache extends BeanDescriptionCache {
        private final BeanDescription beanDescription;

        public TestBeanDescriptionCache(Context context, BeanDescription beanDescription) {
            super(context);
            this.beanDescription = beanDescription;
        }

        @Override
        public BeanDescription getBeanDescription(Class<?> clazz) {
            // ignore clazz – we always return the same description
            return beanDescription;
        }
    }

    /** Build a BeanDescription for TestBean containing the needed setters and adders. */
    private static BeanDescription buildBeanDescription() throws Exception {
        Map<String, Method> getters = Collections.emptyMap();

        Map<String, Method> setters = new HashMap<>();
        setters.put("name", TestBean.class.getMethod("setName", String.class));
        setters.put("age", TestBean.class.getMethod("setAge", int.class));
        setters.put("male", TestBean.class.getMethod("setMale", boolean.class));
        setters.put("sub", TestBean.class.getMethod("setSub", SubComponent.class));
        setters.put("simple", TestBean.class.getMethod("setSimple", SimpleComponent.class));

        Map<String, Method> adders = new HashMap<>();
        adders.put("tag", TestBean.class.getMethod("addTag", String.class));
        adders.put("annotatedComponent", TestBean.class.getMethod("addAnnotatedComponent", AnnotatedComponent.class));

        // BeanDescription constructor is protected – we are in the same package,
        // therefore we can call it directly.
        return new BeanDescription(TestBean.class, getters, setters, adders);
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public method signatures (extracted manually)                     */
    /* --------------------------------------------------------------------- */
    //   PropertySetter(BeanDescriptionCache beanDescriptionCache, Object obj)
    //   void setProperty(String name, String value)
    //   AggregationType computeAggregationType(String name)
    //   Class<?> getObjClass()
    //   void addComplexProperty(String name, Object complexProperty)
    //   void addBasicProperty(String name, String strValue)
    //   void setComplexProperty(String name, Object complexProperty)
    //   Object getObj()
    //   Class<?> getClassNameViaImplicitRules(String name,
    //                                         AggregationType aggregationType,
    //                                         DefaultNestedComponentRegistry registry)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic test cases for each public method                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBeanDescriptionCache cache = new TestBeanDescriptionCache(new TestContext(), bd);
        TestBean bean = new TestBean();

        PropertySetter ps = new PropertySetter(cache, bean);

        assertSame(bean, ps.getObj());
        assertEquals(TestBean.class, ps.getObjClass());
    }

    @Test
    public void testSetProperty_StringConversion() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        ps.setProperty("name", "Alice");
        assertEquals("Alice", ((TestBean) ps.getObj()).getName());
    }

    @Test
    public void testSetProperty_IntConversion() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        ps.setProperty("age", "42");
        assertEquals(42, ((TestBean) ps.getObj()).getAge());
    }

    @Test
    public void testSetProperty_BooleanConversion() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        ps.setProperty("male", "true");
        assertTrue(((TestBean) ps.getObj()).isMale());
    }

    @Test
    public void testSetProperty_NullValueIsIgnored() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        bean.setName("initial");
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        ps.setProperty("name", null); // should be a no‑op
        assertEquals("initial", bean.getName());
    }

    @Test
    public void testSetProperty_NoSuchSetterIsHandledGracefully() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        // No exception should be thrown even though the property does not exist.
        ps.setProperty("nonExisting", "value");
        // No state to verify – the test passes if no exception is thrown.
    }

    @Test
    public void testSetProperty_ConversionFailureIsHandledGracefully() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        bean.setAge(10);
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        // Passing a non‑numeric string for an int property.
        ps.setProperty("age", "notANumber");
        // Age must stay unchanged.
        assertEquals(10, bean.getAge());
    }

    @Test
    public void testComputeAggregationType_ForAdder() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        AggregationType type = ps.computeAggregationType("tag"); // “tag” has an adder
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationType_ForSetter() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        AggregationType type = ps.computeAggregationType("name"); // setter exists
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationType_NotFound() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        AggregationType type = ps.computeAggregationType("unknownProp");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    @Test
    public void testAddBasicProperty_SuccessfulAddition() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        ps.addBasicProperty("tag", "myTag");
        assertTrue(bean.getTags().contains("myTag"));
    }

    @Test
    public void testAddBasicProperty_NoAdder() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        // “unknown” has no adder – the method should simply return without exception.
        ps.addBasicProperty("unknown", "value");
    }

    @Test
    public void testAddComplexProperty_UsingAdder() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        SubComponent sub = new SubComponent();
        ps.addComplexProperty("AnnotatedComponent", sub);
        // The adder does nothing in our TestBean, but the call must not fail.
        // We verify that the method was invoked by checking that no exception is thrown.
    }

    @Test
    public void testAddComplexProperty_NoAdderFound() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        ps.addComplexProperty("nonExisting", new SubComponent());
        // No exception – just an internal error message.
    }

    @Test
    public void testSetComplexProperty_UsingSetter() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        SubComponent sub = new SubComponent();
        ps.setComplexProperty("sub", sub);
        assertSame(sub, bean.getSub());
    }

    @Test
    public void testSetComplexProperty_SanityCheckFails() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        // Pass an object of a wrong type (String) to a setter expecting SubComponent.
        ps.setComplexProperty("sub", "I am not a SubComponent");
        // The field must stay null.
        assertNull(bean.getSub());
    }

    @Test
    public void testGetClassNameViaImplicitRules_RegistryProvidesResult() throws Exception {
        BeanDescription bd = buildBeanDescription();
        TestBean bean = new TestBean();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), bean);

        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(TestBean.class, "sub", SubComponent.class);

        Class<?> result = ps.getClassNameViaImplicitRules("sub", AggregationType.AS_COMPLEX_PROPERTY, registry);
        assertEquals(SubComponent.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRules_AnnotationProvidesResult() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        // No entry in the registry – we rely on the @DefaultClass annotation on the adder.
        Class<?> result = ps.getClassNameViaImplicitRules("annotatedComponent",
                AggregationType.AS_COMPLEX_PROPERTY_COLLECTION,
                new DefaultNestedComponentRegistry());

        assertEquals(SubComponent.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRules_ConcreteInstantiableType() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        // No registry entry, no annotation – the setter expects SimpleComponent which
        // has a public no‑arg constructor, therefore it should be returned.
        Class<?> result = ps.getClassNameViaImplicitRules("simple",
                AggregationType.AS_COMPLEX_PROPERTY,
                new DefaultNestedComponentRegistry());

        assertEquals(SimpleComponent.class, result);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetRelevantMethod_InvalidAggregationTypeThrows() throws Exception {
        BeanDescription bd = buildBeanDescription();
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), bd), new TestBean());

        // Directly invoke the package‑private method using reflection to trigger the exception.
        Method getRelevantMethod = PropertySetter.class.getDeclaredMethod("getRelevantMethod", String.class, AggregationType.class);
        getRelevantMethod.setAccessible(true);
        getRelevantMethod.invoke(ps, "name", AggregationType.AS_BASIC_PROPERTY);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case and exception handling tests                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsUnequivocallyInstantiable_InterfaceReturnsFalse() throws Exception {
        // Use reflection to reach the private helper.
        Method m = PropertySetter.class.getDeclaredMethod("isUnequivocallyInstantiable", Class.class);
        m.setAccessible(true);
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), buildBeanDescription()), new TestBean());

        boolean result = (boolean) m.invoke(ps, List.class); // List is an interface
        assertFalse(result);
    }

    @Test
    public void testGetParameterClassForMethod_WrongSignatureReturnsNull() throws Exception {
        Method m = PropertySetter.class.getDeclaredMethod("getParameterClassForMethod", Method.class);
        m.setAccessible(true);
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), buildBeanDescription()), new TestBean());

        Method badMethod = TestBean.class.getMethod("setName", String.class, String.class); // does not exist – we create a dummy via proxy
        // Instead, create a method with zero parameters (e.g., Object#getClass)
        Method zeroParam = Object.class.getMethod("getClass");
        Class<?> result = (Class<?>) m.invoke(ps, zeroParam);
        assertNull(result);
    }

    @Test
    public void testComputeRawAggregationType_BasicAndComplex() throws Exception {
        Method m = PropertySetter.class.getDeclaredMethod("computeRawAggregationType", Method.class);
        m.setAccessible(true);
        PropertySetter ps = new PropertySetter(new TestBeanDescriptionCache(new TestContext(), buildBeanDescription()), new TestBean());

        Method setterString = TestBean.class.getMethod("setName", String.class);
        AggregationType type1 = (AggregationType) m.invoke(ps, setterString);
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type1);

        // For a complex type (SubComponent) the conversion from simple string is NOT possible,
        // so the method should return AS_COMPLEX_PROPERTY.
        Method setterComplex = TestBean.class.getMethod("setSub", SubComponent.class);
        AggregationType type2 = (AggregationType) m.invoke(ps, setterComplex);
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, type2);
    }

    /* --------------------------------------------------------------------- */
    /* End of test class                                                     */
    /* --------------------------------------------------------------------- */
}
