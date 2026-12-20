package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getLineNumber_13_SBTest {

    @Test
    public void testGetLineNumber() throws Exception {
        // Create an anonymous concrete instance of Model
        Model model = new Model() {};

        // Use reflection to set the private/protected lineNumber field
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int expectedLineNumber = 123;
        lineNumberField.setInt(model, expectedLineNumber);

        // Verify that getLineNumber() returns the value we set
        assertEquals(expectedLineNumber, model.getLineNumber());
    }
}
