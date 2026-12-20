package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.PropertySetter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 * The test verifies that the internal {@code nestedComplexProperty} field is correctly
 * updated when a non‑null value and a {@code null} value are supplied.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_SBTest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create the object under test.
        // The constructor of ImplicitModelDataForComplexProperty requires a PropertySetter,
        // an AggregationType and the property name.
        PropertySetter dummySetter = new PropertySetter(new Object());
        AggregationType aggregationType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "dummy";

        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(dummySetter, aggregationType, propertyName);

        // Use reflection to obtain the private field that stores the value.
        Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);

        // Act & Assert 1: set a non‑null value and verify it is stored.
        Object dummy = new Object();
        modelData.setNestedComplexProperty(dummy);
        Object stored = nestedField.get(modelData);
        assertSame(
                "The nestedComplexProperty field should contain the object passed to setNestedComplexProperty",
                dummy,
                stored);

        // Act & Assert 2: set null and verify the field is cleared.
        modelData.setNestedComplexProperty(null);
        assertNull(
                "The nestedComplexProperty field should be null after setting null",
                nestedField.get(modelData));
    }
}
