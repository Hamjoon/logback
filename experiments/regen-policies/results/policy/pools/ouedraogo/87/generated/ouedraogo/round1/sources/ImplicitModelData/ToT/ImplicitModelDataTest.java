package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal, functional {@link PropertySetter}
     * without involving any Logback context machinery.
     */
    private PropertySetter createDummyPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The target object can be any plain Java object; we use a new Object().
        return new PropertySetter(cache, new Object());
    }

    /** 
     * Verify that the constructor correctly assigns all final fields and that
     * the mutable {@code inError} flag starts as {@code false}.
     */
    @Test
    public void testConstructor_initializesAllFields() {
        PropertySetter setter = createDummyPropertySetter();
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "sampleProperty";

        ImplicitModelData data = new ImplicitModelData(setter, aggType, propName);

        assertSame("parentBean should be the same instance passed to the constructor",
                setter, data.parentBean);
        assertEquals("aggregationType should be the same enum constant passed",
                aggType, data.aggregationType);
        assertEquals("propertyName should be stored unchanged",
                propName, data.propertyName);
        assertFalse("inError flag must be false after construction", data.inError);
    }

    /**
     * The getter must return exactly the {@link AggregationType} supplied at
     * construction time, even when the enum constant is {@code null}.
     */
    @Test
    public void testGetAggregationType_variousValues() {
        PropertySetter setter = createDummyPropertySetter();

        // Normal enum constant
        ImplicitModelData data1 = new ImplicitModelData(setter,
                AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, "prop1");
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY_COLLECTION,
                data1.getAggregationType());

        // Null aggregation type (allowed by the API – the class stores it as‑is)
        ImplicitModelData data2 = new ImplicitModelData(setter, null, "prop2");
        assertNull("Getter should return null when constructor received null",
                data2.getAggregationType());
    }

    /**
     * The mutable {@code inError} flag can be toggled after construction.
     * This test flips the flag twice and checks the state each time.
     */
    @Test
    public void testInErrorFlag_mutability() {
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.NOT_FOUND, "any");

        // Initially false (already verified in constructor test, but repeat for clarity)
        assertFalse(data.inError);

        // Set to true
        data.inError = true;
        assertTrue("inError should be true after being set", data.inError);

        // Reset to false
        data.inError = false;
        assertFalse("inError should be false after being cleared", data.inError);
    }

    /**
     * Edge‑case: passing {@code null} for the {@code parentBean} and
     * {@code propertyName} should not cause the constructor to explode.
     * The object should retain the {@code null} references.
     */
    @Test
    public void testConstructor_withNullReferences() {
        // parentBean is null
        ImplicitModelData dataNullBean = new ImplicitModelData(null,
                AggregationType.AS_BASIC_PROPERTY_COLLECTION, "prop");
        assertNull("parentBean should be null when constructed with null", dataNullBean.parentBean);
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                dataNullBean.aggregationType);
        assertEquals("prop", dataNullBean.propertyName);

        // propertyName is null
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData dataNullProp = new ImplicitModelData(setter,
                AggregationType.AS_BASIC_PROPERTY, null);
        assertSame(setter, dataNullProp.parentBean);
        assertEquals(AggregationType.AS_BASIC_PROPERTY, dataNullProp.aggregationType);
        assertNull("propertyName should be null when constructed with null", dataNullProp.propertyName);
    }
}
