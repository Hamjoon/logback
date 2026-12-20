package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal PropertySetter instance.
     */
    private PropertySetter createPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the actual library.
        // If the constructor required arguments, they would be supplied here.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The target bean can be any simple object; we use a plain Object instance.
        return new PropertySetter(cache, new Object());
    }

    // -----------------------------------------------------------------
    //  List of public methods (including inherited ones)
    // -----------------------------------------------------------------
    // 1. ImplicitModelDataForComplexProperty(PropertySetter parentBean,
    //    AggregationType aggregationType, String propertyName)
    // 2. Object getNestedComplexProperty()
    // 3. void setNestedComplexProperty(Object nestedComplexProperty)
    // 4. AggregationType getAggregationType()          // inherited from ImplicitModelData
    // -----------------------------------------------------------------

    // -----------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testConstructorInitialisesFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProperty";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, aggType, propName);

        // Verify that the fields inherited from ImplicitModelData are set correctly
        assertSame("parentBean should be stored unchanged", parent, data.parentBean);
        assertEquals("aggregationType should be stored unchanged", aggType, data.aggregationType);
        assertEquals("propertyName should be stored unchanged", propName, data.propertyName);
        // Verify that getAggregationType (inherited) returns the same enum
        assertEquals("getAggregationType should return the aggregation type passed to ctor",
                aggType, data.getAggregationType());
        // The nested complex property should be null initially
        assertNull("nestedComplexProperty should be null after construction",
                data.getNestedComplexProperty());
    }

    @Test
    public void testGetAndSetNestedComplexProperty() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        String complexObj = "complexValue";
        data.setNestedComplexProperty(complexObj);

        assertSame("Getter should return the same object that was set",
                complexObj, data.getNestedComplexProperty());
    }

    // -----------------------------------------------------------------
    //  Edge‑case / exceptional scenario tests
    // -----------------------------------------------------------------

    @Test
    public void testSetNestedComplexPropertyToNull() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // Initially set a non‑null value
        data.setNestedComplexProperty(new Object());
        assertNotNull(data.getNestedComplexProperty());

        // Now set to null and verify behaviour
        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after setter is called with null",
                data.getNestedComplexProperty());
    }

    @Test
    public void testConstructorWithNullParentBean() {
        // The class does not perform explicit null‑checks, so passing null should be allowed.
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "nullParent";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(null, aggType, propName);

        // Verify that the fields are still correctly assigned
        assertNull("parentBean should be null when passed as null", data.parentBean);
        assertEquals(aggType, data.aggregationType);
        assertEquals(propName, data.propertyName);
    }

    @Test
    public void testConstructorWithEmptyPropertyName() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String emptyName = "";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, aggType, emptyName);

        assertEquals("propertyName should retain the empty string supplied",
                emptyName, data.propertyName);
    }

    @Test
    public void testMultipleSetNestedComplexPropertyCalls() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        String first = "first";
        String second = "second";

        data.setNestedComplexProperty(first);
        assertSame(first, data.getNestedComplexProperty());

        data.setNestedComplexProperty(second);
        assertSame(second, data.getNestedComplexProperty());

        // Ensure the previous value is no longer referenced
        assertNotSame(first, data.getNestedComplexProperty());
    }
}
