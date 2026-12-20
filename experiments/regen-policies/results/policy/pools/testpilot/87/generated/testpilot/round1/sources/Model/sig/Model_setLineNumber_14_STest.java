package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Model#setLineNumber(int)}.
 *
 * The test creates a concrete instance of {@link Model} (the class is
 * abstract in the Logback source, therefore an anonymous subclass is used),
 * invokes {@code setLineNumber} and verifies that the line number is stored
 * correctly via the public {@code getLineNumber()} accessor.
 */
public class Model_setLineNumber_14_STest {

    @Test
    public void testSetLineNumber() {
        // Create a concrete instance of Model (Model is abstract in the library)
        Model model = new Model() {
            // No additional behaviour required for this test
        };

        // Initial state – line number should be the default (usually 0)
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        // Set a positive line number and verify
        int firstLine = 123;
        model.setLineNumber(firstLine);
        assertEquals("Line number should be set to the value provided", firstLine, model.getLineNumber());

        // Change the line number to another value and verify the update
        int secondLine = 456;
        model.setLineNumber(secondLine);
        assertEquals("Line number should reflect the most recent set value", secondLine, model.getLineNumber());

        // Edge case: set to zero (often used as “unset”) and verify
        model.setLineNumber(0);
        assertEquals("Line number should be able to be reset to zero", 0, model.getLineNumber());

        // Edge case: set to a negative value – the Model class does not enforce
        // a range, so the value should be stored as‑is.
        int negativeLine = -10;
        model.setLineNumber(negativeLine);
        assertEquals("Negative line numbers should be stored unchanged", negativeLine, model.getLineNumber());
    }
}
