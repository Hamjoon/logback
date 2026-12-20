package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#getLineNumber()}.
 */
public class Model_getLineNumber_13_SBTest {

    @Test
    public void testGetLineNumber() throws Exception {
        // Arrange: create a Model instance and set its private lineNumber field via reflection
        Model model = new Model();
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int expectedLineNumber = 123;
        lineNumberField.setInt(model, expectedLineNumber);

        // Act: retrieve the line number using the public getter
        int actualLineNumber = model.getLineNumber();

        // Assert: the getter should return the value we set
        assertEquals("The line number returned by getLineNumber() should match the value set via reflection",
                     expectedLineNumber, actualLineNumber);
    }
}
