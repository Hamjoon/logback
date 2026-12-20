package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelData}.
 *
 * <p>The suite follows the collaborative steps described in the problem statement:
 * <ol>
 *   <li>List all public members.</li>
 *   <li>Provide a basic test for each member.</li>
 *   <li>Identify edge‑cases / exceptional situations.</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Merge everything into a single test class.</li>
 * </ol>
 *
 * <p>Only APIs that appear in the supplied source or in the listed dependency signatures are used.
 * No mocking frameworks are employed – real objects are instantiated via their public constructors.
 */
public class ImplicitModelDataTest {

    /* -------------------------------------------------------------
     *  1. PUBLIC MEMBERS OF ImplicitModelData
     * -------------------------------------------------------------
     *
     *  - Fields (all public):
     *      PropertySetter parentBean
     *      AggregationType aggregationType
     *      String propertyName
     *      boolean inError
     *
     *  - Constructor:
     *      ImplicitModelData(PropertySetter parentBean,
     *                       AggregationType aggregationType,
     *                       String propertyName)
     *
     *  - Method:
     *      AggregationType getAggregationType()
     *
     * ------------------------------------------------------------- */

    /**
     * Helper that creates a minimal, non‑null {@link PropertySetter}
     * instance.  The {@link PropertySetter} constructor only needs a
     * {@link BeanDescriptionCache} and a target object – both can be
     * simple new instances because the tests never invoke any behaviour
     * on the setter itself.
     */
    private PropertySetter createDummyPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyTarget = new Object();
        return new PropertySetter(cache, dummyTarget);
    }

    /* -------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------- */

    @Test
    public void basicConstructorInitialisesAllFields() {
        PropertySetter setter = createDummyPropertySetter();
        AggregationType agg = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(setter, agg, propName);

        // Verify that the constructor stored the exact references/values
        assertSame("parentBean must be the same instance passed to ctor", setter, data.parentBean);
        assertSame("aggregationType must be the same enum constant passed to ctor", agg, data.aggregationType);
        assertEquals("propertyName must be stored unchanged", propName, data.propertyName);
        // inError defaults to false (primitive default)
        assertFalse("inError should be false after construction", data.inError);
    }

    @Test
    public void getAggregationTypeReturnsExactEnum() {
        PropertySetter setter = createDummyPropertySetter();
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;

        ImplicitModelData data = new ImplicitModelData(setter, expected, "any");

        assertSame("getAggregationType must return the enum supplied to the constructor",
                expected, data.getAggregationType());
    }

    /* -------------------------------------------------------------
     *  3. EDGE‑CASE / EXCEPTION IDENTIFICATION
     * -------------------------------------------------------------
     *
     * The class does **not** perform any defensive checks, therefore
     * the following edge conditions are possible and should be verified:
     *
     *  a) Passing {@code null} for any constructor argument.
     *  b) Using an empty or whitespace‑only {@code propertyName}.
     *  c) Using the special enum constant {@link AggregationType#NOT_FOUND}.
     *  d) Modifying the mutable public field {@code inError} after construction.
     */

    /* -------------------------------------------------------------
     *  4. EDGE‑CASE TESTS
     * ------------------------------------------------------------- */

    @Test
    public void constructorAcceptsNullParentBean() {
        // null parentBean is allowed – the field should simply hold null
        ImplicitModelData data = new ImplicitModelData(null,
                AggregationType.AS_BASIC_PROPERTY, "prop");
        assertNull("parentBean should be null when null is supplied", data.parentBean);
    }

    @Test
    public void constructorAcceptsNullAggregationType() {
        // null aggregationType is allowed – the getter should return null
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter, null, "prop");
        assertNull("aggregationType should be null when null is supplied", data.aggregationType);
        assertNull("getAggregationType should return null when constructed with null", data.getAggregationType());
    }

    @Test
    public void constructorAcceptsNullPropertyName() {
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.AS_BASIC_PROPERTY, null);
        assertNull("propertyName should be null when null is supplied", data.propertyName);
    }

    @Test
    public void constructorAcceptsEmptyPropertyName() {
        PropertySetter setter = createDummyPropertySetter();
        String empty = "";
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.AS_BASIC_PROPERTY, empty);
        assertEquals("propertyName should store empty string unchanged", empty, data.propertyName);
    }

    @Test
    public void constructorAcceptsWhitespaceOnlyPropertyName() {
        PropertySetter setter = createDummyPropertySetter();
        String whitespace = "   \t\n";
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.AS_BASIC_PROPERTY, whitespace);
        assertEquals("propertyName should store whitespace‑only string unchanged",
                whitespace, data.propertyName);
    }

    @Test
    public void constructorHandlesAggregationType_NOT_FOUND() {
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.NOT_FOUND, "prop");
        assertSame("aggregationType should be NOT_FOUND as supplied",
                AggregationType.NOT_FOUND, data.aggregationType);
        assertSame("getter must also return NOT_FOUND", AggregationType.NOT_FOUND, data.getAggregationType());
    }

    @Test
    public void inErrorFlagCanBeToggledAfterConstruction() {
        PropertySetter setter = createDummyPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter,
                AggregationType.AS_BASIC_PROPERTY, "prop");

        // initially false
        assertFalse("inError should start as false", data.inError);

        // set to true
        data.inError = true;
        assertTrue("inError should reflect the value set to true", data.inError);

        // set back to false
        data.inError = false;
        assertFalse("inError should reflect the value set back to false", data.inError);
    }

    /* -------------------------------------------------------------
     *  5. MERGED TEST CLASS – ALL TESTS ABOVE ARE INCLUDED.
     * ------------------------------------------------------------- */
}
