package ch.qos.logback.core.joran.action;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_SBTest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create the object under test with the required constructor arguments
        PropertySetter dummySetter = new PropertySetter(new Object()); // any target object works
        AggregationType dummyAggType = AggregationType.AS_COMPLEX_PROPERTY; // a valid enum constant
        String dummyPropertyName = "dummyProperty";

        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(dummySetter, dummyAggType, dummyPropertyName);

        // Act & Assert #1: set a non‑null value and verify the internal field is updated
        Object dummy = new Object();
        modelData.setNestedComplexProperty(dummy);

        Field field = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        field.setAccessible(true);
        Object storedValue = field.get(modelData);
        assertSame(
                "The nestedComplexProperty field should contain the object passed to setNestedComplexProperty",
                dummy, storedValue);

        // Act & Assert #2: set null and verify the field becomes null
        modelData.setNestedComplexProperty(null);
        Object storedAfterNull = field.get(modelData);
        assertNull(
                "The nestedComplexProperty field should be null after setting null",
                storedAfterNull);
    }
}
