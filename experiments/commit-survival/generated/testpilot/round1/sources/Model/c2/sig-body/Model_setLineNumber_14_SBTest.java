package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link Model#setLineNumber(int)}.
 */
public class Model_setLineNumber_14_SBTest {

    @Test
    public void testSetLineNumber() throws Exception {
        // Arrange: create a Model instance
        Model model = new Model();

        // Act: set a specific line number
        int expectedLineNumber = 42;
        model.setLineNumber(expectedLineNumber);

        // Assert: verify that the private field 'lineNumber' now holds the expected value
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int actualLineNumber = (int) lineNumberField.get(model);
        assertEquals("The lineNumber field should be set to the value passed to setLineNumber",
                     expectedLineNumber, actualLineNumber);
    }
}
