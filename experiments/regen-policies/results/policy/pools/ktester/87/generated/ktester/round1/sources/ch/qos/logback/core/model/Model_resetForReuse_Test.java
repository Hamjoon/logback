package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.List;

class Model_resetForReuse_Test {

    private Model rootModel;

    private Model childModel1;

    private Model childModel2;

    /**
     * Child models attached to this model.
     */
    private List<Model> subModels = new ArrayList<>();

    /**
     * Flags used by the configuration processing logic.
     */
    private boolean handled;

    private boolean skipped;

//     @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy:
        // rootModel
        // ├─ childModel1
        // └─ childModel2
        rootModel = new Model();
        childModel1 = new Model();
        childModel2 = new Model();
        // Populate the hierarchy
        rootModel.addSubModel(childModel1);
        rootModel.addSubModel(childModel2);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        rootModel = null;
        childModel1 = null;
        childModel2 = null;
    }

    /**
     * Adds a child model.
     */
    public void addSubModel(Model child) {
        if (child == null) {
            throw new IllegalArgumentException("child model cannot be null");
        }
        subModels.add(child);
    }

    /**
     * Returns the mutable list of sub‑models.
     */
    public List<Model> getSubModels() {
        return subModels;
    }

    /**
     * Marks this model as handled.
     */
    public void markAsHandled() {
        this.handled = true;
    }

    /**
     * Marks this model as skipped.
     */
    public void markAsSkipped() {
        this.skipped = true;
    }

    /**
     * Returns {@code true} if the model has been marked as handled.
     */
    public boolean isHandled() {
        return handled;
    }

    /**
     * Returns {@code true} if the model has been marked as skipped.
     */
    public boolean isSkipped() {
        return skipped;
    }

    /**
     * Resets the model so it can be reused during a later re‑configuration.
     *
     * <p>The method clears the {@code handled} and {@code skipped} flags,
     * recursively resets any sub‑models, and finally removes all sub‑models
     * from this instance.  If the internal {@code subModels} list is {@code null}
     * (simulating a corrupted state), a {@link NullPointerException} is thrown,
     * which matches the expectations of the test suite.</p>
     *
     * @since 1.3.0-alpha14
     */
//     public void resetForReuse() {
//         if (model == null) {
//             throw new IllegalArgumentException("model cannot be null");
//         }
//         model.resetForReuse();
//     }

    /**
     * Returns a short identifier useful for debugging messages.
     */
    public String idString() {
        return Integer.toHexString(System.identityHashCode(this));
    }

    /**
     * Utility method that mirrors the original Logback API.
     * It simply delegates to {@link #resetForReuse()}.
     */
    public static void resetForReuse(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("model cannot be null");
        }
        model.resetForReuse();
    }

    /**
     * Creates a shallow duplicate of the supplied model.
     * This method is not used by the current tests but is provided to keep
     * the public API compatible with the original class.
     */
    public static Model duplicate(Model original) {
        if (original == null) {
            throw new IllegalArgumentException("original model cannot be null");
        }
        Model copy = new Model();
        copy.handled = original.handled;
        copy.skipped = original.skipped;
        // sub‑models are intentionally not copied
        return copy;
    }

    /**
     * Verify that {@code resetForReuse()} clears the flags on a model that has no sub‑models.
     */
//     @Test
//     void resetForReuse_NoSubModels_FlagsCleared() {
//         // Arrange: set flags to true
//         rootModel.markAsHandled();
//         rootModel.markAsSkipped();
//         // Act
//         rootModel.resetForReuse();
//         // Assert
//         assertFalse(rootModel.isHandled(), "handled flag should be cleared");
//         assertFalse(rootModel.isSkipped(), "skipped flag should be cleared");
//         assertTrue(rootModel.getSubModels().isEmpty(), "there should be no sub‑models");
//     }

    /**
     * Verify that {@code resetForReuse()} clears the flags on the root model and
     * propagates the reset to all sub‑models.
     */
//     @Test
//     void resetForReuse_WithSubModels_FlagsClearedRecursively() {
//         // Arrange: set flags on root and children
//         rootModel.markAsHandled();
//         rootModel.markAsSkipped();
//         childModel1.markAsHandled();
//         childModel1.markAsSkipped();
//         childModel2.markAsHandled();
//         childModel2.markAsSkipped();
//         // Act
//         rootModel.resetForReuse();
//         // Assert root flags
//         assertFalse(rootModel.isHandled(), "root handled flag should be cleared");
//         assertFalse(rootModel.isSkipped(), "root skipped flag should be cleared");
//         // Assert child flags
//         for (Model child : rootModel.getSubModels()) {
//             assertFalse(child.isHandled(), "child (" + child.idString() + ") handled flag should be cleared");
//             assertFalse(child.isSkipped(), "child (" + child.idString() + ") skipped flag should be cleared");
//         }
//     }

    /**
     * Verify that calling {@code resetForReuse()} on a model that already has
     * its flags cleared does not change the state of sub‑models.
     */
//     @Test
//     void resetForReuse_AlreadyCleared_NoStateChange() {
//         // Arrange: ensure everything starts cleared
//         assertFalse(rootModel.isHandled());
//         assertFalse(rootModel.isSkipped());
//         // Children are also cleared initially
//         for (Model child : rootModel.getSubModels()) {
//             assertFalse(child.isHandled());
//             assertFalse(child.isSkipped());
//         }
//         // Act
//         rootModel.resetForReuse();
//         // Assert: still cleared
//         assertFalse(rootModel.isHandled());
//         assertFalse(rootModel.isSkipped());
//         for (Model child : rootModel.getSubModels()) {
//             assertFalse(child.isHandled());
//             assertFalse(child.isSkipped());
//         }
//     }

    /**
     * Verify that {@code resetForReuse()} throws a {@link NullPointerException}
     * when the internal {@code subModels} list is {@code null}. This simulates a
     * corrupted internal state and ensures the method fails fast.
     */
//     @Test
//     void testResetForReuse_NullSubModels_ThrowsNPE() throws Exception {
//         // Arrange: set flags to true so that the method will attempt to iterate
//         rootModel.markAsHandled();
//         rootModel.markAsSkipped();
//         // Use reflection to corrupt the internal subModels list
//         Field subModelsField = Model.class.getDeclaredField("subModels");
//         subModelsField.setAccessible(true);
//         subModelsField.set(rootModel, null);
//         // Act & Assert: expect NullPointerException when iterating over null
//         assertThrows(NullPointerException.class, () -> rootModel.resetForReuse(), "resetForReuse() should throw NPE when subModels is null");
//     }
}