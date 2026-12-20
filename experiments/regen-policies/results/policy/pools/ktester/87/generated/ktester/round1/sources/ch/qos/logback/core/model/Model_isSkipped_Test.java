package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_isSkipped_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        model = null;
    }

    @Test
    @DisplayName("isSkipped() returns false for a newly created Model")
    void testDefaultIsSkippedIsFalse() {
        // given – a fresh Model (already created in @BeforeEach)
        // when
        boolean result = model.isSkipped();
        // then
        assertFalse(result, "A newly created Model should not be marked as skipped");
    }

    @Test
    @DisplayName("isSkipped() returns true after markAsSkipped() is invoked")
    void testIsSkippedAfterMarkAsSkipped() {
        // given
        assertFalse(model.isSkipped(), "Pre‑condition: model must start as not skipped");
        // when
        model.markAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Model should be reported as skipped after markAsSkipped()");
    }

    @Test
    @DisplayName("isSkipped() remains false after markAsHandled()")
    void testIsSkippedUnaffectedByMarkAsHandled() {
        // given
        assertFalse(model.isSkipped(), "Pre‑condition: model must start as not skipped");
        // when
        model.markAsHandled();
        // then
        assertFalse(model.isSkipped(), "markAsHandled() must not change the skipped flag");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() marks the model and all sub‑models as skipped")
    void testDeepMarkAsSkippedPropagatesToSubModels() {
        // given – create a parent model with two child models
        Model child1 = new Model();
        Model child2 = new Model();
        model.addSubModel(child1);
        model.addSubModel(child2);
        // sanity checks before the operation
        assertFalse(model.isSkipped(), "Parent should initially be not skipped");
        assertFalse(child1.isSkipped(), "Child1 should initially be not skipped");
        assertFalse(child2.isSkipped(), "Child2 should initially be not skipped");
        // when
        model.deepMarkAsSkipped();
        // then – all models must report skipped
        assertTrue(model.isSkipped(), "Parent must be skipped after deepMarkAsSkipped()");
        assertTrue(child1.isSkipped(), "Child1 must be skipped after deepMarkAsSkipped()");
        assertTrue(child2.isSkipped(), "Child2 must be skipped after deepMarkAsSkipped()");
    }

    @Test
    @DisplayName("isSkipped() of a parent is independent of its sub‑model's skipped state")
    void testParentSkippedIndependenceFromChild() {
        // given – parent with a child that is marked as skipped
        Model child = new Model();
        model.addSubModel(child);
        child.markAsSkipped();
        // when
        boolean parentSkipped = model.isSkipped();
        boolean childSkipped = child.isSkipped();
        // then
        assertFalse(parentSkipped, "Parent's skipped flag should remain false");
        assertTrue(childSkipped, "Child's skipped flag should be true after markAsSkipped()");
    }

    @Test
    @DisplayName("isSkipped() returns false after resetForReuse() clears the skipped flag")
    void testIsSkippedAfterResetForReuse() {
        // given – a model that has been marked as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Pre‑condition: model must be skipped before reset");
        // when
        model.resetForReuse();
        // then
        assertFalse(model.isSkipped(), "resetForReuse() should clear the skipped flag");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() works recursively for nested sub‑models")
    void testDeepMarkAsSkippedRecursivePropagation() {
        // given – a hierarchy: parent -> child -> grandChild
        Model child = new Model();
        Model grandChild = new Model();
        child.addSubModel(grandChild);
        model.addSubModel(child);
        // ensure all are initially not skipped
        assertFalse(model.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());
        // when
        model.deepMarkAsSkipped();
        // then – every level must be skipped
        assertTrue(model.isSkipped(), "Parent must be skipped");
        assertTrue(child.isSkipped(), "Child must be skipped");
        assertTrue(grandChild.isSkipped(), "Grand‑child must be skipped");
    }
}
