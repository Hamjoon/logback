package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a simple {@link PropertySetter} that does not depend on any
     * external context. It uses a fresh {@link BeanDescriptionCache} and a plain {@link Object}
     * as the target bean.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyBean = new Object();
        return new PropertySetter(cache, dummyBean);
    }

    @Test
    public void testConstructorAssignsAllFieldsCorrectly() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(parent, aggType, propName);

        // Verify that the constructor stored the exact references/values
        assertSame("parentBean should be the same instance passed to the constructor", parent, data.parentBean);
        assertSame("aggregationType should be the same enum constant passed to the constructor", aggType, data.aggregationType);
        assertEquals("propertyName should be the same string passed to the constructor", propName, data.propertyName);

        // The mutable flag should start as false
        assertFalse("inError flag should be false after construction", data.inError);
    }

    @Test
    public void testConstructorAcceptsNullValues() {
        // All arguments are allowed to be null – the class does not perform validation.
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull("parentBean should be null when null is supplied", data.parentBean);
        assertNull("aggregationType should be null when null is supplied", data.aggregationType);
        assertNull("propertyName should be null when null is supplied", data.propertyName);
        assertFalse("inError flag should still be false by default", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsExactEnum() {
        PropertySetter parent = createPropertySetter();
        AggregationType[] allTypes = {
                AggregationType.NOT_FOUND,
                AggregationType.AS_BASIC_PROPERTY,
                AggregationType.AS_COMPLEX_PROPERTY,
                AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                AggregationType.AS_COMPLEX_PROPERTY_COLLECTION
        };

        for (AggregationType type : allTypes) {
            ImplicitModelData data = new ImplicitModelData(parent, type, "prop");
            assertSame("getAggregationType should return the exact enum instance supplied to the constructor",
                    type, data.getAggregationType());
        }
    }

    @Test
    public void testInErrorFlagCanBeToggled() {
        ImplicitModelData data = new ImplicitModelData(createPropertySetter(),
                AggregationType.AS_BASIC_PROPERTY, "prop");

        // Initially false
        assertFalse("Initial inError flag must be false", data.inError);

        // Set to true
        data.inError = true;
        assertTrue("inError flag should be true after assignment", data.inError);

        // Reset back to false
        data.inError = false;
        assertFalse("inError flag should be false after resetting", data.inError);
    }

    @Test
    public void testFieldsRemainIndependentWhenModified() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent,
                AggregationType.AS_COMPLEX_PROPERTY, "initialProp");

        // Change mutable flag
        data.inError = true;

        // Verify that other fields are untouched
        assertSame("parentBean must stay unchanged", parent, data.parentBean);
        assertEquals("aggregationType must stay unchanged",
                AggregationType.AS_COMPLEX_PROPERTY, data.aggregationType);
        assertEquals("propertyName must stay unchanged", "initialProp", data.propertyName);
        assertTrue("inError flag should reflect the change made", data.inError);
    }
}
