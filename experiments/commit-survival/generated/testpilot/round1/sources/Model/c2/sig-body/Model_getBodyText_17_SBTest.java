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
        String expectedBodyText = "This is a test body text";

        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, expectedBodyText);

        // Act: retrieve the body text using the getter
        String actualBodyText = model.getBodyText();

        // Assert: the getter should return the value we injected
        assertEquals("The getBodyText() method should return the injected bodyText value",
                     expectedBodyText, actualBodyText);
    }
}
