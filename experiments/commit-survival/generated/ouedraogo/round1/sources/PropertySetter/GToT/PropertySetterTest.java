package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /* --------------------------------------------------------------------- */
    /*  Helper bean classes used throughout the test suite                     */
    /* --------------------------------------------------------------------- */

    public static class MyComponent {
        // simple POJO used for complex‑property tests
        private String id = "default";

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }

    public static class Instantiable {
        // class with a public no‑arg constructor – used for “instantiable” checks
    }

    public static class NoDefaultConstructor {
        public NoDefaultConstructor(String ignored) {
        }
    }

    public static class TestBean {

        private String name;
        private int age;
        private boolean male;
        private final List<String> items = new ArrayList<>();
        private final List<MyComponent> comps = new ArrayList<>();
        private MyComponent comp;
        private Instantiable inst;

        /* ----- simple properties ------------------------------------------------ */

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public int getAge() {
            return age;
        }

        public void setMale(boolean male) {
            this.male = male;
        }

        public boolean isMale() {
            return male;
        }

        /* ----- collection (basic) adder --------------------------------------- */

        public void addItem(String item) {
            this.items.add(item);
        }

        public List<String> getItems() {
            return items;
        }

        /* ----- collection (complex) adder -------------------------------------- */

        public void addComp(MyComponent comp) {
            this.comps.add(comp);
        }

        public List<MyComponent> getComps() {
            return comps;
        }

        /* ----- complex property (setter) --------------------------------------- */

        @DefaultClass(MyComponent.class)
        public void setComp(MyComponent comp) {
            this.comp = comp;
        }

        public MyComponent getComp() {
            return comp;
        }

        /* ----- another complex property (setter) – used for concrete‑type test */

        public void setInst(Instantiable inst) {
            this.inst = inst;
        }

        public Instantiable getInst() {
            return inst;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  A tiny concrete BeanDescriptionCache that always returns the same     */
    /*  BeanDescription for the TestBean class.                              */
    /* --------------------------------------------------------------------- */
    private static class FixedBeanDescriptionCache extends BeanDescriptionCache {
        private final BeanDescription beanDescription;

        FixedBeanDescriptionCache(BeanDescription beanDescription) {
            super(null); // Context is not needed for these tests
            this.beanDescription = beanDescription;
        }

        @Override
        public BeanDescription getBeanDescription(Class<?> clazz) {
            return beanDescription;
        }
    }

    private PropertySetter setter;
    private TestBean bean;

    @Before
    public void setUp() throws Exception {
        bean = new TestBean();

        // build the three maps required by BeanDescription
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        for (Method m : TestBean.class.getMethods()) {
            if (m.getName().startsWith("get") && m.getParameterCount() == 0) {
                String prop = BeanUtil.toLowerCamelCase(m.getName().substring(3));
                getters.put(prop, m);
            } else if (m.getName().startsWith("is") && m.getParameterCount() == 0) {
                String prop = BeanUtil.toLowerCamelCase(m.getName().substring(2));
                getters.put(prop, m);
            } else if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                String prop = BeanUtil.toLowerCamelCase(m.getName().substring(3));
                setters.put(prop, m);
            } else if (m.getName().startsWith("add") && m.getParameterCount() == 1) {
                String prop = BeanUtil.toLowerCamelCase(m.getName().substring(3));
                adders.put(prop, m);
            }
        }

        BeanDescription beanDesc = new BeanDescription(TestBean.class, getters, setters, adders);
        BeanDescriptionCache cache = new FixedBeanDescriptionCache(beanDesc);
        setter = new PropertySetter(cache, bean);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Basic setProperty tests (String, int, boolean)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetPropertyString() {
        setter.setProperty("name", "John Doe");
        assertEquals("John Doe", bean.getName());
    }

    @Test
    public void testSetPropertyIntConversion() {
        setter.setProperty("age", "42");
        assertEquals(42, bean.getAge());
    }

    @Test
    public void testSetPropertyBooleanConversion() {
        setter.setProperty("male", "true");
        assertTrue(bean.isMale());
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        // should not throw and should leave the bean untouched
        setter.setProperty("name", null);
        assertNull(bean.getName());
    }

    @Test
    public void testSetPropertyWithMissingSetterDoesNotThrow() {
        // “unknown” has no corresponding setter – we just verify that no exception bubbles up
        setter.setProperty("unknown", "value");
        // bean state unchanged
        assertNull(bean.getName());
        assertEquals(0, bean.getAge());
    }

    @Test
    public void testSetPropertyInvalidIntConversionIsHandledGracefully() {
        // “abc” cannot be converted to int – the property must stay at its default value (0)
        setter.setProperty("age", "abc");
        assertEquals(0, bean.getAge());
    }

    /* --------------------------------------------------------------------- */
    /*  2. computeAggregationType tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeAggregationTypeForBasicAdder() {
        // “item” has an adder that takes a String → basic‑property collection
        AggregationType type = setter.computeAggregationType("item");
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeForBasicSetter() {
        // “name” has a setter that takes a String → basic‑property
        AggregationType type = setter.computeAggregationType("name");
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationTypeForComplexSetter() {
        // “comp” has a setter that takes MyComponent (complex) → complex‑property
        AggregationType type = setter.computeAggregationType("comp");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationTypeWhenNothingFound() {
        AggregationType type = setter.computeAggregationType("nonexistent");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    /* --------------------------------------------------------------------- */
    /*  3. getRelevantMethod & getAnnotation tests                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRelevantMethodForComplexPropertyCollection() throws Exception {
        Method m = setter.getRelevantMethod("Comp", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull(m);
        assertEquals("addComp", m.getName());
    }

    @Test
    public void testGetRelevantMethodForComplexProperty() throws Exception {
        Method m = setter.getRelevantMethod("comp", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(m);
        assertEquals("setComp", m.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetRelevantMethodWithInvalidAggregationTypeThrows() {
        setter.getRelevantMethod("comp", AggregationType.AS_BASIC_PROPERTY);
    }

    @Test
    public void testGetAnnotationReturnsDefaultClassAnnotation() throws Exception {
        Method setterMethod = TestBean.class.getMethod("setComp", MyComponent.class);
        Class<?> annotationValue = setter.getDefaultClassNameByAnnonation("comp", setterMethod);
        assertEquals(MyComponent.class, annotationValue);
    }

    @Test
    public void testGetAnnotationWhenNotPresentReturnsNull() throws Exception {
        Method m = TestBean.class.getMethod("setName", String.class);
        Class<?> result = setter.getDefaultClassNameByAnnonation("name", m);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /*  4. getByConcreteType (instantiable / non‑instantiable)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetByConcreteTypeWithInstantiableClass() throws Exception {
        Method m = TestBean.class.getMethod("setInst", Instantiable.class);
        Class<?> result = setter.getByConcreteType("inst", m);
        assertEquals(Instantiable.class, result);
    }

    @Test
    public void testGetByConcreteTypeWithNonInstantiableClassReturnsNull() throws Exception {
        // create a setter that takes NoDefaultConstructor (no public no‑arg ctor)
        Method m = TestBean.class.getMethod("setComp", MyComponent.class); // reuse setComp – but we need a method that takes the non‑instantiable type.
        // Instead we create a synthetic method via reflection on a helper class.
        class Helper {
            public void setBad(NoDefaultConstructor obj) {}
        }
        Method badMethod = Helper.class.getMethod("setBad", NoDefaultConstructor.class);
        Class<?> result = setter.getByConcreteType("bad", badMethod);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /*  5. addBasicProperty tests (successful and conversion failure)        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddBasicPropertySuccess() {
        setter.addBasicProperty("item", "alpha");
        assertEquals(Collections.singletonList("alpha"), bean.getItems());
    }

    @Test
    public void testAddBasicPropertyWithConversionFailureDoesNotAdd() throws Exception {
        // create an adder that expects Integer and pass a non‑numeric String
        class Helper {
            private final List<Integer> ints = new ArrayList<>();

            public void addNumber(Integer i) {
                ints.add(i);
            }

            public List<Integer> getInts() {
                return ints;
            }
        }
        Helper helper = new Helper();

        // Build a BeanDescription that knows about the new adder
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();

        Method addNumber = Helper.class.getMethod("addNumber", Integer.class);
        adders.put("number", addNumber);

        BeanDescription bd = new BeanDescription(Helper.class, getters, setters, adders);
        PropertySetter ps = new PropertySetter(new FixedBeanDescriptionCache(bd), helper);

        // conversion of “notANumber” to Integer will fail; the method should swallow the error
        ps.addBasicProperty("number", "notANumber");
        assertTrue(helper.getInts().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  6. addComplexProperty and setComplexProperty tests                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddComplexPropertySuccess() {
        MyComponent comp = new MyComponent();
        setter.addComplexProperty("Comp", comp);
        assertEquals(1, bean.getComps().size());
        assertSame(comp, bean.getComps().get(0));
    }

    @Test
    public void testSetComplexPropertySuccess() {
        MyComponent comp = new MyComponent();
        setter.setComplexProperty("comp", comp);
        assertSame(comp, bean.getComp());
    }

    @Test
    public void testSetComplexPropertyWhenSetterMissingDoesNotThrow() {
        // “unknown” has no setter – we only verify that no exception propagates
        setter.setComplexProperty("unknown", new MyComponent());
    }

    /* --------------------------------------------------------------------- */
    /*  7. getClassNameViaImplicitRules tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassNameViaImplicitRulesUsesRegistryFirst() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(TestBean.class, "comp", NoDefaultConstructor.class); // registry claims this is the default type

        Class<?> result = setter.getClassNameViaImplicitRules("comp",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);
        assertEquals(NoDefaultConstructor.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFallsBackToAnnotation() {
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        Class<?> result = setter.getClassNameViaImplicitRules("comp",
                AggregationType.AS_COMPLEX_PROPERTY,
                emptyRegistry);
        // The setter for “comp” is annotated with @DefaultClass(MyComponent.class)
        assertEquals(MyComponent.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFallsBackToConcreteType() {
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        Class<?> result = setter.getClassNameViaImplicitRules("inst",
                AggregationType.AS_COMPLEX_PROPERTY,
                emptyRegistry);
        // “inst” setter takes Instantiable which has a public no‑arg ctor
        assertEquals(Instantiable.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesReturnsNullWhenAllStrategiesFail() {
        DefaultNestedComponentRegistry emptyRegistry = new DefaultNestedComponentRegistry();

        // “name” is a basic‑property (String) – not a complex type, so all look‑ups return null
        Class<?> result = setter.getClassNameViaImplicitRules("name",
                AggregationType.AS_BASIC_PROPERTY,
                emptyRegistry);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /*  8. Private helper verification (getParameterClassForMethod)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetParameterClassForMethodReturnsCorrectType() throws Exception {
        Method setAge = TestBean.class.getMethod("setAge", int.class);
        // Use reflection to access the private method
        Method privateHelper = PropertySetter.class.getDeclaredMethod("getParameterClassForMethod", Method.class);
        privateHelper.setAccessible(true);
        Class<?> paramClass = (Class<?>) privateHelper.invoke(setter, setAge);
        assertEquals(int.class, paramClass);
    }

    @Test
    public void testGetParameterClassForMethodReturnsNullWhenMethodHasNoParams() throws Exception {
        Method getName = TestBean.class.getMethod("getName");
        Method privateHelper = PropertySetter.class.getDeclaredMethod("getParameterClassForMethod", Method.class);
        privateHelper.setAccessible(true);
        Class<?> paramClass = (Class<?>) privateHelper.invoke(setter, getName);
        assertNull(paramClass);
    }
}
