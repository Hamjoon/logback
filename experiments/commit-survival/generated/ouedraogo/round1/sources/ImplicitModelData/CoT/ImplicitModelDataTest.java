package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal, non‑null PropertySetter instance.
     */
    private PropertySetter createPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, new Object());
    }

    /**
     * Extracted public members of ImplicitModelData:
     *   - Constructor: ImplicitModelData(PropertySetter parentBean,
     *                                   AggregationType aggregationType,
     *                                   String propertyName)
     *   - Method: AggregationType getAggregationType()
     *
     * The class also exposes three public fields (parentBean, aggregationType,
     * propertyName) and a mutable boolean field `inError`.
     */

    @Test
    public void testConstructorInitializesFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "someProperty";

        ImplicitModelData data = new ImplicitModelData(parent, aggType, propName);

        // Verify that the constructor stored the arguments correctly
        assertSame("parentBean should be the same instance passed to the constructor",
                parent, data.parentBean);
        assertSame("aggregationType should be the same enum constant passed",
                aggType, data.aggregationType);
        assertEquals("propertyName should be stored verbatim",
                propName, data.propertyName);

        // The mutable flag `inError` should default to false
        assertFalse("inError should be false after construction", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsCorrectValue() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
        ImplicitModelData data = new ImplicitModelData(parent, aggType, "prop");

        // The getter must return exactly the aggregation type supplied at construction
        assertSame("getAggregationType should return the same enum instance",
                aggType, data.getAggregationType());
    }

    @Test
    public void testConstructorWithNullArguments() {
        // All arguments are allowed to be null – the class does not guard against it.
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull("parentBean should be null when constructed with null", data.parentBean);
        assertNull("aggregationType should be null when constructed with null", data.aggregationType);
        assertNull("propertyName should be null when constructed with null", data.propertyName);
        assertFalse("inError should still default to false", data.inError);
    }

    @Test
    public void testInErrorFlagCanBeToggled() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent, AggregationType.NOT_FOUND, "prop");

        // Initially false
        assertFalse(data.inError);

        // Set to true and verify
        data.inError = true;
        assertTrue(data.inError);

        // Reset to false and verify again
        data.inError = false;
        assertFalse(data.inError);
    }

    @Test
    public void testAggregationTypeEnumValuesArePreserved() {
        // Ensure that each enum constant can be stored and retrieved correctly.
        for (AggregationType type : AggregationType.values()) {
            PropertySetter parent = createPropertySetter();
            ImplicitModelData data = new ImplicitModelData(parent, type, "prop");
            assertSame("Getter should return the same enum constant for type " + type,
                    type, data.getAggregationType());
        }
    }
}
