package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImplicitModelData}.
 *
 * <p>This file was generated following a three‑expert review process:
 * <ul>
 *   <li>Extraction of public API</li>
 *   <li>Basic functional tests for each method</li>
 *   <li>Identification of edge‑cases &amp; potential error scenarios</li>
 *   <li>Additional tests covering those scenarios</li>
 * </ul>
 * The suite covers:
 * <ul>
 *   <li>Constructor behaviour (including null handling)</li>
 *   <li>Getter {@code getAggregationType()}</li>
 *   <li>Public fields visibility and default values</li>
 * </ul>
 */
public class ImplicitModelDataTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /**
     * Creates a {@link PropertySetter} that can be used in tests.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and a target object. For the purpose of these tests we pass {@code null}
     * for the cache (it is not used) and a simple {@link Object} instance.
     *
     * @return a usable {@link PropertySetter}
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = null; // acceptable for our limited usage
        Object target = new Object();
        return new PropertySetter(cache, target);
    }

    // -----------------------------------------------------------------------
    // 1. Basic functional tests
    // -----------------------------------------------------------------------

    /** Verify that the constructor correctly stores all supplied arguments. */
    @Test
    public void constructorShouldInitializeAllFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType agg = AggregationType.AS_BASIC_PROPERTY;
        String propName = "someProperty";

        ImplicitModelData data = new ImplicitModelData(parent, agg, propName);

        assertSame("parentBean must be the same instance passed to constructor", parent, data.parentBean);
        assertEquals("aggregationType must be the same enum constant passed", agg, data.aggregationType);
        assertEquals("propertyName must be the same string passed", propName, data.propertyName);
        assertFalse("inError should default to false", data.inError);
    }

    /** The getter must return the aggregation type supplied at construction time. */
    @Test
    public void getAggregationTypeShouldReturnConstructorValue() {
        PropertySetter parent = createPropertySetter();
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;

        ImplicitModelData data = new ImplicitModelData(parent, expected, "prop");

        assertEquals("getAggregationType must return the value given to the constructor",
                expected, data.getAggregationType());
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case tests (null handling, default values, mutability)
    // -----------------------------------------------------------------------

    /** The class should tolerate a null {@code parentBean}. */
    @Test
    public void constructorShouldAllowNullParentBean() {
        AggregationType agg = AggregationType.NOT_FOUND;
        String propName = "nullParent";

        ImplicitModelData data = new ImplicitModelData(null, agg, propName);

        assertNull("parentBean should be null when passed as null", data.parentBean);
        assertEquals("aggregationType must still be stored correctly", agg, data.aggregationType);
        assertEquals("propertyName must still be stored correctly", propName, data.propertyName);
    }

    /** The class should tolerate a null {@code aggregationType}. */
    @Test
    public void constructorShouldAllowNullAggregationType() {
        PropertySetter parent = createPropertySetter();
        String propName = "nullAgg";

        ImplicitModelData data = new ImplicitModelData(parent, null, propName);

        assertSame("parentBean must be the same instance", parent, data.parentBean);
        assertNull("aggregationType should be null when passed as null", data.aggregationType);
        assertEquals("propertyName must be stored correctly", propName, data.propertyName);
    }

    /** The class should tolerate a null {@code propertyName}. */
    @Test
    public void constructorShouldAllowNullPropertyName() {
        PropertySetter parent = createPropertySetter();
        AggregationType agg = AggregationType.AS_BASIC_PROPERTY_COLLECTION;

        ImplicitModelData data = new ImplicitModelData(parent, agg, null);

        assertSame("parentBean must be the same instance", parent, data.parentBean);
        assertEquals("aggregationType must be stored correctly", agg, data.aggregationType);
        assertNull("propertyName should be null when passed as null", data.propertyName);
    }

    /** Changing the public mutable flag {@code inError} should be reflected. */
    @Test
    public void inErrorFlagShouldBeMutable() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent, AggregationType.AS_BASIC_PROPERTY, "prop");

        // default is false
        assertFalse(data.inError);

        // flip to true
        data.inError = true;
        assertTrue(data.inError);

        // flip back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    // -----------------------------------------------------------------------
    // 3. Defensive tests – ensuring no unexpected exceptions are thrown
    // -----------------------------------------------------------------------

    /** Ensure that calling getAggregationType on an instance with a null aggregationType does not throw. */
    @Test
    public void getAggregationTypeShouldReturnNullWhenAggregationTypeIsNull() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent, null, "prop");

        // The method simply returns the field; it should return null without NPE.
        assertNull(data.getAggregationType());
    }

    /** Verify that the class can be instantiated with all arguments set to null. */
    @Test
    public void constructorAllNullArguments() {
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull(data.parentBean);
        assertNull(data.aggregationType);
        assertNull(data.propertyName);
        assertFalse("inError should still default to false", data.inError);
    }
}
