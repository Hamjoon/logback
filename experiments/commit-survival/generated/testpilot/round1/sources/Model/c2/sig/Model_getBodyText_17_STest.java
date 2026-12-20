package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getBodyText()}.
 */
public class Model_getBodyText_17_STest {

    @Test
    public void testGetBodyText() throws Exception {
        // Create a fresh instance of Model (or a minimal concrete subclass if Model is abstract)
        Model model;
        try {
            model = Model.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // If Model does not have a public no‑arg constructor, create an anonymous subclass.
            model = new Model() {};
        }

        // 1. By default the body text should be null (or empty depending on implementation).
        // We accept either null or an empty string as the default.
        String defaultBody = model.getBodyText();
        assertTrue("Default body text should be null or empty", defaultBody == null || defaultBody.isEmpty());

        // 2. Use reflection to inject a known value into the private field that backs getBodyText().
        String expected = "Hello, Logback!";
        Field bodyField = Model.class.getDeclaredField("bodyText");
        bodyField.setAccessible(true);
        bodyField.set(model, expected);

        // 3. Verify that getBodyText() now returns the injected value.
        assertEquals("The body text should match the value set via reflection", expected, model.getBodyText());

        // 4. Change the value again to an empty string and verify.
        bodyField.set(model, "");
        assertEquals("The body text should reflect the updated empty string", "", model.getBodyText());
    }
}
