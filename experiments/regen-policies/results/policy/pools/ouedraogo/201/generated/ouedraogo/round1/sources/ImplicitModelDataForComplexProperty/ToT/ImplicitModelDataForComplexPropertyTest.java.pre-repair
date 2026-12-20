package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelDataForComplexProperty}.
 *
 * The tests are written from the perspective of three hypothetical experts.
 * Each expert contributed one test case per public method / constructor, after which
 * the suite was merged into a single file.
 *
 * The suite covers:
 *   • Normal construction with valid arguments.
 *   • Construction with {@code null} arguments (edge case).
 *   • Default state of the nested complex property.
 *   • Setting and retrieving the nested complex property with various object types.
 *   • Interaction with the inherited fields from {@link ImplicitModelData}.
 *   • Behaviour when the nested property is set to {@code null} after a non‑null value.
 */
public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper to create a minimal {@link PropertySetter} instance.
     * Uses Mockito to provide a dummy {@link BeanDescriptionCache} and {@link Context},
     * because their concrete behaviour is irrelevant for the tests of
     * {@code ImplicitModelDataForComplexProperty}.
     */
    private PropertySetter createPropertySetter(Object target) {
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(cache, target);
        Context ctx = Mockito.mock(Context.class);
        setter.setContext(ctx);
        return setter;
    }

    /**
     * Expert 1 – Constructor test.
     *
     * Verifies that the constructor correctly forwards the arguments to the
     * superclass fields and that the initial state of the nested complex property
     * is {@code null}. Also checks that {@code inError} defaults to {@code false}.
     */
    @Test
    public void testConstructorInitialisesFields() {
        // Arrange
        Object dummyTarget = new Object();
        PropertySetter parentBean = createPropertySetter(dummyTarget);
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "myComplexProp";

        // Act
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propertyName);

        // Assert – inherited fields
        assertSame("parentBean should be stored unchanged", parentBean, data.parentBean);
        assertEquals("aggregationType should be stored unchanged", aggType, data.getAggregationType());
        assertEquals("propertyName should be stored unchanged", propertyName, data.propertyName);
        assertFalse("inError should default to false", data.inError);

        // Assert – own field
        assertNull("nestedComplexProperty should be null after construction", data.getNestedComplexProperty());
    }

    /**
     * Expert 2 – Constructor edge case with {@code null} arguments.
     *
     * The library does not explicitly forbid {@code null} for any of the constructor
     * parameters, so the test ensures that the object can still be created and that
     * the fields reflect the supplied {@code null} values.
     */
    @Test
    public void testConstructorAcceptsNullArguments() {
        // Arrange
        PropertySetter nullParent = null;
        AggregationType nullAgg = null;
        String nullName = null;

        // Act
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(nullParent, nullAgg, nullName);

        // Assert
        assertNull("parentBean should be null when passed as null", data.parentBean);
        assertNull("aggregationType should be null when passed as null", data.getAggregationType());
        assertNull("propertyName should be null when passed as null", data.propertyName);
        assertFalse("inError should still default to false", data.inError);
        assertNull("nestedComplexProperty should still be null", data.getNestedComplexProperty());
    }

    /**
     * Expert 3 – Getter / Setter for the nested complex property.
     *
     * Tests setting and retrieving the nested complex property with:
     *   • A plain Object instance.
     *   • A String (which is also an Object).
     *   • {@code null} after a non‑null value.
     *
     * The test also checks reference equality to guarantee that the setter does not
     * create copies or perform unexpected transformations.
     */
    @Test
    public void testNestedComplexPropertyGetterSetter() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY_COLLECTION,
                        "listProp");

        // 1. Set with a generic Object
        Object complex1 = new Object();
        data.setNestedComplexProperty(complex1);
        assertSame("Getter should return the exact object that was set (Object)", complex1,
                data.getNestedComplexProperty());

        // 2. Overwrite with a different type (String)
        String complex2 = "I am a complex string";
        data.setNestedComplexProperty(complex2);
        assertSame("Getter should return the exact object that was set (String)", complex2,
                data.getNestedComplexProperty());

        // 3. Reset to null
        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after resetting the property", data.getNestedComplexProperty());

        // 4. Verify that parentBean remains unchanged throughout
        assertNotNull("parentBean must stay non‑null", data.parentBean);
        assertSame("parentBean reference must be unchanged", parentBean, data.parentBean);
    }

    /**
     * Additional sanity test – ensure that the class does not unexpectedly
     * expose mutability of the inherited fields.
     *
     * Although the fields are declared {@code public final} in the superclass,
     * we verify they cannot be reassigned via reflection (which would be a bug).
     * This test demonstrates defensive programming rather than a functional
     * requirement.
     */
    @Test
    public void testInheritedFieldsAreImmutable() throws Exception {
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "basicProp");

        // Attempt to modify the final fields via reflection – should throw IllegalAccessException
        // (or be ignored) because they are final.
        try {
            java.lang.reflect.Field field = ImplicitModelData.class.getDeclaredField("propertyName");
            field.setAccessible(true);
            field.set(data, "newName");
            fail("Should not be able to modify final field 'propertyName' via reflection");
        } catch (IllegalAccessException | java.lang.IllegalArgumentException e) {
            // Expected – the field is final.
        }
    }
}
