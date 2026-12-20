package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getBodyText_17_SBTest {

    @Test
    public void testGetBodyText() throws Exception {
        // Arrange: create a Model instance and inject a known bodyText value via reflection
        Model model = new Model();
        String expected = "Sample body text";

        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, expected);

        // Act: retrieve the body text using the getter
        String actual = model.getBodyText();

        // Assert: the getter should return the value that was set
        assertEquals("The body text should be returned as set via reflection", expected, actual);
    }
}
