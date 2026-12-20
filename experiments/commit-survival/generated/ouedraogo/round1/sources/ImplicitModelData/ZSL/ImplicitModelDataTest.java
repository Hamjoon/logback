package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and the target bean object.  For the purpose of these tests a plain
     * {@link Object} instance is sufficient.
     */
    private PropertySetter createPropertySetter(Object bean) {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, bean);
    }

    @Test
    public void testConstructorAssignsFieldsCorrectly() {
        Object dummyBean = new Object();
        PropertySetter setter = createPropertySetter(dummyBean);
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(setter, aggType, propName);

        // Verify that the public final fields hold the exact references/values passed
        assertSame("parentBean should be the same instance supplied to constructor", setter, data.parentBean);
        assertSame("aggregationType should be the same enum constant supplied", aggType, data.aggregationType);
        assertEquals("propertyName should be the same string supplied", propName, data.propertyName);

        // The inError flag is a primitive boolean and defaults to false
        assertFalse("inError should default to false", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsExactValue() {
        PropertySetter setter = createPropertySetter(new Object());
        for (AggregationType type : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(setter, type, "any");
            assertSame("getAggregationType must return the exact enum instance used in construction", type, data.getAggregationType());
        }
    }

    @Test
    public void testInErrorFlagCanBeToggled() {
        PropertySetter setter = createPropertySetter(new Object());
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.NOT_FOUND, "prop");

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
    public void testConstructorAcceptsNullArguments() {
        // Null parentBean, null aggregationType, null propertyName are all allowed by the class signature.
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull("parentBean should be null when constructed with null", data.parentBean);
        assertNull("aggregationType should be null when constructed with null", data.aggregationType);
        assertNull("propertyName should be null when constructed with null", data.propertyName);
        // getAggregationType simply returns the field, so it should also be null.
        assertNull("getAggregationType should return null when aggregationType is null", data.getAggregationType());
    }

    @Test
    public void testParentBeanExposesUnderlyingBean() {
        // Verify that the PropertySetter we pass in really holds the bean we gave it.
        String bean = "underlyingBean";
        PropertySetter setter = createPropertySetter(bean);
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // PropertySetter#getObj returns the original bean instance.
        assertSame("The parentBean should expose the original bean via getObj()", bean, data.parentBean.getObj());
    }
}
