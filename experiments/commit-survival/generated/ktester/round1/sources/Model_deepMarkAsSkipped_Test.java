package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class Model_deepMarkAsSkipped_Test {

    /**
     * Root model used in the tests.
     */
    private Model rootModel;

    @BeforeEach
    void setupBeforeEach() {
        // Build a small hierarchy:
        // root
        // ├─ child1
        // │   └─ grandChild1
        // └─ child2
        rootModel = createModel("root");
        Model child1 = createModel("child1");
        Model child2 = createModel("child2");
        Model grandChild1 = createModel("grandChild1");
        // Assemble the tree
        child1.addSubModel(grandChild1);
        rootModel.addSubModel(child1);
        rootModel.addSubModel(child2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the garbage collector in long test suites.
        rootModel = null;
    }

    /**
     * A simple helper that creates a model with the given tag (for readability).
     */
    private Model createModel(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    /**
     * Recursively collects the supplied model and all of its descendants.
     *
     * @param root the model from which to start the collection
     * @return a list containing the root and every sub‑model reachable from it
     */
    private List<Model> collectAllModels(Model root) {
        List<Model> result = new ArrayList<>();
        collectRecursive(root, result);
        return result;
    }

    private void collectRecursive(Model current, List<Model> accumulator) {
        accumulator.add(current);
        for (Model child : current.getSubModels()) {
            collectRecursive(child, accumulator);
        }
    }

    @Test
    @DisplayName("deepMarkAsSkipped() on a model without sub‑models marks only the root as skipped")
    void deepMarkAsSkipped_SingleModel() {
        Model single = createModel("single");
        assertFalse(single.isSkipped(), "Pre‑condition: model must not be skipped");
        single.deepMarkAsSkipped();
        assertTrue(single.isSkipped(), "Root model should be marked as skipped");
        assertTrue(single.getSubModels().isEmpty(), "No sub‑models should exist");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() propagates the skipped flag to all nested sub‑models")
    void deepMarkAsSkipped_PropagatesToSubModels() {
        // Verify pre‑conditions
        List<Model> allModels = collectAllModels(rootModel);
        allModels.forEach(m -> assertFalse(m.isSkipped(), "Pre‑condition: model '" + m.getTag() + "' must not be skipped"));
        // Act
        rootModel.deepMarkAsSkipped();
        // Assert that every model in the hierarchy is now skipped
        allModels.forEach(m -> assertTrue(m.isSkipped(), "Model '" + m.getTag() + "' should be marked as skipped after deepMarkAsSkipped()"));
    }

    @Test
    @DisplayName("Parent with a single direct sub‑model: both become skipped")
    void deepMarkAsSkipped_SingleChild() {
        Model parent = createModel("parent");
        Model child = createModel("child");
        parent.addSubModel(child);
        // Preconditions
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped(), "Parent should be skipped");
        assertTrue(child.isSkipped(), "Child should be skipped");
        assertEquals(1, parent.getSubModels().size(), "Parent should still have exactly one sub‑model");
    }

    @Test
    @DisplayName("Four‑level hierarchy: deepMarkAsSkipped() marks every level")
    void deepMarkAsSkipped_FourLevelHierarchy() {
        Model level0 = createModel("level0");
        Model level1 = createModel("level1");
        Model level2 = createModel("level2");
        Model level3 = createModel("level3");
        level2.addSubModel(level3);
        level1.addSubModel(level2);
        level0.addSubModel(level1);
        List<Model> all = collectAllModels(level0);
        all.forEach(m -> assertFalse(m.isSkipped()));
        level0.deepMarkAsSkipped();
        all.forEach(m -> assertTrue(m.isSkipped(), "Model '" + m.getTag() + "' should be skipped"));
    }

    @Test
    @DisplayName("Handled flag is preserved after deepMarkAsSkipped()")
    void deepMarkAsSkipped_HandledFlagPreserved() {
        Model parent = createModel("parent");
        Model child = createModel("child");
        parent.addSubModel(child);
        // Mark parent as handled before the call
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(child.isHandled());
        parent.deepMarkAsSkipped();
        // Both should be skipped, but handled flags unchanged
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(parent.isHandled(), "Parent's handled flag must stay true");
        assertFalse(child.isHandled(), "Child's handled flag must stay false");
    }

    @Test
    @DisplayName("Mixed state tree: some nodes already handled or skipped")
    void deepMarkAsSkipped_MixedState() {
        Model root = createModel("root");
        Model child = createModel("child");
        Model grandChild = createModel("grandChild");
        root.addSubModel(child);
        child.addSubModel(grandChild);
        // Set up mixed initial state
        // handled, not skipped
        root.markAsHandled();
        // already skipped, not handled
        child.markAsSkipped();
        // handled, not skipped
        grandChild.markAsHandled();
        // Verify initial conditions
        assertTrue(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isHandled());
        assertFalse(grandChild.isSkipped());
        // Act
        root.deepMarkAsSkipped();
        // All must be skipped, handled flags unchanged
        assertTrue(root.isSkipped());
        assertTrue(root.isHandled());
        assertTrue(child.isSkipped());
        assertFalse(child.isHandled());
        assertTrue(grandChild.isSkipped());
        assertTrue(grandChild.isHandled());
    }

    @Test
    @DisplayName("Properties (tag, bodyText, lineNumber) remain unchanged after deepMarkAsSkipped()")
    void deepMarkAsSkipped_PropertiesUnchanged() {
        Model model = createModel("myTag");
        model.addText("some body");
        model.setLineNumber(42);
        // Capture original values
        String originalTag = model.getTag();
        String originalBody = model.getBodyText();
        int originalLine = model.getLineNumber();
        model.deepMarkAsSkipped();
        assertEquals(originalTag, model.getTag(), "Tag must stay unchanged");
        assertEquals(originalBody, model.getBodyText(), "Body text must stay unchanged");
        assertEquals(originalLine, model.getLineNumber(), "Line number must stay unchanged");
        assertTrue(model.isSkipped(), "Model must be marked as skipped");
    }

    @Test
    @DisplayName("Idempotent second call: state does not change after the first deepMarkAsSkipped()")
    void deepMarkAsSkipped_IdempotentSecondCall() {
        // Build a small tree
        Model root = createModel("root");
        Model child = createModel("child");
        root.addSubModel(child);
        // First invocation
        root.deepMarkAsSkipped();
        // Capture snapshot after first call
        Model afterFirst = Model.duplicate(root);
        // (duplicate creates a deep copy – assuming implementation does so)
        // Second invocation (should be idempotent)
        root.deepMarkAsSkipped();
        // Capture snapshot after second call
        Model afterSecond = Model.duplicate(root);
        // Verify equality and unchanged flags
        assertEquals(afterFirst, afterSecond, "Model tree should be equal after second call");
        assertTrue(afterSecond.isSkipped(), "Root must still be skipped");
        assertTrue(afterSecond.getSubModels().get(0).isSkipped(), "Child must still be skipped");
        assertEquals(afterFirst.isHandled(), afterSecond.isHandled(), "Handled flag must be unchanged");
        assertEquals(afterFirst.getTag(), afterSecond.getTag(), "Tag must be unchanged");
    }

    @Test
    @DisplayName("Branching tree: each branch and its child become skipped")
    void deepMarkAsSkipped_BranchingTree() {
        Model root = createModel("root");
        Model childA = createModel("childA");
        Model childB = createModel("childB");
        Model childA1 = createModel("childA1");
        Model childB1 = createModel("childB1");
        childA.addSubModel(childA1);
        childB.addSubModel(childB1);
        root.addSubModel(childA);
        root.addSubModel(childB);
        // Preconditions
        List<Model> all = collectAllModels(root);
        all.forEach(m -> assertFalse(m.isSkipped()));
        root.deepMarkAsSkipped();
        // All nodes must be skipped and hierarchy unchanged
        all.forEach(m -> assertTrue(m.isSkipped()));
        assertEquals(2, root.getSubModels().size());
        assertEquals(1, childA.getSubModels().size());
        assertEquals(1, childB.getSubModels().size());
    }

    @Test
    @DisplayName("Null entry in subModels list leads to NullPointerException")
    void deepMarkAsSkipped_NullSubModel_NPE() throws Exception {
        Model parent = createModel("parent");
        // Use reflection to inject a null entry into the private subModels list
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> subModels = (List<Model>) subModelsField.get(parent);
        // now the list contains a null element
        subModels.add(null);
        // Expect NPE when recursion reaches the null entry
        assertThrows(NullPointerException.class, parent::deepMarkAsSkipped, "deepMarkAsSkipped() should throw NPE when encountering a null sub‑model");
    }
}
