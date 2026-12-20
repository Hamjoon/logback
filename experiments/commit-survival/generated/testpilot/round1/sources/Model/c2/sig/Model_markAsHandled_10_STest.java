package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_markAsHandled_10_STest {

    @Test
    public void testMarkAsHandled() {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Pre‑condition: the model should not be marked as handled yet.
        // The Model class provides an isHandled() accessor for this flag.
        assertFalse("Model should initially be unhandled", model.isHandled());

        // Act: mark the model as handled
        model.markAsHandled();

        // Assert: the flag must now be true
        assertTrue("Model should be marked as handled after markAsHandled()", model.isHandled());

        // Act again to ensure idempotence
        model.markAsHandled();

        // Assert: the flag remains true and no side‑effects occur
        assertTrue("Model should stay handled after a second call to markAsHandled()", model.isHandled());
    }
}
