package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     */
    private PropertySetter createPropertySetter(Object target) {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    /* --------------------------------------------------------------
     *  1.  Extracted public methods (including inherited ones)
     * --------------------------------------------------------------
     *
     * ImplicitModelDataForComplexProperty(PropertySetter parentBean,
     *                                   AggregationType aggregationType,
     *                                   String propertyName)
     *
     * Object getNestedComplexProperty()
     *
     * void setNestedComplexProperty(Object nestedComplexProperty)
     *
     * -----------------------------------------------------------------
     *  Basic test cases – one per method
     * -----------------------------------------------------------------
     */

    /** 1. Constructor – verifies that the super‑class fields are correctly stored. */
    @Test
    public void testConstructor_initializesFields() {
        PropertySetter parent = createPropertySetter(new Object());
        AggregationType agg = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProp";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, agg, propName);

        // fields are declared public in the superclass, we can access them directly
        assertSame("parentBean should be stored unchanged", parent, data.parentBean);
        assertSame("aggregationType should be stored unchanged", agg, data.aggregationType);
        assertEquals("propertyName should be stored unchanged", propName, data.propertyName);

        // default state of the subclass field
        assertNull("nestedComplexProperty must be null after construction", data.getNestedComplexProperty());
    }

    /** 2. getNestedComplexProperty – default value is null. */
    @Test
    public void testGetNestedComplexProperty_defaultIsNull() {
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "p");

        assertNull("Initially the nested complex property must be null", data.getNestedComplexProperty());
    }

    /** 3. setNestedComplexProperty – typical usage with a non‑null value. */
    @Test
    public void testSetAndGetNestedComplexProperty_standardValue() {
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "p");

        String complexObj = "complexValue";
        data.setNestedComplexProperty(complexObj);

        assertSame("Getter should return the exact object that was set", complexObj, data.getNestedComplexProperty());
    }

    /* --------------------------------------------------------------
     *  2.  Edge‑case and exception scenarios
     * --------------------------------------------------------------
     *
     * - Passing null for any constructor argument.
     * - Setting the nested property to null after a non‑null value.
     * - Re‑assigning the nested property with a different object type.
     */

    /** Constructor should tolerate null arguments (no validation is performed). */
    @Test
    public void testConstructor_allowsNullArguments() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(null, null, null);

        assertNull("parentBean should be null", data.parentBean);
        assertNull("aggregationType should be null", data.aggregationType);
        assertNull("propertyName should be null", data.propertyName);
        assertNull("nestedComplexProperty must still be null", data.getNestedComplexProperty());
    }

    /** Setting nestedComplexProperty to null after a previous value. */
    @Test
    public void testSetNestedComplexProperty_toNullAfterNonNull() {
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "p");

        // first set a non‑null value
        Integer first = 42;
        data.setNestedComplexProperty(first);
        assertSame(first, data.getNestedComplexProperty());

        // now set to null
        data.setNestedComplexProperty(null);
        assertNull("After setting null the getter must return null", data.getNestedComplexProperty());
    }

    /** Re‑assigning with a different type should simply replace the previous value. */
    @Test
    public void testSetNestedComplexProperty_replaceWithDifferentType() {
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "p");

        String first = "first";
        data.setNestedComplexProperty(first);
        assertSame(first, data.getNestedComplexProperty());

        // replace with an Integer
        Integer second = 99;
        data.setNestedComplexProperty(second);
        assertSame("Getter should now return the second object", second, data.getNestedComplexProperty());
    }

    /** Setting the same object again must not change identity (idempotent). */
    @Test
    public void testSetNestedComplexProperty_idempotentSetting() {
        PropertySetter parent = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, AggregationType.AS_COMPLEX_PROPERTY, "p");

        Object obj = new Object();
        data.setNestedComplexProperty(obj);
        Object firstRead = data.getNestedComplexProperty();

        // set the same reference again
        data.setNestedComplexProperty(obj);
        Object secondRead = data.getNestedComplexProperty();

        assertSame("Getter should return the same reference after idempotent set", firstRead, secondRead);
    }
}
