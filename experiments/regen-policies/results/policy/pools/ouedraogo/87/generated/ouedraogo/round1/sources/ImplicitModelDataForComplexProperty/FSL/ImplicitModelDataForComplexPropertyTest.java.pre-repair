package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal, functional {@link PropertySetter}.
     * The {@link BeanDescriptionCache} class has a public no‑arg constructor in the
     * Logback source, therefore we can instantiate it directly.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache(); // real object, no mocking
        Object dummyTarget = new Object();                     // the bean that will be set
        return new PropertySetter(cache, dummyTarget);
    }

    @Test
    public void constructor_initialisesAllInheritedFields() {
        PropertySetter parentBean = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "complexProp";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propName);

        // inherited public final fields
        assertSame("parentBean should be stored unchanged", parentBean, data.parentBean);
        assertEquals("aggregationType should be stored unchanged", aggType, data.aggregationType);
        assertEquals("propertyName should be stored unchanged", propName, data.propertyName);

        // default state of the subclass
        assertNull("nestedComplexProperty should be null after construction", data.getNestedComplexProperty());

        // default state of the base class
        assertFalse("inError flag should be false by default", data.inError);
        assertSame("getAggregationType() should delegate to the stored aggregationType",
                aggType, data.getAggregationType());
    }

    @Test
    public void getAndSetNestedComplexProperty_withVariousObjects() {
        PropertySetter parentBean = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // 1. String value
        String stringValue = "aString";
        data.setNestedComplexProperty(stringValue);
        assertSame("Nested complex property should return the same String instance",
                stringValue, data.getNestedComplexProperty());

        // 2. Integer value
        Integer intValue = Integer.valueOf(42);
        data.setNestedComplexProperty(intValue);
        assertSame("Nested complex property should return the same Integer instance",
                intValue, data.getNestedComplexProperty());

        // 3. Custom user‑defined object
        DummyComplex dummy = new DummyComplex("dummy");
        data.setNestedComplexProperty(dummy);
        assertSame("Nested complex property should return the same custom object instance",
                dummy, data.getNestedComplexProperty());

        // 4. Setting back to null clears the reference
        data.setNestedComplexProperty(null);
        assertNull("Nested complex property should become null after setting null", data.getNestedComplexProperty());
    }

    @Test
    public void inErrorFlag_canBeToggledIndependently() {
        PropertySetter parentBean = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Default is false
        assertFalse(data.inError);

        // Change to true
        data.inError = true;
        assertTrue(data.inError);

        // Change back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    @Test
    public void parentBean_isIndependentFromNestedComplexProperty() {
        PropertySetter parentBean = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Set a complex property via the setter and verify it does NOT affect the
        // ImplicitModelDataForComplexProperty's nestedComplexProperty field automatically.
        String externalObject = "external";
        parentBean.addComplexProperty("prop", externalObject);

        // The ImplicitModelDataForComplexProperty still holds null because we never called setNestedComplexProperty
        assertNull(data.getNestedComplexProperty());

        // Now set it explicitly and verify both references are independent objects
        data.setNestedComplexProperty("internal");
        assertEquals("internal", data.getNestedComplexProperty());
        assertEquals("external", parentBean.getObj()); // parentBean still references its original target object
    }

    /**
     * Simple POJO used only for testing that arbitrary objects can be stored as a
     * nested complex property.
     */
    private static class DummyComplex {
        private final String name;

        DummyComplex(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyComplex{name='" + name + "'}";
        }
    }
}
