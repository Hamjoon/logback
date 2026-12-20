package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetterTest {

    /* --------------------------------------------------------------------- */
    /* Helper bean classes used throughout the test suite                     */
    /* --------------------------------------------------------------------- */

    public static class SimpleBean {
        private String name;
        private int count;
        private final List<String> items = new ArrayList<>();
        private final List<CustomComponent> components = new ArrayList<>();
        private CustomComponent component;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public void addItem(String item) {
            items.add(item);
        }

        public List<String> getItems() {
            return items;
        }

        @DefaultClass(CustomComponent.class)
        public void addComponent(CustomComponent c) {
            components.add(c);
        }

        public List<CustomComponent> getComponents() {
            return components;
        }

        public void setComponent(CustomComponent c) {
            this.component = c;
        }

        public CustomComponent getComponent() {
            return component;
        }

        public void addList(java.util.List<String> list) {
            // deliberately left empty – used only to test non‑instantiable param type
        }
    }

    public static class CustomComponent {
        private final String id;

        public CustomComponent() {
            this.id = "default";
        }

        public CustomComponent(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    /* --------------------------------------------------------------------- */
    /* A thin wrapper around PropertySetter that records warnings/errors      */
    /* --------------------------------------------------------------------- */

    private static class TestablePropertySetter extends PropertySetter {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        public TestablePropertySetter(BeanDescriptionCache cache, Object obj) {
            super(cache, obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " | " + ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " | " + ex);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Factory method to build a ready‑to‑use PropertySetter instance          */
    /* --------------------------------------------------------------------- */

    private TestablePropertySetter createSetter(Object bean) {
        BeanDescriptionCache cache = new BeanDescriptionCache(null);
        return new TestablePropertySetter(cache, bean);
    }

    /* --------------------------------------------------------------------- */
    /* 1. setProperty – happy path, unknown property and null value           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetPropertyHappyPath() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("name", "John");
        assertEquals("John", bean.getName());

        ps.setProperty("count", "42");
        assertEquals(42, bean.getCount());
    }

    @Test
    public void testSetPropertyUnknownProperty() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("nonexistent", "value");
        assertTrue(ps.warnings.stream().anyMatch(m -> m.contains("No setter for property [nonexistent]")));
    }

    @Test
    public void testSetPropertyNullValueIsIgnored() {
        SimpleBean bean = new SimpleBean();
        bean.setName("initial");
        TestablePropertySetter ps = createSetter(bean);

        ps.setProperty("name", null);
        assertEquals("initial", bean.getName()); // unchanged
    }

    /* --------------------------------------------------------------------- */
    /* 2. computeAggregationType – various combinations                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeAggregationTypeAdderBasic() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        AggregationType type = ps.computeAggregationType("item");
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeAdderComplex() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        AggregationType type = ps.computeAggregationType("component");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, type);
    }

    @Test
    public void testComputeAggregationTypeSetterBasic() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        AggregationType type = ps.computeAggregationType("count");
        assertEquals(AggregationType.AS_BASIC_PROPERTY, type);
    }

    @Test
    public void testComputeAggregationTypeNotFound() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        AggregationType type = ps.computeAggregationType("unknown");
        assertEquals(AggregationType.NOT_FOUND, type);
    }

    /* --------------------------------------------------------------------- */
    /* 3. addComplexProperty – success and failure paths                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddComplexPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        CustomComponent cc = new CustomComponent("c1");

        ps.addComplexProperty("Component", cc);
        assertEquals(1, bean.getComponents().size());
        assertSame(cc, bean.getComponents().get(0));
    }

    @Test
    public void testAddComplexPropertyNoAdder() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addComplexProperty("Missing", new CustomComponent());
        assertTrue(ps.errors.stream().anyMatch(m -> m.contains("Could not find method [addMissing]")));
    }

    /* --------------------------------------------------------------------- */
    /* 4. addBasicProperty – success and error handling                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddBasicPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addBasicProperty("item", "hello");
        assertEquals(1, bean.getItems().size());
        assertEquals("hello", bean.getItems().get(0));
    }

    @Test
    public void testAddBasicPropertyNoAdder() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.addBasicProperty("missing", "value");
        assertTrue(ps.errors.stream().anyMatch(m -> m.contains("No adder for property [Missing]")));
    }

    @Test
    public void testAddBasicPropertyConversionFailure() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        // ‘count’ setter expects an int – using addBasicProperty (adder) will fail conversion
        ps.addBasicProperty("count", "notAnInt");
        assertTrue(ps.errors.stream().anyMatch(m -> m.contains("Conversion to type")));
    }

    /* --------------------------------------------------------------------- */
    /* 5. setComplexProperty – success and missing setter                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetComplexPropertySuccess() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        CustomComponent cc = new CustomComponent("c2");

        ps.setComplexProperty("component", cc);
        assertSame(cc, bean.getComponent());
    }

    @Test
    public void testSetComplexPropertyMissingSetter() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        ps.setComplexProperty("missing", new CustomComponent());
        assertTrue(ps.warnings.stream().anyMatch(m -> m.contains("Not setter method for property [missing]")));
    }

    /* --------------------------------------------------------------------- */
    /* 6. getRelevantMethod – both aggregation kinds                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetRelevantMethodForAdder() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        Method m = ps.getRelevantMethod("Component", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
        assertNotNull(m);
        assertEquals("addComponent", m.getName());
    }

    @Test
    public void testGetRelevantMethodForSetter() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        Method m = ps.getRelevantMethod("component", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(m);
        assertEquals("setComponent", m.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetRelevantMethodIllegalAggregation() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        ps.getRelevantMethod("any", AggregationType.AS_BASIC_PROPERTY);
    }

    /* --------------------------------------------------------------------- */
    /* 7. Annotation handling – @DefaultClass on adder method                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAnnotationAndDefaultClass() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        Method adder = ps.findAdderMethod("Component"); // "Component" -> lowerCamel "component"
        assertNotNull(adder);
        DefaultClass ann = ps.getAnnotation("Component", DefaultClass.class, adder);
        assertNotNull(ann);
        assertEquals(CustomComponent.class, ann.value());

        Class<?> byAnno = ps.getDefaultClassNameByAnnonation("Component", adder);
        assertEquals(CustomComponent.class, byAnno);
    }

    /* --------------------------------------------------------------------- */
    /* 8. getByConcreteType – instantiable vs non‑instantiable               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetByConcreteTypeInstantiable() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        Method setter = ps.findSetterMethod("name");
        Class<?> result = ps.getByConcreteType("name", setter);
        assertEquals(String.class, result);
    }

    @Test
    public void testGetByConcreteTypeNotInstantiable() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        // addList(List<String>) – parameter type is java.util.List (interface)
        Method adder = ps.findAdderMethod("list");
        assertNotNull(adder);
        Class<?> result = ps.getByConcreteType("list", adder);
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    /* 9. getClassNameViaImplicitRules – registry, annotation, concrete     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetClassNameViaImplicitRulesFromRegistry() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);

        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SimpleBean.class, "item", String.class);

        Class<?> result = ps.getClassNameViaImplicitRules("item",
                AggregationType.AS_BASIC_PROPERTY_COLLECTION, registry);
        assertEquals(String.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFromAnnotation() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        DefaultNestedComponentRegistry emptyReg = new DefaultNestedComponentRegistry();

        Class<?> result = ps.getClassNameViaImplicitRules("Component",
                AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, emptyReg);
        assertEquals(CustomComponent.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesFromConcreteType() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        DefaultNestedComponentRegistry emptyReg = new DefaultNestedComponentRegistry();

        Class<?> result = ps.getClassNameViaImplicitRules("name",
                AggregationType.AS_COMPLEX_PROPERTY, emptyReg);
        // name setter expects String, which is instantiable
        assertEquals(String.class, result);
    }

    @Test
    public void testGetClassNameViaImplicitRulesNotFound() {
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter ps = createSetter(bean);
        DefaultNestedComponentRegistry emptyReg = new DefaultNestedComponentRegistry();

        Class<?> result = ps.getClassNameViaImplicitRules("unknown",
                AggregationType.AS_BASIC_PROPERTY, emptyReg);
        assertNull(result);
    }
}
