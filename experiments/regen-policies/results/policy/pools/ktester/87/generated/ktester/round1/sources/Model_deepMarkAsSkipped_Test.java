package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;
import java.util.List;

class Model_deepMarkAsSkipped_Test {

    /**
     * Verify that {@code deepMarkAsSkipped()} marks the root model as skipped
     * when there are no sub‑models.
     */
    @Test
    void deepMarkAsSkipped_NoSubModels_MarksRootAsSkipped() {
        // given
        Model root = new Model();
        // pre‑condition: root is not skipped
        assertFalse(root.isSkipped(), "Root should start as not skipped");
        // when
        root.deepMarkAsSkipped();
        // then
        assertTrue(root.isSkipped(), "Root must be marked as skipped");
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} recursively marks all nested
     * sub‑models as skipped.
     */
    @Test
    void deepMarkAsSkipped_WithNestedSubModels_AllMarkedSkipped() {
        // given
        Model root = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        Model grandChild = new Model();
        // build hierarchy: root -> [child1, child2]; child2 -> [grandChild]
        root.addSubModel(child1);
        root.addSubModel(child2);
        child2.addSubModel(grandChild);
        // sanity checks before execution
        assertAll(() -> assertFalse(root.isSkipped()), () -> assertFalse(child1.isSkipped()), () -> assertFalse(child2.isSkipped()), () -> assertFalse(grandChild.isSkipped()));
        // when
        root.deepMarkAsSkipped();
        // then
        assertAll(() -> assertTrue(root.isSkipped(), "Root should be skipped"), () -> assertTrue(child1.isSkipped(), "First level child should be skipped"), () -> assertTrue(child2.isSkipped(), "Second level child should be skipped"), () -> assertTrue(grandChild.isSkipped(), "Nested grand‑child should be skipped"));
    }

    /**
     * Ensure that {@code deepMarkAsSkipped()} does not alter the {@code handled}
     * flag – it only affects the {@code skipped} flag.
     */
    @Test
    void deepMarkAsSkipped_DoesNotChangeHandledFlag() {
        // given
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);
        // manually set handled flag via public API (if any). Since there is no
        // public setter, we rely on the default value (false) and the fact that
        // deepMarkAsSkipped should not call markAsHandled().
        assertFalse(root.isHandled(), "Root should start as not handled");
        assertFalse(child.isHandled(), "Child should start as not handled");
        // when
        root.deepMarkAsSkipped();
        // then
        assertAll(() -> assertTrue(root.isSkipped()), () -> assertTrue(child.isSkipped()), () -> assertFalse(root.isHandled(), "Handled flag must stay unchanged"), () -> assertFalse(child.isHandled(), "Handled flag must stay unchanged"));
    }

    /**
     * Idempotence test: when the model is already skipped and has no sub‑models,
     * calling {@code deepMarkAsSkipped()} leaves the state unchanged.
     */
    @Test
    void deepMarkAsSkipped_NoSubModels_AlreadySkipped_Idempotent() {
        // given
        Model root = new Model();
        // set the flag beforehand
        root.markAsSkipped();
        assertTrue(root.isSkipped(), "Pre‑condition: root already skipped");
        // when
        root.deepMarkAsSkipped();
        // then
        assertTrue(root.isSkipped(), "Root should remain skipped");
        assertTrue(root.getSubModels().isEmpty(), "Sub‑model list must stay empty");
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} propagates the skipped flag to a
     * single direct sub‑model.
     */
    @Test
    void deepMarkAsSkipped_SingleSubModel_PropagatesSkipped() {
        // given
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);
        assertAll(() -> assertFalse(root.isSkipped()), () -> assertFalse(child.isSkipped()), () -> assertEquals(1, root.getSubModels().size()));
        // when
        root.deepMarkAsSkipped();
        // then
        assertAll(() -> assertTrue(root.isSkipped()), () -> assertTrue(child.isSkipped()), () -> assertEquals(1, root.getSubModels().size(), "The hierarchy size must not change"));
    }

    /**
     * Verify recursive propagation through a deeper hierarchy (2 children,
     * each with 2 children → total 7 models).
     */
    @Test
    void deepMarkAsSkipped_MultipleNested_SubModels_AllSkipped() {
        // given
        Model root = new Model();
        Model childA = new Model();
        Model childB = new Model();
        Model a1 = new Model();
        Model a2 = new Model();
        Model b1 = new Model();
        Model b2 = new Model();
        // build the tree
        root.addSubModel(childA);
        root.addSubModel(childB);
        childA.addSubModel(a1);
        childA.addSubModel(a2);
        childB.addSubModel(b1);
        childB.addSubModel(b2);
        // sanity checks
        assertAll(() -> assertFalse(root.isSkipped()), () -> assertFalse(childA.isSkipped()), () -> assertFalse(childB.isSkipped()), () -> assertFalse(a1.isSkipped()), () -> assertFalse(a2.isSkipped()), () -> assertFalse(b1.isSkipped()), () -> assertFalse(b2.isSkipped()));
        // when
        root.deepMarkAsSkipped();
        // then – every node must be skipped while the structure stays unchanged
        assertAll(() -> assertTrue(root.isSkipped()), () -> assertTrue(childA.isSkipped()), () -> assertTrue(childB.isSkipped()), () -> assertTrue(a1.isSkipped()), () -> assertTrue(a2.isSkipped()), () -> assertTrue(b1.isSkipped()), () -> assertTrue(b2.isSkipped()), () -> assertEquals(2, root.getSubModels().size()), () -> assertEquals(2, childA.getSubModels().size()), () -> assertEquals(2, childB.getSubModels().size()));
    }

    /**
     * Idempotence when a descendant is already skipped.
     */
    @Test
    void deepMarkAsSkipped_AlreadySkippedSubModel_NoStateChange() {
        // given
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);
        // child already skipped
        child.markAsSkipped();
        assertAll(() -> assertFalse(root.isSkipped()), () -> assertTrue(child.isSkipped()));
        // when
        root.deepMarkAsSkipped();
        // then
        assertAll(() -> assertTrue(root.isSkipped()), () -> assertTrue(child.isSkipped()), () -> assertEquals(1, root.getSubModels().size()));
    }

    /**
     * Verify that a {@code null} entry inside the sub‑model list triggers a
     * {@link NullPointerException} when {@code deepMarkAsSkipped()} attempts to
     * recurse into it.
     */
    @Test
    void deepMarkAsSkipped_NullSubModel_ThrowsNPE() throws Exception {
        // given
        Model root = new Model();
        // Use reflection to inject a null element into the internal list.
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> internalList = (List<Model>) subModelsField.get(root);
        // now the list contains a null entry
        internalList.add(null);
        // when / then
        Executable call = root::deepMarkAsSkipped;
        assertThrows(NullPointerException.class, call, "deepMarkAsSkipped should throw NPE when encountering a null sub‑model");
    }

    /**
     * Ensure that {@code deepMarkAsSkipped()} does not alter the {@code handled}
     * flag – it only affects the {@code skipped} flag.
     */
    @Test
    void deepMarkAsSkipped_DoesNotChangeHandledFlag_Original() {
        // given
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);
        // manually set handled flag via public API (if any). Since there is no
        // public setter, we rely on the default value (false) and the fact that
        // deepMarkAsSkipped should not call markAsHandled().
        assertFalse(root.isHandled(), "Root should start as not handled");
        assertFalse(child.isHandled(), "Child should start as not handled");
        // when
        root.deepMarkAsSkipped();
        // then
        assertAll(() -> assertTrue(root.isSkipped()), () -> assertTrue(child.isSkipped()), () -> assertFalse(root.isHandled(), "Handled flag must stay unchanged"), () -> assertFalse(child.isHandled(), "Handled flag must stay unchanged"));
    }
}
