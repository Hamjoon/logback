package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelDataTest {

    /** Simple POJO used as the target object for PropertySetter */
    public static class DummyBean {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    /**
     * Helper method to create a ready‑to‑use PropertySetter.
     */
    private PropertySetter createPropertySetter(Object target) {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    @Test
    public void constructorShouldAssignAllFieldsCorrectly() {
        DummyBean bean = new DummyBean();
        PropertySetter setter = createPropertySetter(bean);
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "dummyProperty";

        ImplicitModelData data = new ImplicitModelData(setter, type, propName);

        // verify that the fields are the same instances we passed
        assertSame("parentBean should be the same instance passed to the constructor",
                setter, data.parentBean);
        assertSame("aggregationType should be the same enum constant passed",
                type, data.aggregationType);
        assertEquals("propertyName should match the value passed", propName, data.propertyName);

        // inError defaults to false (default boolean value)
        assertFalse("inError should be false after construction", data.inError);
    }

    @Test
    public void constructorShouldHandleNullValuesGracefully() {
        // All constructor arguments are allowed to be null (no explicit checks)
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull("parentBean should be null when null is passed", data.parentBean);
        assertNull("aggregationType should be null when null is passed", data.aggregationType);
        assertNull("propertyName should be null when null is passed", data.propertyName);
        assertFalse("inError should still default to false", data.inError);
    }

    @Test
    public void getAggregationTypeShouldReturnExactEnumInstance() {
        for (AggregationType type : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(
                    createPropertySetter(new DummyBean()),
                    type,
                    "someProp");
            assertSame("getAggregationType must return the same enum instance supplied",
                    type, data.getAggregationType());
        }
    }

    @Test
    public void inErrorFlagCanBeToggled() {
        ImplicitModelData data = new ImplicitModelData(
                createPropertySetter(new DummyBean()),
                AggregationType.AS_COMPLEX_PROPERTY,
                "prop");

        // initially false
        assertFalse(data.inError);

        // set to true
        data.inError = true;
        assertTrue(data.inError);

        // set back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    @Test
    public void propertyNameIsImmutableAfterConstruction() {
        String originalName = "original";
        ImplicitModelData data = new ImplicitModelData(
                createPropertySetter(new DummyBean()),
                AggregationType.NOT_FOUND,
                originalName);

        // The field is final, so we cannot change it; we verify the reference remains unchanged.
        assertEquals("propertyName should stay the same", originalName, data.propertyName);
    }

    @Test
    public void parentBeanReferencePointsToCorrectTargetObject() {
        DummyBean bean = new DummyBean();
        bean.setName("testName");
        PropertySetter setter = createPropertySetter(bean);

        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.AS_BASIC_PROPERTY, "beanProp");

        // Verify that the PropertySetter still references the original bean
        assertSame("PropertySetter should still hold the original bean instance",
                bean, data.parentBean.getObj());

        // Changing the bean's state should be visible through the PropertySetter
        bean.setName("newName");
        assertEquals("newName", ((DummyBean) data.parentBean.getObj()).getName());
    }

    @Test
    public void aggregationTypeConstantValuesAreDistinct() {
        // Ensure that each enum constant is a distinct instance (a basic sanity check for the enum)
        assertThat(AggregationType.NOT_FOUND, not(sameInstance(AggregationType.AS_BASIC_PROPERTY)));
        assertThat(AggregationType.AS_BASIC_PROPERTY, not(sameInstance(AggregationType.AS_COMPLEX_PROPERTY)));
        assertThat(AggregationType.AS_COMPLEX_PROPERTY, not(sameInstance(AggregationType.AS_BASIC_PROPERTY_COLLECTION)));
        assertThat(AggregationType.AS_BASIC_PROPERTY_COLLECTION, not(sameInstance(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION)));
    }
}
