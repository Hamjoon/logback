package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class Model_addSubModel_Test {

    /**
     * The model that will act as the parent in the tests.
     */
    private Model parentModel;

    /**
     * A child model used in the basic addition test.
     */
    private Model childModel;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh parent and child model.
        parentModel = new Model();
        childModel = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        parentModel = null;
        childModel = null;
    }

    @Test
    @DisplayName("addSubModel adds a single child model")
    void shouldAddSingleSubModel() {
        // given
        assertTrue(parentModel.getSubModels().isEmpty(), "Parent model should start with an empty sub‑model list");
        // when
        parentModel.addSubModel(childModel);
        // then
        List<Model> subs = parentModel.getSubModels();
        assertEquals(1, subs.size(), "Sub‑model list should contain exactly one element");
        assertSame(childModel, subs.get(0), "The stored sub‑model should be the same instance that was added");
    }

    @Test
    @DisplayName("addSubModel preserves insertion order for multiple children")
    void shouldPreserveInsertionOrder() {
        // given
        Model first = new Model();
        Model second = new Model();
        Model third = new Model();
        // when
        parentModel.addSubModel(first);
        parentModel.addSubModel(second);
        parentModel.addSubModel(third);
        // then
        List<Model> subs = parentModel.getSubModels();
        assertEquals(3, subs.size(), "Three sub‑models should have been added");
        assertSame(first, subs.get(0), "First added model should be at index 0");
        assertSame(second, subs.get(1), "Second added model should be at index 1");
        assertSame(third, subs.get(2), "Third added model should be at index 2");
    }

    @Test
    @DisplayName("addSubModel allows adding the same instance multiple times")
    void shouldAllowDuplicateReferences() {
        // given
        Model duplicate = new Model();
        // when
        parentModel.addSubModel(duplicate);
        // add the same reference again
        parentModel.addSubModel(duplicate);
        // then
        List<Model> subs = parentModel.getSubModels();
        assertEquals(2, subs.size(), "Two entries should be present even if they reference the same object");
        assertSame(duplicate, subs.get(0));
        assertSame(duplicate, subs.get(1));
    }

    @Test
    @DisplayName("addSubModel accepts null without throwing")
    void shouldAcceptNullSubModel() {
        // given
        assertTrue(parentModel.getSubModels().isEmpty());
        // when
        parentModel.addSubModel(null);
        // then
        List<Model> subs = parentModel.getSubModels();
        assertEquals(1, subs.size(), "List should contain one element after adding null");
        assertNull(subs.get(0), "The stored element should be null");
    }

    @Test
    @DisplayName("addSubModel does not affect other Model instances")
    void shouldNotAffectOtherModels() {
        // given
        Model otherParent = new Model();
        Model otherChild = new Model();
        // when
        parentModel.addSubModel(childModel);
        otherParent.addSubModel(otherChild);
        // then
        assertEquals(1, parentModel.getSubModels().size(), "Original parent should have exactly one sub‑model");
        assertEquals(1, otherParent.getSubModels().size(), "Other parent should also have exactly one sub‑model");
        assertSame(childModel, parentModel.getSubModels().get(0));
        assertSame(otherChild, otherParent.getSubModels().get(0));
    }

    @Test
    @DisplayName("addSubModel stores a model that already has its own sub‑models")
    void shouldAddModelWithExistingChildrenUnchanged() {
        // given: a model that already contains its own children
        Model modelWithChildren = new Model();
        Model innerChild1 = new Model();
        Model innerChild2 = new Model();
        modelWithChildren.addSubModel(innerChild1);
        modelWithChildren.addSubModel(innerChild2);
        assertEquals(2, modelWithChildren.getSubModels().size(), "Pre‑condition: modelWithChildren must have two inner children");
        // when
        parentModel.addSubModel(modelWithChildren);
        // then
        List<Model> parentSubs = parentModel.getSubModels();
        assertEquals(1, parentSubs.size(), "Parent should have exactly one sub‑model after addition");
        assertSame(modelWithChildren, parentSubs.get(0), "Stored reference should be the same instance");
        // Ensure the inner list of the added model is untouched
        List<Model> innerSubs = modelWithChildren.getSubModels();
        assertEquals(2, innerSubs.size(), "The added model's own sub‑models should remain unchanged");
        assertSame(innerChild1, innerSubs.get(0));
        assertSame(innerChild2, innerSubs.get(1));
    }

    @Test
    @DisplayName("addSubModel allows a model to reference itself (self‑loop)")
    void shouldAllowSelfReference() {
        // given
        assertTrue(parentModel.getSubModels().isEmpty(), "Parent should start with an empty sub‑model list");
        // when: add the parent to itself
        parentModel.addSubModel(parentModel);
        // then
        List<Model> subs = parentModel.getSubModels();
        assertEquals(1, subs.size(), "List should contain one element after self‑addition");
        assertSame(parentModel, subs.get(0), "The stored element should be the same instance (self reference)");
    }
}
