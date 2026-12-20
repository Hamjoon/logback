// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Model_getLineNumber_13_STest {

    @Test
    public void testGetLineNumber() throws Exception {
        // Arrange: create a Model instance and set its private lineNumber field via reflection
        Model model = new Model();
        java.lang.reflect.Field lineNumberField = Model.class.getDeclaredField("lineNumber");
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
