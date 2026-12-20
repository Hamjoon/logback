package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getLineNumber()}.
 */
public class Model_getLineNumber_13_STest {

    @Test
    public void testGetLineNumber() {
        // Arrange: create a Model instance and set its lineNumber field via reflection.
        Model model = new Model();
        int expectedLineNumber = 123;

        try {
            Field lineNumberField = Model.class.getDeclaredField("lineNumber");
            lineNumberField.setAccessible(true);
            lineNumberField.setInt(model, expectedLineNumber);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set lineNumber via reflection: " + e);
        }

        // Act: retrieve the line number using the getter.
        int actualLineNumber = model.getLineNumber();

        // Assert: the getter should return the value that was set.
        assertEquals("The line number returned by getLineNumber() should match the value set via reflection.",
                     expectedLineNumber, actualLineNumber);
    }
}
