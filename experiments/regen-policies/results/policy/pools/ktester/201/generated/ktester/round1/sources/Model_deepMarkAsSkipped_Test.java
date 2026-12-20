package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_deepMarkAsSkipped_Test {

    /**
     * Shared resources that could be reused across tests.
     */
    private Model rootModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh root model before each test.
        rootModel = new Model();
        rootModel.setTag("root");
        rootModel.setLineNumber(1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        rootModel = null;
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} marks the model itself as skipped
     * when there are no sub‑models.
     */
    @Test
    void deepMarkAsSkipped_NoSubModels_ShouldMarkRootAsSkipped() {
        // Given: a model with no sub‑models (the default state)
        assertFalse(rootModel.isSkipped(), "Pre‑condition: root should not be skipped");
        // When
        rootModel.deepMarkAsSkipped();
        // Then
        assertTrue(rootModel.isSkipped(), "Root model must be marked as skipped");
        assertTrue(rootModel.getSubModels().isEmpty(), "Root should still have no sub‑models");
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} marks direct sub‑models as skipped.
     */
    @Test
    void deepMarkAsSkipped_WithDirectSubModels_ShouldMarkAllAsSkipped() {
        // Given: root model with two direct sub‑models
        Model child1 = new Model();
        child1.setTag("child1");
        Model child2 = new Model();
        child2.setTag("child2");
        rootModel.addSubModel(child1);
        rootModel.addSubModel(child2);
        // Ensure pre‑conditions
        assertFalse(rootModel.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        // When
        rootModel.deepMarkAsSkipped();
        // Then: root and both children must be skipped
        assertTrue(rootModel.isSkipped(), "Root must be skipped");
        assertTrue(child1.isSkipped(), "First child must be skipped");
        assertTrue(child2.isSkipped(), "Second child must be skipped");
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} works recursively on nested sub‑models.
     */
    @Test
    void deepMarkAsSkipped_WithNestedSubModels_ShouldMarkAllRecursively() {
        // Given: a hierarchy root -> level1 -> level2
        Model level1 = new Model();
        level1.setTag("level1");
        Model level2 = new Model();
        level2.setTag("level2");
        // Build the tree: root -> level1 -> level2
        rootModel.addSubModel(level1);
        level1.addSubModel(level2);
        // Pre‑condition checks
        assertFalse(rootModel.isSkipped());
        assertFalse(level1.isSkipped());
        assertFalse(level2.isSkipped());
        // When
        rootModel.deepMarkAsSkipped();
        // Then: every node in the hierarchy must be skipped
        assertTrue(rootModel.isSkipped(), "Root must be skipped");
        assertTrue(level1.isSkipped(), "Level‑1 node must be skipped");
        assertTrue(level2.isSkipped(), "Level‑2 node must be skipped");
    }

    /**
     * Verify that calling {@code deepMarkAsSkipped()} on a model that is already
     * marked as skipped does not change the state of its sub‑models (they become
     * skipped as usual).
     */
    @Test
    void deepMarkAsSkipped_AlreadySkipped_ShouldLeaveStateConsistent() {
        // Given: root already skipped and a child not skipped
        // mark root as skipped
        rootModel.markAsSkipped();
        Model child = new Model();
        rootModel.addSubModel(child);
        assertTrue(rootModel.isSkipped(), "Root should already be skipped");
        assertFalse(child.isSkipped(), "Child should initially be not skipped");
        // When
        rootModel.deepMarkAsSkipped();
        // Then: both remain/skipped as expected
        assertTrue(rootModel.isSkipped(), "Root stays skipped");
        assertTrue(child.isSkipped(), "Child becomes skipped");
    }

    /**
     * Single direct sub‑model scenario.
     */
    @Test
    void deepMarkAsSkipped_SingleSubModel_ShouldMarkRootAndChildSkipped() {
        Model sub = new Model();
        sub.setTag("singleChild");
        rootModel.addSubModel(sub);
        assertFalse(rootModel.isSkipped());
        assertFalse(sub.isSkipped());
        rootModel.deepMarkAsSkipped();
        assertTrue(rootModel.isSkipped(), "Root must be skipped");
        assertTrue(sub.isSkipped(), "Single child must be skipped");
        assertEquals(1, rootModel.getSubModels().size(), "Root should have exactly one sub‑model");
    }

    /**
     * Multiple direct sub‑models where one of them has its own child.
     */
    @Test
    void deepMarkAsSkipped_MultipleNestedSubModels_ShouldMarkAllRecursively() {
        Model child1 = new Model();
        child1.setTag("child1");
        Model child2 = new Model();
        child2.setTag("child2");
        Model grandChild = new Model();
        grandChild.setTag("grandChild");
        // Build hierarchy: root -> child1 -> grandChild
        //                 root -> child2
        rootModel.addSubModel(child1);
        rootModel.addSubModel(child2);
        child1.addSubModel(grandChild);
        // Pre‑conditions
        assertFalse(rootModel.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        assertFalse(grandChild.isSkipped());
        rootModel.deepMarkAsSkipped();
        // All nodes must be skipped
        assertTrue(rootModel.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
        assertTrue(grandChild.isSkipped());
        // Verify structure sizes
        assertEquals(2, rootModel.getSubModels().size(), "Root must have two direct sub‑models");
        assertEquals(1, child1.getSubModels().size(), "child1 must have one sub‑model (grandChild)");
        assertTrue(child2.getSubModels().isEmpty(), "child2 must have no sub‑models");
    }

    /**
     * Sub‑model already marked as handled should stay handled after being
     * skipped.
     */
    @Test
    void deepMarkAsSkipped_SubModelAlreadyHandled_ShouldRetainHandledFlag() {
        Model child = new Model();
        child.setTag("handledChild");
        // mark as handled but not skipped
        child.markAsHandled();
        rootModel.addSubModel(child);
        // Verify pre‑conditions
        assertFalse(rootModel.isSkipped());
        assertFalse(child.isSkipped());
        assertTrue(child.isHandled());
        rootModel.deepMarkAsSkipped();
        // Both become skipped, handled flag of child stays true
        assertTrue(rootModel.isSkipped(), "Root must be skipped");
        assertTrue(child.isSkipped(), "Child must be skipped");
        assertTrue(child.isHandled(), "Handled flag must be retained");
    }

    /**
     * Complex hierarchy with mixed handled/skipped states.
     */
    @Test
    void deepMarkAsSkipped_DeepHierarchyWithMixedStates_ShouldSkipAllAndPreserveHandled() {
        // level1A (has handled level2A)
        Model level1A = new Model();
        level1A.setTag("level1A");
        Model level2A = new Model();
        level2A.setTag("level2A");
        // already handled
        level2A.markAsHandled();
        // level1B (has untouched level2B)
        Model level1B = new Model();
        level1B.setTag("level1B");
        Model level2B = new Model();
        level2B.setTag("level2B");
        // Build tree
        rootModel.addSubModel(level1A);
        rootModel.addSubModel(level1B);
        level1A.addSubModel(level2A);
        level1B.addSubModel(level2B);
        // Preconditions
        assertFalse(rootModel.isSkipped());
        assertFalse(level1A.isSkipped());
        assertFalse(level1B.isSkipped());
        assertFalse(level2A.isSkipped());
        assertFalse(level2B.isSkipped());
        assertTrue(level2A.isHandled());
        assertFalse(level2B.isHandled());
        rootModel.deepMarkAsSkipped();
        // All nodes must be skipped
        assertTrue(rootModel.isSkipped());
        assertTrue(level1A.isSkipped());
        assertTrue(level1B.isSkipped());
        assertTrue(level2A.isSkipped());
        assertTrue(level2B.isSkipped());
        // Handled flag of level2A must stay true; level2B stays false
        assertTrue(level2A.isHandled(), "Previously handled node must stay handled");
        assertFalse(level2B.isHandled(), "Untouched node must remain not handled");
    }

    /**
     * Adding a {@code null} entry to the sub‑model list should cause a
     * {@link NullPointerException} when {@code deepMarkAsSkipped()} iterates.
     */
    @Test
    void deepMarkAsSkipped_NullSubModelEntry_ShouldThrowNPE() {
        // Directly manipulate the internal list to insert null (public API does not prevent it)
        rootModel.addSubModel(null);
        assertThrows(NullPointerException.class, () -> rootModel.deepMarkAsSkipped(), "Iterating over a null sub‑model must raise NPE");
    }

    /**
     * Cyclic model references lead to infinite recursion and eventually a
     * {@link StackOverflowError}.
     */
    @Test
    void deepMarkAsSkipped_CyclicModelReference_ShouldThrowStackOverflowError() {
        Model a = new Model();
        a.setTag("A");
        Model b = new Model();
        b.setTag("B");
        a.addSubModel(b);
        // creates a cycle A -> B -> A
        b.addSubModel(a);
        assertThrows(StackOverflowError.class, () -> a.deepMarkAsSkipped(), "Cyclic references should cause StackOverflowError");
    }

    /**
     * Sub‑class that overrides {@code getSubModels()} to return {@code null}
     * should cause a {@link NullPointerException} during recursion.
     */
    @Test
    void deepMarkAsSkipped_GetSubModelsOverriddenToNull_ShouldThrowNPE() {
        // Anonymous subclass overriding getSubModels()
        Model faultyModel = new Model() {

            @Override
            public java.util.List<Model> getSubModels() {
                // deliberately break the contract
                return null;
            }
        };
        faultyModel.setTag("faulty");
        assertThrows(NullPointerException.class, faultyModel::deepMarkAsSkipped, "Null return from getSubModels() must raise NPE");
    }
}