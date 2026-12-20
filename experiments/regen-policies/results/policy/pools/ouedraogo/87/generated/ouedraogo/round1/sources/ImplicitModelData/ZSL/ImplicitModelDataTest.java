package ch.qos.logback.core.joran.action;

// Required imports
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and the target object whose properties will be set.
     */
    private PropertySetter createPropertySetter(Object target) {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    @Test
    public void testConstructorInitializesAllFields() {
        // Arrange
        Object dummyBean = new Object();
        PropertySetter parent = createPropertySetter(dummyBean);
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        // Act
        ImplicitModelData data = new ImplicitModelData(parent, aggType, propName);

        // Assert
        assertSame("parentBean should be the same instance passed to the constructor",
                parent, data.parentBean);
        assertSame("aggregationType should be the same instance passed to the constructor",
                aggType, data.aggregationType);
        assertEquals("propertyName should be the same value passed to the constructor",
                propName, data.propertyName);
        // The boolean flag is not set by the constructor and therefore defaults to false.
        assertFalse("inError should default to false", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsExactInstance() {
        // Arrange
        PropertySetter parent = createPropertySetter(new Object());
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
        ImplicitModelData data = new ImplicitModelData(parent, expected, "listProp");

        // Act
        AggregationType actual = data.getAggregationType();

        // Assert
        assertSame("getAggregationType must return the exact AggregationType supplied to the constructor",
                expected, actual);
    }

    @Test
    public void testConstructorAcceptsNullValues() {
        // Arrange
        PropertySetter parent = null;
        AggregationType aggType = null;
        String propName = null;

        // Act
        ImplicitModelData data = new ImplicitModelData(parent, aggType, propName);

        // Assert
        assertNull("parentBean should be null when null is supplied", data.parentBean);
        assertNull("aggregationType should be null when null is supplied", data.aggregationType);
        assertNull("propertyName should be null when null is supplied", data.propertyName);
        assertFalse("inError should still default to false even with null arguments", data.inError);
    }

    @Test
    public void testAggregationTypeNotFoundConstantBehaviour() {
        // This test simply verifies that the NOT_FOUND constant can be used
        // without causing any unexpected side effects.
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelData data = new ImplicitModelData(parent, AggregationType.NOT_FOUND, "unknown");

        assertEquals("AggregationType should be NOT_FOUND as supplied",
                AggregationType.NOT_FOUND, data.getAggregationType());
    }
}
