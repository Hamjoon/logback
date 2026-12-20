package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 * The test verifies that the private {@code nestedComplexProperty} field is correctly
 * updated when the setter is invoked.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_SBTest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create the object under test.
        // The constructor requires a PropertySetter, an AggregationType and a property name.
        // For the purpose of this test we can safely pass {@code null} for all three
        // arguments because {@code setNestedComplexProperty} only manipulates the
        // private {@code nestedComplexProperty} field and does not depend on the other
        // constructor parameters.
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(null, null, null);

        // Use reflection to obtain the private field that stores the nested property.
        Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);

        // Initially the field should be null.
        assertNull("nestedComplexProperty should start as null", nestedField.get(modelData));

        // Act: set a non‑null value.
        String firstValue = "firstValue";
        modelData.setNestedComplexProperty(firstValue);

        // Assert: the field now holds the value we set.
        assertSame("nestedComplexProperty should contain the value set by the setter",
                firstValue, nestedField.get(modelData));

        // Act: set a different value (including null) to ensure the field is overwritten.
        String secondValue = "secondValue";
        modelData.setNestedComplexProperty(secondValue);
        assertSame("nestedComplexProperty should be overwritten with the new value",
                secondValue, nestedField.get(modelData));

        // Finally, set null and verify the field becomes null again.
        modelData.setNestedComplexProperty(null);
        assertNull("nestedComplexProperty should be null after setting null", nestedField.get(modelData));
    }
}
