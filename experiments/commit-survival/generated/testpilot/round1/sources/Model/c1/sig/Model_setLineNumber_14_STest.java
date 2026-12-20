package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link Model#setLineNumber(int)}.
 */
public class Model_setLineNumber_14_STest {

    @Test
    public void testSetLineNumber() throws Exception {
        // Arrange: create a Model instance
        Model model = new Model();

        // Act: set a specific line number
        int expectedLineNumber = 42;
        model.setLineNumber(expectedLineNumber);

        // Assert: verify that the internal field was updated.
        // We use reflection because Model does not expose a public getter for the line number.
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        Object actualValue = lineNumberField.get(model);
        assertNotNull("The lineNumber field should not be null after setting a value.", actualValue);
        assertTrue("The lineNumber field should be of type Integer.", actualValue instanceof Integer);
        assertEquals("The lineNumber field should contain the value set via setLineNumber.",
                     expectedLineNumber, ((Integer) actualValue).intValue());
    }
}
