package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_setLineNumber_14_SBTest {

    @Test
    public void testSetLineNumber() throws Exception {
        // Arrange
        Model model = new Model();
        int expectedLineNumber = 123;

        // Act
        model.setLineNumber(expectedLineNumber);

        // Assert – use reflection to read the private field 'lineNumber'
        java.lang.reflect.Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int actualLineNumber = (int) lineNumberField.get(model);

        assertEquals("The lineNumber field should be set to the value passed to setLineNumber",
                     expectedLineNumber, actualLineNumber);
    }
}
