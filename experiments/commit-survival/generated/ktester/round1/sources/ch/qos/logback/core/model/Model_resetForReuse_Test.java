import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Model_resetForReuse_Test {

//     private Model root;

//     private Model child1;

//     private Model child2;

    /**
     * Helper class that tries to modify its parent while the parent is iterating over
     * its sub‑models. Used to verify that {@code resetForReuse()} throws a
     * {@link ConcurrentModificationException} when the underlying list is
     * structurally modified during iteration.
     */
//     class MaliciousModel extends Model {

//         private final Model parent;

//         MaliciousModel(Model parent) {
            this.parent = parent;
        }

//         @Override
//         public void resetForReuse() {
//             // While the parent is iterating over its subModels, add a new element
//             parent.subModels.add(new Model());
//             // Call super to keep the contract (though it will never be reached)
//             super.resetForReuse();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a small hierarchy:
        // root
        // ├─ child1
        // └─ child2
//         root = new Model();
//         child1 = new Model();
//         child2 = new Model();
        // Populate the hierarchy
        root.subModels.add(child1);
        root.subModels.add(child2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        root = null;
        child1 = null;
        child2 = null;
    }

    @Test
    void resetForReuse_resetsHandledAndSkippedOnRootAndSubModels() {
        // GIVEN: root and its sub‑models are marked as handled/skipped
        root.handled = true;
        root.skipped = true;
        child1.handled = true;
        child1.skipped = true;
        child2.handled = true;
        child2.skipped = true;
        // WHEN: resetForReuse is invoked on the root model
        root.resetForReuse();
        // THEN: all flags are cleared
        assertFalse(root.handled, "Root handled flag should be false after reset");
        assertFalse(root.skipped, "Root skipped flag should be false after reset");
        assertFalse(child1.handled, "Child1 handled flag should be false after reset");
        assertFalse(child1.skipped, "Child1 skipped flag should be false after reset");
        assertFalse(child2.handled, "Child2 handled flag should be false after reset");
        assertFalse(child2.skipped, "Child2 skipped flag should be false after reset");
    }

//     @Test
//     void resetForReuse_onModelWithoutSubModels_clearsOwnFlagsOnly() {
//         // GIVEN: a model with no sub‑models, flags set to true
//         Model solo = new Model();
//         solo.handled = true;
//         solo.skipped = true;
//         // WHEN: resetForReuse is called
//         solo.resetForReuse();
//         // THEN: its own flags are cleared and no exception is thrown
//         assertFalse(solo.handled, "Solo model handled flag should be false after reset");
//         assertFalse(solo.skipped, "Solo model skipped flag should be false after reset");
//     }

    @Test
    void resetForReuse_isIdempotent() {
        // GIVEN: a model hierarchy already in the reset state
        root.handled = false;
        root.skipped = false;
        child1.handled = false;
        child1.skipped = false;
        child2.handled = false;
        child2.skipped = false;
        // WHEN: resetForReuse is invoked multiple times
        root.resetForReuse();
        // second call should have no side‑effects
        root.resetForReuse();
        // THEN: flags remain false
        assertFalse(root.handled);
        assertFalse(root.skipped);
        assertFalse(child1.handled);
        assertFalse(child1.skipped);
        assertFalse(child2.handled);
        assertFalse(child2.skipped);
    }

//     @Test
//     void resetForReuse_noSubModels_clearsFlags() {
//         // Group: resetForReuse - no sub‑models
//         Model model = new Model();
//         // mark as handled & skipped via public API
//         model.markAsHandled();
//         model.markAsSkipped();
//         model.resetForReuse();
//         assertFalse(model.isHandled(), "Handled flag must be false after reset");
//         assertFalse(model.isSkipped(), "Skipped flag must be false after reset");
//     }

//     @Test
//     void resetForReuse_singleLevelSubModels_clearsAllFlags() {
//         // Group: resetForReuse - single level sub‑models
//         Model parent = new Model();
//         Model sub = new Model();
//         parent.subModels.add(sub);
//         parent.markAsHandled();
//         parent.markAsSkipped();
//         sub.markAsHandled();
//         sub.markAsSkipped();
//         parent.resetForReuse();
//         assertFalse(parent.isHandled(), "Parent handled flag must be false");
//         assertFalse(parent.isSkipped(), "Parent skipped flag must be false");
//         assertFalse(sub.isHandled(), "Sub handled flag must be false");
//         assertFalse(sub.isSkipped(), "Sub skipped flag must be false");
//     }

//     @Test
//     void resetForReuse_nestedSubModels_clearsAllLevels() {
//         // Group: resetForReuse - nested sub‑models
//         Model root = new Model();
//         Model child = new Model();
//         Model grandChild = new Model();
//         root.subModels.add(child);
//         child.subModels.add(grandChild);
//         // set all flags to true
//         root.markAsHandled();
//         root.markAsSkipped();
//         child.markAsHandled();
//         child.markAsSkipped();
//         grandChild.markAsHandled();
//         grandChild.markAsSkipped();
//         root.resetForReuse();
//         assertAll(() -> assertFalse(root.isHandled()), () -> assertFalse(root.isSkipped()), () -> assertFalse(child.isHandled()), () -> assertFalse(child.isSkipped()), () -> assertFalse(grandChild.isHandled()), () -> assertFalse(grandChild.isSkipped()));
//     }

//     @Test
//     void resetForReuse_alreadyReset_idempotent() {
//         // Group: resetForReuse - already reset (idempotent)
//         Model parent = new Model();
//         Model sub = new Model();
//         parent.subModels.add(sub);
//         // both are already false by default
//         // first call
//         parent.resetForReuse();
//         // second call – should stay false
//         parent.resetForReuse();
//         assertAll(() -> assertFalse(parent.isHandled()), () -> assertFalse(parent.isSkipped()), () -> assertFalse(sub.isHandled()), () -> assertFalse(sub.isSkipped()));
//     }

//     @Test
//     void resetForReuse_mixedFlagStates_allCleared() {
//         // Group: resetForReuse - mixed flag states
//         Model root = new Model();
//         Model subHandled = new Model();
//         Model subSkipped = new Model();
//         root.subModels.add(subHandled);
//         root.subModels.add(subSkipped);
//         // root: both true
//         root.markAsHandled();
//         root.markAsSkipped();
//         // subHandled: only handled
//         subHandled.markAsHandled();
//         // subSkipped: only skipped
//         subSkipped.markAsSkipped();
//         root.resetForReuse();
//         assertAll(() -> assertFalse(root.isHandled()), () -> assertFalse(root.isSkipped()), () -> assertFalse(subHandled.isHandled()), () -> assertFalse(subHandled.isSkipped()), () -> assertFalse(subSkipped.isHandled()), () -> assertFalse(subSkipped.isSkipped()));
//     }

//     @Test
//     void resetForReuse_largeNumberOfSubModels_allCleared() {
//         // Group: resetForReuse - large number of sub‑models
//         Model root = new Model();
//         List<Model> allSubs = new ArrayList<>();
//         // deterministic seed
//         Random rnd = new Random(0);
//         for (int i = 0; i < 100; i++) {
//             Model m = new Model();
//             // random combination of flags
//             if (rnd.nextBoolean())
//                 m.markAsHandled();
//             if (rnd.nextBoolean())
//                 m.markAsSkipped();
//             root.subModels.add(m);
//             allSubs.add(m);
//         }
//         root.resetForReuse();
//         assertFalse(root.isHandled(), "Root handled flag must be false");
//         assertFalse(root.isSkipped(), "Root skipped flag must be false");
//         boolean allClear = allSubs.stream().allMatch(m -> !m.isHandled() && !m.isSkipped());
//         assertTrue(allClear, "All sub‑models must have flags cleared");
//     }

//     @Test
//     void resetForReuse_nullSubModelsList_throwsNPE() throws Exception {
//         // Group: resetForReuse - null subModels list
//         Model model = new Model();
//         // Use reflection to set the package‑private field to null
//         Field f = Model.class.getDeclaredField("subModels");
//         f.setAccessible(true);
//         f.set(model, null);
//         assertThrows(NullPointerException.class, model::resetForReuse, "resetForReuse should throw NPE when subModels is null");
//     }

//     @Test
//     void resetForReuse_subModelsContainsNullElement_throwsNPE() {
//         // Group: resetForReuse - subModels contains null element
//         Model parent = new Model();
//         // directly add a null entry
//         parent.subModels.add(null);
//         assertThrows(NullPointerException.class, parent::resetForReuse, "Iterating over a null element should cause NPE");
//     }

//     @Test
//     @Disabled("Running this test would exhaust the JVM stack on most CI agents.")
//     void resetForReuse_deepRecursion_causesStackOverflowError() {
//         // Group: resetForReuse - deep recursion causing StackOverflowError
//         final int depth = 10000;
//         Model root = new Model();
//         Model current = root;
//         for (int i = 0; i < depth; i++) {
//             Model next = new Model();
//             current.subModels.add(next);
//             current = next;
//         }
//         assertThrows(StackOverflowError.class, root::resetForReuse, "Deep recursion should overflow the stack");
//     }

//     @Test
//     void resetForReuse_concurrentModification_throwsCME() {
//         // Group: resetForReuse - concurrent modification during iteration
//         Model parent = new Model();
//         MaliciousModel child = new MaliciousModel(parent);
//         parent.subModels.add(child);
//         assertThrows(ConcurrentModificationException.class, parent::resetForReuse, "Modifying the list during iteration must raise CME");
//     }
}