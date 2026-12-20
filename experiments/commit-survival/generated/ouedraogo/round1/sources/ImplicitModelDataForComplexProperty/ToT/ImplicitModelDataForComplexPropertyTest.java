package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     * The {@link BeanDescriptionCache} class is part of the public API and
     * provides a no‑arg constructor in the original library, therefore we can
     * instantiate it directly.
     */
    private PropertySetter createPropertySetter(Object target) {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    @Test
    public void constructor_initialisesInheritedFields_correctly() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "myProperty";

        // Act
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propertyName);

        // Assert – inherited public fields
        assertSame("parentBean should be stored unchanged", parentBean, modelData.parentBean);
        assertEquals("aggregationType should be stored unchanged", aggType, modelData.aggregationType);
        assertEquals("propertyName should be stored unchanged", propertyName, modelData.propertyName);
        // default error flag is false
        assertFalse("inError flag should default to false", modelData.inError);
        // getAggregationType() comes from the superclass
        assertEquals("getAggregationType should return the aggregation type supplied to ctor",
                aggType, modelData.getAggregationType());
    }

    @Test
    public void setAndGetNestedComplexProperty_returnsSameInstance() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "complexProp");

        Object complexObject = new java.util.Date(); // any non‑null object

        // Act
        modelData.setNestedComplexProperty(complexObject);
        Object retrieved = modelData.getNestedComplexProperty();

        // Assert
        assertSame("The retrieved object must be the same instance that was set",
                complexObject, retrieved);
    }

    @Test
    public void setNestedComplexProperty_withNull_returnsNull() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "nullProp");

        // Act
        modelData.setNestedComplexProperty(null);
        Object retrieved = modelData.getNestedComplexProperty();

        // Assert
        assertNull("Getter should return null when setter was given null", retrieved);
    }

    @Test
    public void constructor_allowsNullParentBean_andPreservesIt() {
        // Arrange
        PropertySetter nullParent = null;
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "propWithNullParent";

        // Act
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(nullParent, aggType, propName);

        // Assert
        assertNull("parentBean field should be null when null is passed to ctor", modelData.parentBean);
        assertEquals("aggregationType must still be stored correctly", aggType, modelData.aggregationType);
        assertEquals("propertyName must still be stored correctly", propName, modelData.propertyName);
    }

    @Test
    public void nestedComplexProperty_isIndependentFromParentBeanState() {
        // Arrange
        Object targetBean = new java.util.ArrayList<>();
        PropertySetter parentBean = createPropertySetter(targetBean);
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "independentProp");

        Object complexObject = "someString";

        // Act
        modelData.setNestedComplexProperty(complexObject);
        // Change the parent bean's internal state (not related to nested property)
        targetBean.add("anotherElement");

        // Assert
        assertSame("Nested complex property must stay unchanged despite parent bean mutation",
                complexObject, modelData.getNestedComplexProperty());
    }
}
