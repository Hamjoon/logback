package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Test for {@link Model#setLineNumber(int)}.
 */
public class Model_setLineNumber_14_STest {

    @Test
    public void testSetLineNumber() throws Exception {
        // Create a mock that calls real methods so we can invoke the concrete setLineNumber implementation.
        Model model = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);

        // Choose a line number to set.
        int expectedLineNumber = 12345;

        // Invoke the method under test.
        model.setLineNumber(expectedLineNumber);

        // Use reflection to read the (presumably) private field that stores the line number.
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int actualLineNumber = (int) lineNumberField.get(model);

        // Verify that the field was updated correctly.
        assertEquals("The line number should be set to the value passed to setLineNumber()", 
                     expectedLineNumber, actualLineNumber);
    }
}
