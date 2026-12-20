package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal, valid PropertySetter instance.
     */
    private PropertySetter createPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The target object can be any plain Java object; we use a simple Object instance.
        return new PropertySetter(cache, new Object());
    }

    // -------------------------------------------------------------------------
    //  List of public methods (including inherited ones) to be tested
    // -------------------------------------------------------------------------
    // 1. ImplicitModelDataForComplexProperty(PropertySetter parentBean,
    //                                        AggregationType aggregationType,
    //                                        String propertyName)
    // 2. Object getNestedComplexProperty()
    // 3. void setNestedComplexProperty(Object nestedComplexProperty)
    // 4. AggregationType getAggregationType()      // inherited from ImplicitModelData
    // 5. String propertyName                       // inherited public field
    // 6. PropertySetter parentBean                 // inherited public field

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorInitializesFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType agg = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProperty";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, agg, propName);

        // verify inherited fields
        assertSame("parentBean should be stored unchanged", parent, data.parentBean);
        assertEquals("aggregationType should be stored unchanged", agg, data.aggregationType);
        assertEquals("propertyName should be stored unchanged", propName, data.propertyName);

        // verify nestedComplexProperty starts as null
        assertNull("nestedComplexProperty should be null after construction", data.getNestedComplexProperty());
    }

    @Test
    public void testSetAndGetNestedComplexProperty() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // set a simple String
        String value = "testValue";
        data.setNestedComplexProperty(value);
        assertSame("Getter should return the exact object set via setter", value, data.getNestedComplexProperty());

        // set a different object (e.g., an Integer) and verify it replaces the previous one
        Integer anotherValue = 42;
        data.setNestedComplexProperty(anotherValue);
        assertSame("Getter should return the most recently set object", anotherValue, data.getNestedComplexProperty());
    }

    @Test
    public void testSetNestedComplexPropertyToNull() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // initially non‑null value
        data.setNestedComplexProperty("nonNull");
        assertNotNull(data.getNestedComplexProperty());

        // now set to null
        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after setter is called with null", data.getNestedComplexProperty());
    }

    @Test
    public void testGetAggregationTypeInherited() {
        AggregationType expected = AggregationType.AS_BASIC_PROPERTY_COLLECTION;
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        expected,
                        "someProp");

        assertEquals("Inherited getAggregationType() must return the value passed to the constructor",
                expected, data.getAggregationType());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case / robustness tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorWithNullParentBean() {
        // Passing null for parentBean should be allowed (no NPE in the constructor)
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(null,
                        AggregationType.NOT_FOUND,
                        "nullParent");

        assertNull("parentBean field should be null when constructor receives null", data.parentBean);
        assertEquals(AggregationType.NOT_FOUND, data.aggregationType);
        assertEquals("nullParent", data.propertyName);
    }

    @Test
    public void testConstructorWithEmptyPropertyName() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent,
                        AggregationType.AS_BASIC_PROPERTY,
                        "");

        assertEquals("Empty string propertyName should be stored unchanged", "", data.propertyName);
    }

    @Test
    public void testMultipleInstancesMaintainIndependentState() {
        ImplicitModelDataForComplexProperty data1 =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "first");

        ImplicitModelDataForComplexProperty data2 =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "second");

        String val1 = "value1";
        String val2 = "value2";

        data1.setNestedComplexProperty(val1);
        data2.setNestedComplexProperty(val2);

        assertSame("Instance 1 should retain its own value", val1, data1.getNestedComplexProperty());
        assertSame("Instance 2 should retain its own value", val2, data2.getNestedComplexProperty());
    }

    @Test
    public void testSetNestedComplexPropertyWithComplexObject() {
        // Use a simple custom object to simulate a complex property
        class ComplexProp {
            final String name;
            ComplexProp(String name) { this.name = name; }
        }

        ComplexProp complex = new ComplexProp("complexName");
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "complexProp");

        data.setNestedComplexProperty(complex);
        assertThat("Getter should return the complex object set earlier",
                data.getNestedComplexProperty(), is(instanceOf(ComplexProp.class)));
        assertEquals("Complex object's internal state should be unchanged",
                "complexName", ((ComplexProp) data.getNestedComplexProperty()).name);
    }

    // -------------------------------------------------------------------------
    //  No exception‑throwing behaviour is defined in the class; however we
    //  verify that illegal arguments (nulls) do not cause unexpected crashes.
    // -------------------------------------------------------------------------

    @Test
    public void testSetNestedComplexPropertyWithNullAndThenNonNull() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // first set null – should be fine
        data.setNestedComplexProperty(null);
        assertNull(data.getNestedComplexProperty());

        // then set a valid object – should replace null without issue
        Object obj = new Object();
        data.setNestedComplexProperty(obj);
        assertSame(obj, data.getNestedComplexProperty());
    }
}
