package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class Model_getLineNumber_13_SBTest {

    @Test
    public void testGetLineNumber() {
        // Model is abstract, so we instantiate an anonymous subclass.
        Model model = new Model() {};

        // Set a known line number using the public setter (if available).
        // If the setter does not exist, we fall back to reflection.
        try {
            // Try to use the public setter first.
            model.getClass().getMethod("setLineNumber", int.class).invoke(model, 123);
        } catch (NoSuchMethodException e) {
            // No public setter – set the private field directly via reflection.
            try {
                java.lang.reflect.Field lineNumberField = Model.class.getDeclaredField("lineNumber");
                lineNumberField.setAccessible(true);
                lineNumberField.setInt(model, 123);
            } catch (Exception ex) {
                fail("Unable to set lineNumber on Model instance: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while setting lineNumber: " + e);
        }

        // Verify that getLineNumber returns the value we set.
        assertEquals("The line number returned by getLineNumber() should match the value set.", 123, model.getLineNumber());
    }
}
