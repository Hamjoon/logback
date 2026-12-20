package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.lang.reflect.Field;

/**
 * Tests for {@link Model#setLineNumber(int)}.
 */
public class Model_setLineNumber_14_STest {

    @Test
    public void testSetLineNumber() throws Exception {
        // Arrange: create a Model instance. If Model is abstract, use an anonymous subclass.
        Model model = new Model() {
            // No additional behaviour needed for this test.
        };

        // Act: set a known line number.
        int expectedLineNumber = 123;
        model.setLineNumber(expectedLineNumber);

        // Assert: verify that the private field "lineNumber" now holds the expected value.
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        int actualLineNumber = (int) lineNumberField.get(model);

        assertThat("The lineNumber field should be set to the value passed to setLineNumber",
                actualLineNumber, is(expectedLineNumber));
    }
}
