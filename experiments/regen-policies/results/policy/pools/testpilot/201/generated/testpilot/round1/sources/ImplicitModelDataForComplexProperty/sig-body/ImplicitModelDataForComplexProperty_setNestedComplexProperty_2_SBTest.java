package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_SBTest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create the object under test
        ImplicitModelDataForComplexProperty modelData = new ImplicitModelDataForComplexProperty();

        // Act & Assert #1: set a non‑null value and verify the internal field is updated
        Object dummy = new Object();
        modelData.setNestedComplexProperty(dummy);

        Field field = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        field.setAccessible(true);
        Object storedValue = field.get(modelData);
        assertSame("The nestedComplexProperty field should contain the object passed to setNestedComplexProperty",
                dummy, storedValue);

        // Act & Assert #2: set null and verify the field becomes null
        modelData.setNestedComplexProperty(null);
        Object storedAfterNull = field.get(modelData);
        assertNull("The nestedComplexProperty field should be null after setting null",
                storedAfterNull);
    }
}
