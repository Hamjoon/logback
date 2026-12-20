package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal {@link PropertySetter} instance.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and a target object. For the purpose of these tests the target object can be
     * any plain Object.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, new Object());
    }

    /**
     * Verify that the constructor correctly assigns all supplied arguments
     * and that the default value of {@code inError} is {@code false}.
     */
    @Test
    public void testConstructorInitializesAllFields() {
        PropertySetter parent = createPropertySetter();
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(parent, type, propName);

        assertSame("parentBean should be the same instance supplied to the constructor", parent, data.parentBean);
        assertSame("aggregationType should be the same enum instance supplied to the constructor", type, data.aggregationType);
        assertEquals("propertyName should be the same string supplied to the constructor", propName, data.propertyName);
        assertFalse("inError should be false by default", data.inError);
    }

    /**
     * Edge‑case: pass {@code null} for {@code parentBean}.
     * The class does not perform null‑checks, so the field should simply be {@code null}.
     */
    @Test
    public void testConstructorWithNullParentBean() {
        AggregationType type = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "prop";

        ImplicitModelData data = new ImplicitModelData(null, type, propName);

        assertNull("parentBean should be null when null is supplied", data.parentBean);
        assertSame(type, data.aggregationType);
        assertEquals(propName, data.propertyName);
    }

    /**
     * Edge‑case: pass {@code null} for {@code aggregationType}.
     * The getter should return {@code null} without throwing.
     */
    @Test
    public void testConstructorWithNullAggregationType() {
        PropertySetter parent = createPropertySetter();
        String propName = "prop";

        ImplicitModelData data = new ImplicitModelData(parent, null, propName);

        assertNull("aggregationType should be null when null is supplied", data.getAggregationType());
        assertSame(parent, data.parentBean);
        assertEquals(propName, data.propertyName);
    }

    /**
     * Edge‑case: pass {@code null} for {@code propertyName}.
     */
    @Test
    public void testConstructorWithNullPropertyName() {
        PropertySetter parent = createPropertySetter();
        AggregationType type = AggregationType.AS_BASIC_PROPERTY_COLLECTION;

        ImplicitModelData data = new ImplicitModelData(parent, type, null);

        assertNull("propertyName should be null when null is supplied", data.propertyName);
        assertSame(parent, data.parentBean);
        assertSame(type, data.aggregationType);
    }

    /**
     * Verify that {@code getAggregationType()} returns the exact enum instance
     * that was supplied to the constructor, even when it is {@code NOT_FOUND}.
     */
    @Test
    public void testGetAggregationTypeReturnsCorrectValue() {
        PropertySetter parent = createPropertySetter();
        AggregationType type = AggregationType.NOT_FOUND;
        ImplicitModelData data = new ImplicitModelData(parent, type, "any");

        assertSame("getAggregationType should return the enum value passed to the constructor", type, data.getAggregationType());
    }

    /**
     * Simple mutation test for the mutable {@code inError} flag.
     */
    @Test
    public void testInErrorFlagCanBeToggled() {
        PropertySetter parent = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent, AggregationType.AS_BASIC_PROPERTY, "prop");

        // default is false
        assertFalse(data.inError);

        // set to true
        data.inError = true;
        assertTrue(data.inError);

        // set back to false
        data.inError = false;
        assertFalse(data.inError);
    }

    /**
     * Edge‑case: use an empty string for {@code propertyName}.
     * The class stores the value verbatim; we just confirm that behaviour.
     */
    @Test
    public void testConstructorWithEmptyPropertyName() {
        PropertySetter parent = createPropertySetter();
        AggregationType type = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;
        String emptyName = "";

        ImplicitModelData data = new ImplicitModelData(parent, type, emptyName);

        assertEquals("propertyName should be the empty string that was supplied", emptyName, data.propertyName);
    }
}
