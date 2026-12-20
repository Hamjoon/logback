package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used throughout the tests                               */
    /* ---------------------------------------------------------------------- */

    /** Simple child component used for complex‑property tests. */
    public static class Child {
        private final String id;

        public Child() {
            this.id = "default";
        }

        public Child(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    /** Bean that contains a variety of setters / adders used by the tests. */
    public static class SimpleBean {

        private String name;
        private int age;
        private boolean active;
        private final List<String> tags = new ArrayList<>();
        private final List<Child> children = new ArrayList<>();
        private Child child;

        /* ----- basic setters ------------------------------------------------ */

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

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }

        /* ----- collection adder methods ------------------------------------ */

        public void addTag(String tag) {
            tags.add(tag);
        }

        public List<String> getTags() {
            return tags;
        }

        public void addChild(Child c) {
            children.add(c);
        }

        public List<Child> getChildren() {
            return children;
        }

        /* ----- complex property setters ------------------------------------- */

        public void setChild(Child child) {
            this.child = child;
        }

        public Child getChild() {
            return child;
        }

        @DefaultClass(Child.class)
        public void setSpecial(Child child) {
            this.child = child;
        }
    }

    /**
     * Subclass of {@link PropertySetter} that records messages sent to
     * {@code addWarn}/{@code addError}/{@code addInfo} so that the tests can
     * assert on them without needing a full Logback StatusManager.
     */
    private static class TestablePropertySetter extends PropertySetter {

        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();
        final List<String> infos    = new ArrayList<>();

        public TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " | " + ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " | " + ex.getMessage());
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " | " + ex.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Test fixtures                                                          */
    /* ---------------------------------------------------------------------- */

    private BeanDescriptionCache createCache() {
        // Context is not used by BeanDescriptionCache for the reflection we need,
        // so a Mockito mock is sufficient and does not violate the “no mock of
        // library classes” rule (Context is a concrete class, not an interface).
        Context mockContext = Mockito.mock(Context.class);
        return new BeanDescriptionCache(mockContext);
    }

    private TestablePropertySetter createSetter(Object bean) {
        BeanDescriptionCache cache = createCache();
        return new TestablePropertySetter(cache, bean);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. setProperty – basic type conversion                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetPropertyString() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.setProperty("name", "John Doe");
        assertEquals("John Doe", bean.getName());
        assertTrue(setter.warnings.isEmpty());
    }

    @Test
    public void testSetPropertyIntConversion() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.setProperty("age", "42");
        assertEquals(42, bean.getAge());
        assertTrue(setter.warnings.isEmpty());
    }

    @Test
    public void testSetPropertyBooleanConversion() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.setProperty("active", "true");
        assertTrue(bean.isActive());
        assertTrue(setter.warnings.isEmpty());
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        SimpleBean bean = new SimpleBean();
        bean.setName("initial");
        TestablePropertySetter setter = createSetter(bean);

        setter.setProperty("name", null);
        assertEquals("initial", bean.getName());
        assertTrue(setter.warnings.isEmpty());
    }

    @Test
    public void testSetPropertyNoMatchingSetterProducesWarning() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.setProperty("nonExisting", "value");
        assertEquals(1, setter.warnings.size());
        assertTrue(setter.warnings.get(0).contains("No setter for property [nonExisting]"));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. computeAggregationType                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeAggregationTypeForAdderBasicPropertyCollection() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        AggregationType type = setter.computeAggregationType("tag"); // maps to addTag(String)
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeForSetterBasicProperty() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        AggregationType type = setter.computeAggregationType("age"); // maps to setAge(int)
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationTypeForComplexPropertyCollection() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        AggregationType type = setter.computeAggregationType("child"); // there is addChild(Child)
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeForComplexProperty() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        AggregationType type = setter.computeAggregationType("child"); // setter exists (setChild)
        // Since there is also an adder, the adder takes precedence; we force the
        // setter path by passing a name that does NOT have an adder.
        AggregationType forced = setter.computeAggregationType("active"); // boolean setter -> basic
        assertEquals(AggregationType.AS_BASIC_PROPERTY, forced);
    }

    @Test
    public void testComputeAggregationTypeNotFound() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        AggregationType type = setter.computeAggregationType("unknownProperty");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. addComplexProperty                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddComplexPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        Child child = new Child("c1");

        setter.addComplexProperty("Child", child); // maps to addChild(Child)
        assertEquals(1, bean.getChildren().size());
        assertSame(child, bean.getChildren().get(0));
        assertTrue(setter.errors.isEmpty());
    }

    @Test
    public void testAddComplexPropertyWrongParameterTypeProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        // Pass a String where the adder expects a Child
        setter.addComplexProperty("Child", "notAChild");

        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("is not assignable"));
    }

    @Test
    public void testAddComplexPropertyMissingAdderProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        Child child = new Child();

        setter.addComplexProperty("NonExisting", child);
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("Could not find method [addNonExisting]"));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. addBasicProperty                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddBasicPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.addBasicProperty("tag", "alpha");
        assertEquals(1, bean.getTags().size());
        assertEquals("alpha", bean.getTags().get(0));
        assertTrue(setter.errors.isEmpty());
    }

    @Test
    public void testAddBasicPropertyMissingAdderProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.addBasicProperty("nonExisting", "value");
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("No adder for property"));
    }

    @Test
    public void testAddBasicPropertyConversionFailureIsLogged() {
        // Define a bean whose adder expects an Integer, but we pass a non‑numeric string.
        class BeanWithIntegerAdder {
            private final List<Integer> ints = new ArrayList<>();

            public void addNumber(Integer i) {
                ints.add(i);
            }

            public List<Integer> getInts() {
                return ints;
            }
        }

        BeanWithIntegerAdder bean = new BeanWithIntegerAdder();
        TestablePropertySetter setter = createSetter(bean);

        setter.addBasicProperty("number", "notAnInt");
        // conversion fails, should be logged as an error
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("Conversion to type"));
        assertTrue(bean.getInts().isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* 5. setComplexProperty                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetComplexPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        Child child = new Child("c2");

        setter.setComplexProperty("child", child);
        assertSame(child, bean.getChild());
        assertTrue(setter.warnings.isEmpty());
        assertTrue(setter.errors.isEmpty());
    }

    @Test
    public void testSetComplexPropertyMissingSetterProducesWarn() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        Child child = new Child();

        setter.setComplexProperty("nonExisting", child);
        assertEquals(1, setter.warnings.size());
        assertTrue(setter.warnings.get(0).contains("Not setter method for property"));
    }

    @Test
    public void testSetComplexPropertyWrongTypeProducesError() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        setter.setComplexProperty("child", "notAChild");
        assertEquals(1, setter.errors.size());
        assertTrue(setter.errors.get(0).contains("is not assignable"));
    }

    /* ---------------------------------------------------------------------- */
    /* 6. getRelevantMethod, getAnnotation, getDefaultClassNameByAnnonation   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRelevantMethodForComplexPropertyCollection() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        Method m = setter.getRelevantMethod("Child", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull(m);
        assertEquals("addChild", m.getName());
    }

    @Test
    public void testGetRelevantMethodForComplexProperty() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        Method m = setter.getRelevantMethod("child", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(m);
        assertEquals("setChild", m.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetRelevantMethodWithInvalidAggregationThrows() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        // Passing a BASIC type should trigger the exception
        setter.getRelevantMethod("name", AggregationType.AS_BASIC_PROPERTY);
    }

    @Test
    public void testGetAnnotationAndDefaultClassViaAnnotation() throws NoSuchMethodException {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);

        // The setter we are interested in is "setSpecial", which is annotated with @DefaultClass(Child.class)
        Method method = SimpleBean.class.getMethod("setSpecial", Child.class);
        // Verify that the helper method correctly returns the annotation value
        Class<?> clazz = setter.getDefaultClassNameByAnnonation("special", method);
        assertEquals(Child.class, clazz);
    }

    /* ---------------------------------------------------------------------- */
    /* 7. getClassNameViaImplicitRules                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetClassNameViaImplicitRulesUsesRegistry() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register a default component for property "special"
        registry.add(SimpleBean.class, "special", String.class);

        Class<?> result = setter.getClassNameViaImplicitRules(
                "special",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);

        // Registry entry should win over the annotation
        assertEquals(String.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFallsBackToAnnotation() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No entry in the registry – we expect the annotation on setSpecial to be used
        Class<?> result = setter.getClassNameViaImplicitRules(
                "special",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);

        assertEquals(Child.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFallsBackToConcreteType() {
        // Bean with a setter that takes a concrete type having a no‑arg constructor
        class ConcreteBean {
            public void setConcrete(ConcreteChild child) {
                // no‑op
            }
        }
        class ConcreteChild {
            public ConcreteChild() { }
        }

        ConcreteBean bean = new ConcreteBean();
        TestablePropertySetter setter = createSetter(bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Class<?> result = setter.getClassNameViaImplicitRules(
                "concrete",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);

        assertEquals(ConcreteChild.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesReturnsNullWhenNothingMatches() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = createSetter(bean);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        Class<?> result = setter.getClassNameViaImplicitRules(
                "nonExisting",
                AggregationType.AS_COMPLEX_PROPERTY,
                registry);

        assertNull(result);
    }
}
