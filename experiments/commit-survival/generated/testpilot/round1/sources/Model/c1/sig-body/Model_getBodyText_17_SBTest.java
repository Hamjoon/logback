package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getBodyText()}.
 */
public class Model_getBodyText_17_SBTest {

    @Test
    public void testGetBodyText() throws Exception {
        // Arrange: create a Model instance and inject a known value into the private field
        Model model = new Model();

        // Use reflection to set the private 'bodyText' field (covers the case where no public setter exists)
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        String expected = "This is a test body text.";
        bodyTextField.set(model, expected);

        // Act: retrieve the body text via the public getter
        String actual = model.getBodyText();

        // Assert: the getter should return the exact value that was injected
        assertThat("Model#getBodyText() should return the value stored in the 'bodyText' field",
                actual, Matchers.equalTo(expected));

        // Additional sanity check: when the field is set to null, the getter should return null
        bodyTextField.set(model, null);
        assertNull("Model#getBodyText() should return null when the underlying field is null",
                model.getBodyText());
    }
}
