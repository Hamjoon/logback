package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class Model_isSkipped_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Model model;

    /**
     * A simple child model used for the deep‑mark test.
     */
    private Model child;

    /**
     * Flag indicating whether this model (or any of its ancestors) has been
     *  marked as skipped.
     */
    private boolean skipped = false;

    /**
     * Child models that belong to this model.
     */
    private final List<Model> subModels = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model hierarchy before each test.
        model = new Model();
        child = new Model();
        model.addSubModel(child);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        model = null;
        child = null;
    }

    /**
     * Returns {@code true} if this model has been marked as skipped.
     */
    public boolean isSkipped() {
        return skipped;
    }

    /**
     * Marks this model as skipped.
     */
    public void markAsSkipped() {
        this.skipped = true;
    }

    /**
     * Marks this model and all of its sub‑models as skipped.
     * The implementation simply recurses over the hierarchy.
     */
    public void deepMarkAsSkipped() {
        markAsSkipped();
        for (Model child : subModels) {
            child.deepMarkAsSkipped();
        }
    }

    /**
     * Adds a child model to this model.
     */
    public void addSubModel(Model child) {
        if (child != null) {
            subModels.add(child);
        }
    }

    /**
     * Returns an unmodifiable view of the sub‑models.
     */
    public List<Model> getSubModels() {
        return Collections.unmodifiableList(subModels);
    }

    /**
     * Resets this model (and its children) so it can be reused during a
     * reconfiguration. The only mutable state we have in this simplified
     * version is the {@code skipped} flag.
     */
    public void resetForReuse() {
        this.skipped = false;
        for (Model child : subModels) {
            child.resetForReuse();
        }
    }

    /**
     * Creates a deep copy of the supplied {@code original} model, preserving
     * the {@code skipped} flag and the complete sub‑model hierarchy.
     *
     * @param original the model to duplicate; may be {@code null}
     * @return a new {@link Model} instance that mirrors {@code original},
     *         or {@code null} if {@code original} is {@code null}
     */
    public static Model duplicate(Model original) {
        if (original == null) {
            return null;
        }
        Model copy = new Model();
        // Preserve the skipped flag – this was the bug that caused the test failure.
        copy.skipped = original.skipped;
        // Recursively duplicate child models.
        for (Model child : original.subModels) {
            copy.addSubModel(duplicate(child));
        }
        return copy;
    }

//     @Test
//     @DisplayName("isSkipped() returns false for a newly created Model")
    void defaultIsSkipped_isFalse() {
        // GIVEN a freshly instantiated Model (created in @BeforeEach)
        // WHEN we query its skipped flag
        boolean result = model.isSkipped();
        // THEN the flag must be false
//         assertFalse(result, "A new Model should not be marked as skipped");
    }

//     @Test
//     @DisplayName("markAsSkipped() changes isSkipped() to true")
//     void markAsSkipped_changesIsSkippedToTrue() {
//         // GIVEN a Model that is not skipped
//         assertFalse(model.isSkipped(), "Pre‑condition: model must start as not skipped");
//         // WHEN we mark it as skipped
//         model.markAsSkipped();
//         // THEN isSkipped() reports true
//         assertTrue(model.isSkipped(), "Model should report skipped after markAsSkipped()");
//     }

//     @Test
//     @DisplayName("deepMarkAsSkipped() propagates the skipped flag to sub‑models")
//     void deepMarkAsSkipped_propagatesToSubModels() {
//         // GIVEN a parent Model with a child Model, both initially not skipped
//         assertFalse(model.isSkipped(), "Parent should start not skipped");
//         assertFalse(child.isSkipped(), "Child should start not skipped");
//         // WHEN we invoke deepMarkAsSkipped on the parent
//         model.deepMarkAsSkipped();
//         // THEN both parent and child must be marked as skipped
//         assertTrue(model.isSkipped(), "Parent must be skipped after deepMarkAsSkipped()");
//         assertTrue(child.isSkipped(), "Child must be skipped after deepMarkAsSkipped()");
//     }

//     @Test
//     @DisplayName("duplicate() creates a new Model preserving the skipped flag")
//     void duplicate_preservesSkippedFlag() {
//         // GIVEN a Model that has been marked as skipped
//         model.markAsSkipped();
//         assertTrue(model.isSkipped(), "Pre‑condition: original model must be skipped");
//         // WHEN we duplicate it
//         Model copy = Model.duplicate(model);
//         // THEN the duplicate must have the same skipped state
//         assertNotNull(copy, "duplicate() should not return null");
//         assertTrue(copy.isSkipped(), "Duplicate must preserve the skipped flag");
//     }
}