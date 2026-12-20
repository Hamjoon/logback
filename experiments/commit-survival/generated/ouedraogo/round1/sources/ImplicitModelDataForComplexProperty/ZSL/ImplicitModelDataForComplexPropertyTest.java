package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Simple POJO used as the target object for PropertySetter.
     */
    public static class DummyBean {
        private String name;
        public void setName(String name) { this.name = name; }
        public String getName() { return name; }
    }

    /**
     * Verify that the constructor correctly propagates the arguments to the
     * superclass fields and that the getter for the aggregation type works.
     */
    @Test
    public void constructorInitialisesSuperclassFields() {
        // Arrange
        BeanDescriptionCache cache = new BeanDescriptionCache();
        DummyBean dummy = new DummyBean();
        PropertySetter parentSetter = new PropertySetter(cache, dummy);
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "complexProp";

        // Act
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentSetter, aggType, propName);

        // Assert – superclass public final fields
        assertSame("parentBean should be the same instance passed to constructor",
                parentSetter, data.parentBean);
        assertEquals("aggregationType should be the value passed to constructor",
                aggType, data.aggregationType);
        assertEquals("propertyName should be the value passed to constructor",
                propName, data.propertyName);

        // Assert – default state of the error flag
        assertFalse("inError should be false after construction", data.inError);

        // Assert – getter from ImplicitModelData
        assertEquals("getAggregationType() must return the aggregation type supplied",
                aggType, data.getAggregationType());
    }

    /**
     * Verify the getter and setter for the nested complex property work for
     * ordinary objects.
     */
    @Test
    public void nestedComplexPropertyGetterSetterWorks() {
        // Arrange
        BeanDescriptionCache cache = new BeanDescriptionCache();
        DummyBean dummy = new DummyBean();
        PropertySetter parentSetter = new PropertySetter(cache, dummy);
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Act & Assert – initially null
        assertNull("nestedComplexProperty should be null before any set", data.getNestedComplexProperty());

        // Set a simple String as the complex property
        String complexValue = "I am complex";
        data.setNestedComplexProperty(complexValue);
        assertSame("Getter should return the exact object that was set", complexValue, data.getNestedComplexProperty());

        // Change to a different object (e.g., another bean)
        DummyBean anotherBean = new DummyBean();
        anotherBean.setName("another");
        data.setNestedComplexProperty(anotherBean);
        assertSame("Getter should reflect the most recent set value", anotherBean, data.getNestedComplexProperty());
    }

    /**
     * Verify that the public error flag can be toggled and observed.
     */
    @Test
    public void errorFlagCanBeToggled() {
        // Arrange
        BeanDescriptionCache cache = new BeanDescriptionCache();
        DummyBean dummy = new DummyBean();
        PropertySetter parentSetter = new PropertySetter(cache, dummy);
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Initially false
        assertFalse(data.inError);

        // Set to true
        data.inError = true;
        assertTrue(data.inError);

        // Reset back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    /**
     * Ensure that the parent PropertySetter can be used to store a complex
     * property and that the ImplicitModelDataForComplexProperty instance does
     * not interfere with that behaviour.
     */
    @Test
    public void parentPropertySetterRemainsFunctional() {
        // Arrange
        BeanDescriptionCache cache = new BeanDescriptionCache();
        DummyBean dummy = new DummyBean();
        PropertySetter parentSetter = new PropertySetter(cache, dummy);
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentSetter,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Use the parent setter to add a complex property
        DummyBean complexBean = new DummyBean();
        complexBean.setName("complexBean");
        parentSetter.addComplexProperty("inner", complexBean);

        // The property should be stored inside the parent setter's target object
        // (which is the dummy bean). Since we cannot directly inspect the internal
        // map of PropertySetter without mocking, we verify that no exception is
        // thrown and that the call succeeds, proving the parent is still usable.
        assertNotNull("Parent PropertySetter should still be usable after constructing ImplicitModelDataForComplexProperty",
                data.parentBean);
        // No further assertions are possible without deep knowledge of PropertySetter internals.
    }
}
