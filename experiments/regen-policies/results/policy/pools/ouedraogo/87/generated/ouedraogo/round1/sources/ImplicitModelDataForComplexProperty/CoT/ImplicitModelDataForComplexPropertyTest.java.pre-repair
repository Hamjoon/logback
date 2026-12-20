package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal ImplicitModelDataForComplexProperty instance.
     * The constructor only requires a PropertySetter (which may be null), an AggregationType
     * and a property name. For the purpose of these unit tests we can safely pass null
     * for the PropertySetter because the class under test does not dereference it.
     */
    private ImplicitModelDataForComplexProperty createInstance(AggregationType aggType, String propName) {
        // parentBean is allowed to be null for these tests
        PropertySetter parentBean = null;
        return new ImplicitModelDataForComplexProperty(parentBean, aggType, propName);
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) with signatures
    // -----------------------------------------------------------------------
    //   ImplicitModelDataForComplexProperty(PropertySetter parentBean,
    //                                        AggregationType aggregationType,
    //                                        String propertyName)
    //   Object getNestedComplexProperty()
    //   void setNestedComplexProperty(Object nestedComplexProperty)
    //   AggregationType getAggregationType()               // inherited from ImplicitModelData
    //   PropertySetter parentBean                           // public field inherited
    //   AggregationType aggregationType                     // public field inherited
    //   String propertyName                                 // public field inherited
    //   boolean inError                                     // public field inherited

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorInitialisesFields() {
        AggregationType agg = AggregationType.AS_COMPLEX_PROPERTY;
        String name = "myProperty";

        ImplicitModelDataForComplexProperty data = createInstance(agg, name);

        // Verify inherited fields are correctly assigned
        assertEquals(agg, data.aggregationType);
        assertEquals(name, data.propertyName);
        assertNull(data.parentBean); // we passed null

        // Verify default state of error flag
        assertFalse(data.inError);
    }

    @Test
    public void testGetAndSetNestedComplexProperty() {
        ImplicitModelDataForComplexProperty data = createInstance(AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Initially should be null
        assertNull(data.getNestedComplexProperty());

        // Set a simple String object
        String nested = "nestedValue";
        data.setNestedComplexProperty(nested);
        assertSame(nested, data.getNestedComplexProperty());

        // Replace with another object (Integer)
        Integer another = 42;
        data.setNestedComplexProperty(another);
        assertSame(another, data.getNestedComplexProperty());
    }

    @Test
    public void testGetAggregationTypeFromSuperclass() {
        AggregationType agg = AggregationType.AS_BASIC_PROPERTY_COLLECTION;
        ImplicitModelDataForComplexProperty data = createInstance(agg, "collectionProp");

        // The getter defined in ImplicitModelData should return the same enum constant
        assertEquals(agg, data.getAggregationType());
    }

    // -----------------------------------------------------------------------
    // 3. Edge case and exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetNestedComplexPropertyWithNull() {
        ImplicitModelDataForComplexProperty data = createInstance(AggregationType.AS_COMPLEX_PROPERTY, "nullTest");

        // Setting null should simply store null without throwing
        data.setNestedComplexProperty(null);
        assertNull(data.getNestedComplexProperty());
    }

    @Test
    public void testConstructorWithNullAggregationType() {
        // Although AggregationType is an enum, the constructor does not guard against null.
        // This test verifies that the object can be created and that the field holds null.
        ImplicitModelDataForComplexProperty data = createInstance(null, "nullAgg");

        assertNull(data.aggregationType);
        assertEquals("nullAgg", data.propertyName);
    }

    @Test
    public void testConstructorWithNullPropertyName() {
        // Property name may be null; the class does not enforce non‑null.
        ImplicitModelDataForComplexProperty data = createInstance(AggregationType.NOT_FOUND, null);

        assertEquals(AggregationType.NOT_FOUND, data.aggregationType);
        assertNull(data.propertyName);
    }

    @Test
    public void testInErrorFlagDefaultAndModification() {
        ImplicitModelDataForComplexProperty data = createInstance(AggregationType.AS_BASIC_PROPERTY, "errorFlag");

        // Default should be false
        assertFalse(data.inError);

        // Directly modify the public field and verify the change
        data.inError = true;
        assertTrue(data.inError);
    }

    // -----------------------------------------------------------------------
    // 4. Additional sanity checks (using hamcrest for expressive assertions)
    // -----------------------------------------------------------------------

    @Test
    public void testNestedComplexPropertyIsStoredAsObjectReference() {
        ImplicitModelDataForComplexProperty data = createInstance(AggregationType.AS_COMPLEX_PROPERTY, "refTest");

        // Use a mutable object to ensure reference semantics
        java.util.List<String> mutableList = new java.util.ArrayList<>();
        mutableList.add("first");
        data.setNestedComplexProperty(mutableList);

        // Retrieve and modify through the returned reference
        @SuppressWarnings("unchecked")
        java.util.List<String> retrieved = (java.util.List<String>) data.getNestedComplexProperty();
        retrieved.add("second");

        // The original list should reflect the change, confirming that the stored
        // value is the same object reference, not a copy.
        assertThat(mutableList, hasSize(2));
        assertThat(mutableList, contains("first", "second"));
    }
}
