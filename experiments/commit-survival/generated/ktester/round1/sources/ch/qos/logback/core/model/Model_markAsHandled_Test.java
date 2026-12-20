package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Model_markAsHandled_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        model = new Model();
        // Ensure the model starts in the expected default state.
        assertFalse(model.isHandled(), "Model should not be handled initially");
        assertTrue(model.isUnhandled(), "Model should be unhandled initially");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        model = null;
    }

    @Test
    @DisplayName("markAsHandled() sets handled flag to true")
    void testMarkAsHandledSetsHandledFlag() {
        // Given: a model that is initially unhandled (verified in @BeforeEach)
        // When
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Model should be marked as handled");
        // The model should no longer be considered unhandled.
        assertFalse(model.isUnhandled(), "Model should not be unhandled after being handled");
    }

    @Test
    @DisplayName("markAsHandled() is idempotent")
    void testMarkAsHandledIdempotent() {
        // Given
        // first call
        model.markAsHandled();
        // When
        // second call – should have no adverse effect
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Model should remain handled after repeated calls");
        assertFalse(model.isUnhandled(), "Model should remain not unhandled after repeated calls");
    }

    @Test
    @DisplayName("markAsHandled() does not modify other properties")
    void testMarkAsHandledDoesNotAffectOtherState() {
        // Given: set some additional state
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("sample body");
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        // When
        model.markAsHandled();
        // Then
        assertEquals("testTag", model.getTag(), "Tag should remain unchanged");
        assertEquals(42, model.getLineNumber(), "Line number should remain unchanged");
        assertEquals("sample body", model.getBodyText(), "Body text should remain unchanged");
        assertEquals(1, model.getSubModels().size(), "Sub‑model list size should remain unchanged");
        assertSame(child, model.getSubModels().get(0), "Sub‑model reference should remain unchanged");
    }

    @Test
    @DisplayName("markAsHandled() does not affect sub‑model handled flag")
    void testMarkAsHandledDoesNotAffectSubModelHandledFlag() {
        // Given: parent with a child model
        Model child = new Model();
        model.addSubModel(child);
        // Ensure child is initially unhandled
        assertTrue(child.isUnhandled(), "Child should start unhandled");
        // When
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Parent should be handled");
        assertTrue(child.isUnhandled(), "Child's handled flag must stay unchanged");
    }

    @Test
    @DisplayName("markAsHandled() preserves skipped flag")
    void testMarkAsHandledPreservesSkippedFlag() {
        // Given: model already marked as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Model should be skipped before handling");
        // When
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Handled flag must be true");
        assertTrue(model.isSkipped(), "Skipped flag must remain true");
        assertFalse(model.isUnhandled(), "Model should not be unhandled");
    }

    @Test
    @DisplayName("markAsHandled() after deepMarkAsSkipped() keeps skipped state of parent and children")
    void testMarkAsHandledAfterDeepMarkAsSkipped() {
        // Given: parent with a child, both deep‑skipped
        Model child = new Model();
        model.addSubModel(child);
        // marks both parent and child as skipped
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped(), "Parent should be skipped");
        assertTrue(child.isSkipped(), "Child should be skipped");
        // When
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Parent handled flag must be true");
        assertTrue(model.isSkipped(), "Parent skipped flag must stay true");
        assertTrue(child.isSkipped(), "Child skipped flag must stay true");
        assertFalse(child.isHandled(), "Child handled flag must remain unchanged (false)");
    }

    @Test
    @DisplayName("duplicate Model is independent of original's handled flag")
    void testDuplicateIndependence() {
        // Given: duplicate the fresh model
        Model duplicate = Model.duplicate(model);
        assertNotSame(model, duplicate, "Duplicate should be a different instance");
        assertFalse(duplicate.isHandled(), "Duplicate should start unhandled");
        // When
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Original should be handled");
        assertFalse(duplicate.isHandled(), "Duplicate must remain unhandled");
    }

    @Test
    @DisplayName("resetForReuse() clears flags; markAsHandled() then sets only handled")
    void testResetForReuseThenMarkAsHandled() {
        // Given: set both flags
        model.markAsSkipped();
        model.markAsHandled();
        assertTrue(model.isHandled(), "Precondition: handled");
        assertTrue(model.isSkipped(), "Precondition: skipped");
        // When
        // should clear both flags
        model.resetForReuse();
        assertFalse(model.isHandled(), "After reset, handled should be false");
        assertFalse(model.isSkipped(), "After reset, skipped should be false");
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Handled flag must be true after markAsHandled");
        assertFalse(model.isSkipped(), "Skipped flag must remain false after reset");
        assertFalse(model.isUnhandled(), "Model should not be unhandled");
    }

    @Test
    @DisplayName("markAsHandled() idempotent when both handled and skipped are already true")
    void testMarkAsHandledIdempotentWhenBothFlagsTrue() {
        // Given
        model.markAsSkipped();
        model.markAsHandled();
        // When
        // second call
        model.markAsHandled();
        // Then
        assertTrue(model.isHandled(), "Handled flag stays true");
        assertTrue(model.isSkipped(), "Skipped flag stays true");
        assertFalse(model.isUnhandled(), "Model is not unhandled");
    }

    @Test
    @DisplayName("Calling markAsHandled() on a null reference throws NullPointerException")
    void testMarkAsHandledOnNullReference() {
        Model nullModel = null;
        assertThrows(NullPointerException.class, () -> {
            // This line should throw NPE
            nullModel.markAsHandled();
        }, "Calling markAsHandled on null should throw NullPointerException");
    }
}
