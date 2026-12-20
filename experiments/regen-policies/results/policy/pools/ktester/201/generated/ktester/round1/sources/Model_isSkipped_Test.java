package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_isSkipped_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Model model;

    /**
     * A simple child model used for the deep‑mark test.
     */
    private Model child;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model hierarchy before each test.
        model = new Model();
        child = new Model();
        model.addSubModel(child);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        model = null;
        child = null;
    }

    @Test
    @DisplayName("isSkipped() returns false for a newly created Model")
    void defaultIsSkipped_isFalse() {
        // GIVEN a freshly instantiated Model (created in @BeforeEach)
        // WHEN we query its skipped flag
        boolean result = model.isSkipped();
        // THEN the flag must be false
        assertFalse(result, "A new Model should not be marked as skipped");
    }

    @Test
    @DisplayName("markAsSkipped() changes isSkipped() to true")
    void markAsSkipped_changesIsSkippedToTrue() {
        // GIVEN a Model that is not skipped
        assertFalse(model.isSkipped(), "Pre‑condition: model must start as not skipped");
        // WHEN we mark it as skipped
        model.markAsSkipped();
        // THEN isSkipped() reports true
        assertTrue(model.isSkipped(), "Model should report skipped after markAsSkipped()");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() propagates the skipped flag to sub‑models")
    void deepMarkAsSkipped_propagatesToSubModels() {
        // GIVEN a parent Model with a child Model, both initially not skipped
        assertFalse(model.isSkipped(), "Parent should start not skipped");
        assertFalse(child.isSkipped(), "Child should start not skipped");
        // WHEN we invoke deepMarkAsSkipped on the parent
        model.deepMarkAsSkipped();
        // THEN both parent and child must be marked as skipped
        assertTrue(model.isSkipped(), "Parent must be skipped after deepMarkAsSkipped()");
        assertTrue(child.isSkipped(), "Child must be skipped after deepMarkAsSkipped()");
    }

    @Test
    @DisplayName("duplicate() creates a new Model preserving the skipped flag")
    void duplicate_preservesSkippedFlag() {
        // GIVEN a Model that has been marked as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Pre‑condition: original model must be skipped");
        // WHEN we duplicate it
        Model copy = Model.duplicate(model);
        // THEN the duplicate must have the same skipped state
        assertNotNull(copy, "duplicate() should not return null");
        assertTrue(copy.isSkipped(), "Duplicate must preserve the skipped flag");
    }
}
