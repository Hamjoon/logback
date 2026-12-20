package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal, functional PropertySetter instance.
     * The constructor of PropertySetter requires a BeanDescriptionCache and a target object.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache(); // assumes a public no‑arg constructor
        return new PropertySetter(cache, new Object());
    }

    // ------------------------------------------------------------------------
    //  1. List of public methods (including signatures) in ImplicitModelData
    // ------------------------------------------------------------------------
    // public ImplicitModelData(PropertySetter parentBean,
    //                         AggregationType aggregationType,
    //                         String propertyName)
    // public AggregationType getAggregationType()
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    //  2. Basic test cases for normal usage
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorInitializesAllFieldsCorrectly() {
        PropertySetter setter = createPropertySetter();
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(setter, type, propName);

        // Verify that the public fields hold the values passed to the constructor
        assertSame("parentBean should be the same instance passed to the constructor",
                setter, data.parentBean);
        assertSame("aggregationType should be the same enum constant passed to the constructor",
                type, data.aggregationType);
        assertEquals("propertyName should be the same string passed to the constructor",
                propName, data.propertyName);

        // The mutable flag should start as false
        assertFalse("inError flag must be false after construction", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsExactValue() {
        PropertySetter setter = createPropertySetter();
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY;
        ImplicitModelData data = new ImplicitModelData(setter, expected, "prop");

        AggregationType actual = data.getAggregationType();

        assertSame("getAggregationType() must return the same enum instance supplied to the constructor",
                expected, actual);
    }

    // ------------------------------------------------------------------------
    //  3. Edge‑case tests (null arguments) and mutable flag behaviour
    // ------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsNullParentBean() {
        AggregationType type = AggregationType.AS_BASIC_PROPERTY_COLLECTION;
        String propName = "nullParent";

        ImplicitModelData data = new ImplicitModelData(null, type, propName);

        assertNull("parentBean should be null when null is passed to the constructor", data.parentBean);
        assertSame(type, data.aggregationType);
        assertEquals(propName, data.propertyName);
    }

    @Test
    public void testConstructorAcceptsNullAggregationType() {
        PropertySetter setter = createPropertySetter();
        String propName = "nullAgg";

        ImplicitModelData data = new ImplicitModelData(setter, null, propName);

        assertSame(setter, data.parentBean);
        assertNull("aggregationType should be null when null is passed to the constructor", data.aggregationType);
        assertEquals(propName, data.propertyName);
        // getAggregationType should simply return null, not throw
        assertNull("getAggregationType() must return null when aggregationType is null", data.getAggregationType());
    }

    @Test
    public void testConstructorAcceptsNullPropertyName() {
        PropertySetter setter = createPropertySetter();
        AggregationType type = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;

        ImplicitModelData data = new ImplicitModelData(setter, type, null);

        assertSame(setter, data.parentBean);
        assertSame(type, data.aggregationType);
        assertNull("propertyName should be null when null is passed to the constructor", data.propertyName);
    }

    @Test
    public void testInErrorFlagCanBeToggled() {
        PropertySetter setter = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.NOT_FOUND, "prop");

        // default is false
        assertFalse(data.inError);

        // change to true
        data.inError = true;
        assertTrue(data.inError);

        // change back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    // ------------------------------------------------------------------------
    //  4. No exception is expected from any public API – the class performs no
    //     validation, so the only thing we can verify is that null values are
    //     tolerated without throwing.
    // ------------------------------------------------------------------------
}
