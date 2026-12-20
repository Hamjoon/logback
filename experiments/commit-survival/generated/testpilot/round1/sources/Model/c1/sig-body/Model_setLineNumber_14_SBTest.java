package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_setLineNumber_14_SBTest {

    @Test
    public void testSetLineNumber() {
        // Arrange: create a Model instance and define the expected line number
        Model model = new Model();
        int expectedLineNumber = 42;

        // Act: set the line number
        model.setLineNumber(expectedLineNumber);

        // Assert: verify that the private field 'lineNumber' was updated correctly
        try {
            java.lang.reflect.Field lineNumberField = Model.class.getDeclaredField("lineNumber");
            lineNumberField.setAccessible(true);
            int actualLineNumber = (int) lineNumberField.get(model);
            assertEquals("The lineNumber field should be set to the value passed to setLineNumber()", 
                         expectedLineNumber, actualLineNumber);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access or read the 'lineNumber' field via reflection: " + e.getMessage());
        }
    }
}
