package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Simple POJO used as the target object for {@link PropertySetter}.
     */
    public static class DummyBean {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Helper method to create a {@link PropertySetter} that is fully functional
     * for the purpose of these tests.  The {@link BeanDescriptionCache} class
     * provides a public no‑arg constructor, so we can instantiate it directly.
     */
    private PropertySetter createPropertySetter(Object target) {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    @Test
    public void constructorShouldStoreAllProvidedArguments() {
        DummyBean bean = new DummyBean();
        PropertySetter setter = createPropertySetter(bean);
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(setter, type, propName);

        assertSame("parentBean should be the same instance passed to the constructor",
                setter, data.parentBean);
        assertSame("aggregationType should be the same enum constant passed to the constructor",
                type, data.aggregationType);
        assertEquals("propertyName should be stored unchanged",
                propName, data.propertyName);
        assertFalse("inError should default to false", data.inError);
    }

    @Test
    public void constructorShouldAcceptNullParentBeanAndPropertyName() {
        AggregationType type = AggregationType.AS_COMPLEX_PROPERTY;
        ImplicitModelData data = new ImplicitModelData(null, type, null);

        assertNull("parentBean may be null", data.parentBean);
        assertSame(type, data.aggregationType);
        assertNull("propertyName may be null", data.propertyName);
        assertFalse("inError should still default to false", data.inError);
    }

    @Test
    public void getAggregationTypeShouldReturnExactEnumValue() {
        for (AggregationType type : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(
                    createPropertySetter(new DummyBean()),
                    type,
                    "anyName");
            assertSame("getAggregationType must return the same enum constant supplied at construction",
                    type, data.getAggregationType());
        }
    }

    @Test
    public void inErrorFieldCanBeToggledAndReflectedCorrectly() {
        ImplicitModelData data = new ImplicitModelData(
                createPropertySetter(new DummyBean()),
                AggregationType.NOT_FOUND,
                "prop");

        // initial state
        assertFalse("inError should start as false", data.inError);

        // set to true
        data.inError = true;
        assertTrue("inError should be true after assignment", data.inError);

        // set back to false
        data.inError = false;
        assertFalse("inError should be false after resetting", data.inError);
    }

    @Test
    public void parentBeanShouldBeAbleToSetAndRetrievePropertiesViaItsAPI() {
        DummyBean bean = new DummyBean();
        PropertySetter setter = createPropertySetter(bean);
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.AS_BASIC_PROPERTY, "name");

        // Use the PropertySetter to set a property on the underlying bean
        data.parentBean.setProperty("name", "testValue");

        // Verify that the underlying bean received the value
        assertEquals("The DummyBean's name property should have been set through PropertySetter",
                "testValue", bean.getName());
    }
}
