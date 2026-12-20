package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Model_getSubModels_Test {

    private Model parentModel;

    private Model childModel1;

    private Model childModel2;

    private Model childModel3;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh parent model for each test.
        parentModel = new Model();
        // Child models that can be added to the parent.
        childModel1 = new Model();
        childModel2 = new Model();
        childModel3 = new Model();
        // Give the children distinct tags so that their {@code idString()} is recognisable
        // (the actual value is not asserted in the tests, but it helps debugging).
        childModel1.setTag("child-1");
        childModel2.setTag("child-2");
        childModel3.setTag("child-3");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC (not strictly required).
        parentModel = null;
        childModel1 = null;
        childModel2 = null;
        childModel3 = null;
    }

    /**
     * Supplies different collections of child models for the parameterized test.
     */
    private static Stream<List<Model>> provideChildLists() {
        // The Model class has a public no‑arg constructor, so we can create instances here.
        // In the real test suite the same instances are created in @BeforeEach; for the
        // static provider we create fresh ones.
        Model c1 = new Model();
        c1.setTag("child-1");
        Model c2 = new Model();
        c2.setTag("child-2");
        Model c3 = new Model();
        c3.setTag("child-3");
        return Stream.of(// single child
        List.of(c1), // three children
        List.of(c1, c2, c3));
    }

    @Test
    @DisplayName("getSubModels() returns a non‑null, empty list for a newly created Model")
    void shouldReturnEmptyListWhenNoSubModelsAdded() {
        List<Model> subModels = parentModel.getSubModels();
        assertNotNull(subModels, "The returned list must never be null");
        assertTrue(subModels.isEmpty(), "A newly created Model should have no sub‑models");
    }

    @Test
    @DisplayName("Adding sub‑models via addSubModel() is reflected in getSubModels()")
    void shouldReflectAddedSubModelsInReturnedList() {
        // Act: add two children
        parentModel.addSubModel(childModel1);
        parentModel.addSubModel(childModel2);
        List<Model> subModels = parentModel.getSubModels();
        // Assert: list contains both children in insertion order
        assertEquals(2, subModels.size(), "The list size should match the number of added sub‑models");
        assertSame(childModel1, subModels.get(0), "First element should be the first added child");
        assertSame(childModel2, subModels.get(1), "Second element should be the second added child");
    }

    @Test
    @DisplayName("The list returned by getSubModels() is mutable and changes affect the Model")
    void shouldReturnMutableListThatModifiesInternalState() {
        List<Model> subModels = parentModel.getSubModels();
        // Directly modify the returned list.
        subModels.add(childModel1);
        subModels.add(childModel2);
        // The internal state of the parent model must now contain the added children.
        assertEquals(2, parentModel.getSubModels().size(), "Modifying the returned list should affect the Model's internal collection");
        assertSame(childModel1, parentModel.getSubModels().get(0));
        assertSame(childModel2, parentModel.getSubModels().get(1));
    }

    @Test
    @DisplayName("Removing elements from the list returned by getSubModels() updates the Model")
    void shouldUpdateModelWhenElementsAreRemovedFromReturnedList() {
        // Prepare model with two children via the public API.
        parentModel.addSubModel(childModel1);
        parentModel.addSubModel(childModel2);
        List<Model> subModels = parentModel.getSubModels();
        // Remove one element using the list reference.
        subModels.remove(childModel1);
        // Verify that the Model reflects the removal.
        assertEquals(1, parentModel.getSubModels().size(), "Removal via the returned list should be reflected in the Model");
        assertSame(childModel2, parentModel.getSubModels().get(0));
    }

    @Test
    @DisplayName("Adding a single sub‑model via addSubModel() is reflected in getSubModels()")
    void shouldContainSingleAddedChild() {
        parentModel.addSubModel(childModel1);
        List<Model> subModels = parentModel.getSubModels();
        assertEquals(1, subModels.size(), "List size should be 1 after adding one child");
        assertSame(childModel1, subModels.get(0), "The only element must be the child that was added");
    }

    @ParameterizedTest(name = "{index}: add {0} children")
    @MethodSource("provideChildLists")
    @DisplayName("Adding several children preserves insertion order")
    void shouldPreserveInsertionOrder(List<Model> childrenToAdd) {
        // Add each child via the public API.
        childrenToAdd.forEach(parentModel::addSubModel);
        List<Model> subModels = parentModel.getSubModels();
        assertEquals(childrenToAdd.size(), subModels.size(), "List size must match number of added children");
        // Verify order and identity.
        for (int i = 0; i < childrenToAdd.size(); i++) {
            assertSame(childrenToAdd.get(i), subModels.get(i), "Element at index " + i + " must be the same instance that was added");
        }
    }

    @Test
    @DisplayName("Clearing the list obtained from getSubModels() empties the Model's sub‑model collection")
    void shouldClearModelWhenReturnedListIsCleared() {
        // Add a few children first.
        parentModel.addSubModel(childModel1);
        parentModel.addSubModel(childModel2);
        parentModel.addSubModel(childModel3);
        // Obtain the mutable list and clear it.
        List<Model> subModels = parentModel.getSubModels();
        subModels.clear();
        // The Model must now report an empty collection.
        assertTrue(parentModel.getSubModels().isEmpty(), "Clearing the returned list must empty the Model's internal sub‑model collection");
    }
}
