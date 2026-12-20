package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and a target bean (any object). For the purpose of these tests a simple
     * {@link Object} instance is sufficient.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyBean = new Object();
        return new PropertySetter(cache, dummyBean);
    }

    @Test
    public void testConstructorInitializesInheritedFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProperty";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, aggType, propName);

        // Verify that the inherited final fields are correctly assigned
        assertSame("parentBean should be the same instance passed to constructor", parent, data.parentBean);
        assertEquals("aggregationType should match the value passed to constructor", aggType, data.aggregationType);
        assertEquals("propertyName should match the value passed to constructor", propName, data.propertyName);

        // Default values defined in the superclass
        assertFalse("inError should be false by default", data.inError);
        assertNull("nestedComplexProperty should be null after construction", data.getNestedComplexProperty());
    }

    @Test
    public void testNestedComplexPropertyGetterSetter() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Initially null
        assertNull("Initially nestedComplexProperty should be null", data.getNestedComplexProperty());

        // Set a simple String value
        String testValue = "testString";
        data.setNestedComplexProperty(testValue);
        assertSame("Getter should return the same object set via setter", testValue, data.getNestedComplexProperty());

        // Overwrite with another object (e.g., an Integer)
        Integer intValue = 42;
        data.setNestedComplexProperty(intValue);
        assertSame("Getter should reflect the most recent value set", intValue, data.getNestedComplexProperty());

        // Set back to null explicitly
        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after setting null", data.getNestedComplexProperty());
    }

    @Test
    public void testNestedComplexPropertyCanStoreCustomObject() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "custom");

        // Define a small custom class locally
        class CustomComponent {
            final String name;
            CustomComponent(String name) { this.name = name; }
            @Override public String toString() { return "CustomComponent:" + name; }
        }

        CustomComponent component = new CustomComponent("myComponent");
        data.setNestedComplexProperty(component);

        assertThat("Getter should return an instance of CustomComponent",
                data.getNestedComplexProperty(), instanceOf(CustomComponent.class));

        assertEquals("The stored component should be the same instance",
                component, data.getNestedComplexProperty());
    }

    @Test
    public void testInheritedAggregationTypeMethod() {
        PropertySetter parent = createPropertySetter();
        AggregationType expectedAgg = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, expectedAgg, "listProp");

        // The superclass provides getAggregationType()
        assertEquals("getAggregationType should return the aggregation type supplied to constructor",
                expectedAgg, data.getAggregationType());
    }

    @Test
    public void testInErrorFlagBehaviour() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.NOT_FOUND, "prop");

        // Initially false
        assertFalse("inError should be false initially", data.inError);

        // Simulate an error condition by modifying the flag directly
        data.inError = true;
        assertTrue("inError should reflect the updated value", data.inError);
    }
}
