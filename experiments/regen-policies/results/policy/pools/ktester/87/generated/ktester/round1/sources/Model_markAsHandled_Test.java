package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Model_markAsHandled_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guard against accidental reuse.
        model = null;
    }

    @Test
    @DisplayName("markAsHandled() sets handled flag to true")
    void markAsHandled_setsHandledFlag() {
        // GIVEN – a newly created model that has not been handled yet
        assertFalse(model.isHandled(), "Pre‑condition: model should not be handled");
        assertTrue(model.isUnhandled(), "Pre‑condition: model should be unhandled");
        // WHEN – the method under test is invoked
        model.markAsHandled();
        // THEN – the handled flag is true and the model is no longer unhandled
        assertTrue(model.isHandled(), "Model should be marked as handled");
        assertFalse(model.isUnhandled(), "Model should no longer be unhandled");
    }

    @Test
    @DisplayName("markAsHandled() is idempotent")
    void markAsHandled_isIdempotent() {
        // GIVEN – a model that has already been marked as handled
        model.markAsHandled();
        assertTrue(model.isHandled(), "Setup: model must be handled before second call");
        // WHEN – markAsHandled() is called again
        model.markAsHandled();
        // THEN – the state remains handled (no side‑effects, no exception)
        assertTrue(model.isHandled(), "Model should remain handled after second call");
    }
}
