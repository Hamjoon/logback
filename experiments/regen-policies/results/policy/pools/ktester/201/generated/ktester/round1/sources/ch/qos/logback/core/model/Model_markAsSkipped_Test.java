package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_markAsSkipped_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // The Model class has a public no‑arg constructor (the default one).
        // Even though it is not shown in the snippet, it exists because the class
        // is not declared abstract and no other constructors are defined.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no test accidentally re‑uses the instance.
        model = null;
    }

    @Test
    @DisplayName("markAsSkipped() sets skipped flag to true")
    void markAsSkipped_setsFlag() {
        // Given: a freshly created Model (skipped == false by default)
        assertFalse(model.isSkipped(), "Precondition: model should not be skipped initially");
        // When: markAsSkipped() is invoked
        model.markAsSkipped();
        // Then: the skipped flag becomes true
        assertTrue(model.isSkipped(), "Model should be marked as skipped after calling markAsSkipped()");
    }

    @Test
    @DisplayName("markAsSkipped() is idempotent")
    void markAsSkipped_isIdempotent() {
        // Given: a model that has already been marked as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Precondition: model should already be skipped");
        // When: markAsSkipped() is called again
        model.markAsSkipped();
        // Then: the flag remains true and no side‑effects occur
        assertTrue(model.isSkipped(), "Skipped flag must stay true after repeated calls");
    }

    @Test
    @DisplayName("markAsSkipped() does not affect other properties")
    void markAsSkipped_doesNotAlterOtherState() {
        // Given: a model with some arbitrary state
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        Model sub = new Model();
        sub.setTag("subTag");
        model.addSubModel(sub);
        // Verify pre‑conditions
        assertFalse(model.isHandled(), "Precondition: model should not be handled");
        assertFalse(model.isSkipped(), "Precondition: model should not be skipped");
        // When: we mark it as skipped
        model.markAsSkipped();
        // Then: only the skipped flag changes
        assertTrue(model.isSkipped(), "Skipped flag should be true");
        assertFalse(model.isHandled(), "Handled flag must stay false");
        assertEquals("testTag", model.getTag(), "Tag must remain unchanged");
        assertEquals(42, model.getLineNumber(), "Line number must remain unchanged");
        assertEquals("some body text", model.getBodyText(), "Body text must remain unchanged");
        // Sub‑model list must be unchanged (same size and same element)
        assertEquals(1, model.getSubModels().size(), "Sub‑model list size must remain unchanged");
        assertSame(sub, model.getSubModels().get(0), "Sub‑model instance must remain unchanged");
    }

    @Test
    @DisplayName("markAsSkipped() does not affect handled flag")
    void markAsSkipped_doesNotAffectHandledFlag() {
        // Given: a model that is already handled
        model.markAsHandled();
        assertTrue(model.isHandled(), "Precondition: model should be handled before marking as skipped");
        assertFalse(model.isSkipped(), "Precondition: model should not be skipped yet");
        // When: we mark it as skipped
        model.markAsSkipped();
        // Then: both flags are true (handled unchanged, skipped set)
        assertTrue(model.isHandled(), "Handled flag must remain true after markAsSkipped()");
        assertTrue(model.isSkipped(), "Skipped flag must be true after markAsSkipped()");
    }

    @Test
    @DisplayName("markAsSkipped() after resetForReuse() works correctly")
    void markAsSkipped_afterResetForReuse() {
        // Given: a model that has been marked as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Precondition: model should be skipped before reset");
        // When: resetForReuse() clears the reusable state
        model.resetForReuse();
        // Then: the skipped flag should be cleared (resetForReuse is expected to do this)
        assertFalse(model.isSkipped(), "Skipped flag should be false after resetForReuse()");
        // When: markAsSkipped() is called again
        model.markAsSkipped();
        // Then: the flag becomes true again
        assertTrue(model.isSkipped(), "Skipped flag should be true after calling markAsSkipped() post‑reset");
    }
}
