package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Model#markAsHandled()}.
 */
public class Model_markAsHandled_10_STest {

    @Test
    public void testMarkAsHandled() {
        // Arrange: create a fresh Model instance.
        // Model is not abstract in the current Logback version, otherwise we would use an anonymous subclass.
        Model model = new Model();

        // Pre‑condition: the model should not be marked as handled yet.
        // The Model class provides an {@code isHandled()} accessor for the internal flag.
        assertFalse("Model should initially be unhandled", model.isHandled());

        // Act: mark the model as handled.
        model.markAsHandled();

        // Assert: the internal flag must now be true.
        assertTrue("Model should be marked as handled after calling markAsHandled()", model.isHandled());
    }
}
