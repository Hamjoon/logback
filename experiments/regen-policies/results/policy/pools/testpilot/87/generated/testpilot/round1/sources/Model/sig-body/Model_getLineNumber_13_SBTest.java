package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getLineNumber_13_SBTest {

    @Test
    public void testGetLineNumber() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify the default line number (expected to be 0 as per typical implementation)
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        // Use reflection to set the private 'lineNumber' field to a known value
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int expectedLineNumber = 123;
        lineNumberField.setInt(model, expectedLineNumber);

        // Verify that getLineNumber() returns the value we injected
        assertEquals("getLineNumber should return the value set via reflection",
                expectedLineNumber, model.getLineNumber());
    }
}
