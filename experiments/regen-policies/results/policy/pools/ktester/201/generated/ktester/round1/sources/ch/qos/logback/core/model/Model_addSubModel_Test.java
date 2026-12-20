package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_addSubModel_Test {

    private Model parentModel;

    private Model childModel1;

    private Model childModel2;

    @BeforeEach
    void setupBeforeEach() {
        parentModel = new Model();
        childModel1 = new Model();
        childModel2 = new Model();
        // Give the models identifiable tags to make debugging easier if a test fails.
        parentModel.setTag("parent");
        childModel1.setTag("child1");
        childModel2.setTag("child2");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        parentModel = null;
        childModel1 = null;
        childModel2 = null;
    }

    /**
     * Supplies the count of elements for the large‑list test.
     * Currently we test with 100 elements as described in the specification.
     */
    static Stream<Integer> largeModelProvider() {
        return Stream.of(100);
    }

    @Test
    @DisplayName("addSubModel should store a single child model")
    void testAddSingleSubModel() {
        // given
        assertTrue(parentModel.getSubModels().isEmpty(), "Parent model should start with an empty sub‑model list");
        // when
        parentModel.addSubModel(childModel1);
        // then
        List<Model> subModels = parentModel.getSubModels();
        assertEquals(1, subModels.size(), "Sub‑model list size should be 1 after addition");
        assertSame(childModel1, subModels.get(0), "The stored sub‑model should be the one that was added");
    }

    @Test
    @DisplayName("addSubModel should preserve insertion order for multiple children")
    void testAddMultipleSubModelsPreservesOrder() {
        // given
        parentModel.addSubModel(childModel1);
        parentModel.addSubModel(childModel2);
        // when
        List<Model> subModels = parentModel.getSubModels();
        // then
        assertEquals(2, subModels.size(), "Sub‑model list size should be 2 after two additions");
        assertSame(childModel1, subModels.get(0), "First added model should be at index 0");
        assertSame(childModel2, subModels.get(1), "Second added model should be at index 1");
    }

    @Test
    @DisplayName("addSubModel should allow adding the same instance multiple times")
    void testAddSameModelMultipleTimes() {
        // when
        parentModel.addSubModel(childModel1);
        // add the same reference again
        parentModel.addSubModel(childModel1);
        // then
        List<Model> subModels = parentModel.getSubModels();
        assertEquals(2, subModels.size(), "List should contain two entries even if they reference the same object");
        assertSame(childModel1, subModels.get(0));
        assertSame(childModel1, subModels.get(1));
    }

    @Test
    @DisplayName("addSubModel should handle null argument gracefully")
    void testAddNullSubModel() {
        // when
        parentModel.addSubModel(null);
        // then
        List<Model> subModels = parentModel.getSubModels();
        assertEquals(1, subModels.size(), "Null should be added as an element (no validation in Model)");
        assertNull(subModels.get(0), "The stored element should be null");
    }

    @Test
    @DisplayName("addSubModel – parent initially empty")
    void testParentInitiallyEmpty() {
        // Arrange a fresh parent and child
        Model freshParent = new Model();
        freshParent.setTag("parent");
        freshParent.setLineNumber(1);
        Model freshChild = new Model();
        freshChild.setTag("child");
        freshChild.setLineNumber(2);
        // Pre‑condition
        assertTrue(freshParent.getSubModels().isEmpty(), "Newly created parent must have an empty sub‑model list");
        // Act
        freshParent.addSubModel(freshChild);
        // Assert
        List<Model> subModels = freshParent.getSubModels();
        assertEquals(1, subModels.size(), "After a single add, the list size must be 1");
        assertSame(freshChild, subModels.get(0), "The stored element must be the exact child instance supplied");
    }

    @Test
    @DisplayName("addSubModel – self reference")
    void testSelfReference() {
        Model selfParent = new Model();
        selfParent.setTag("self");
        selfParent.setLineNumber(5);
        // Act: add the model to itself
        selfParent.addSubModel(selfParent);
        // Assert
        List<Model> subModels = selfParent.getSubModels();
        assertEquals(1, subModels.size(), "Self‑reference should result in a list size of 1");
        assertSame(selfParent, subModels.get(0), "The element must be the same instance as the parent");
    }

    @Test
    @DisplayName("addSubModel – shared child across different parents")
    void testSharedChildAcrossParents() {
        Model parentA = new Model();
        parentA.setTag("parentA");
        parentA.setLineNumber(10);
        Model parentB = new Model();
        parentB.setTag("parentB");
        parentB.setLineNumber(20);
        Model sharedChild = new Model();
        sharedChild.setTag("shared");
        sharedChild.setLineNumber(30);
        // Act
        parentA.addSubModel(sharedChild);
        parentB.addSubModel(sharedChild);
        // Assert for parentA
        List<Model> listA = parentA.getSubModels();
        assertEquals(1, listA.size(), "ParentA should have exactly one child");
        assertSame(sharedChild, listA.get(0), "ParentA's child must be the shared instance");
        // Assert for parentB
        List<Model> listB = parentB.getSubModels();
        assertEquals(1, listB.size(), "ParentB should have exactly one child");
        assertSame(sharedChild, listB.get(0), "ParentB's child must be the shared instance");
    }

    @Test
    @DisplayName("addSubModel – child mutation after addition")
    void testChildMutationAfterAddition() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(100);
        Model child = new Model();
        child.setTag("original");
        child.setLineNumber(101);
        // Add child to parent
        parent.addSubModel(child);
        // Mutate child after it has been added
        child.setTag("modified");
        // Verify that the mutation is visible through the parent's reference
        Model stored = parent.getSubModels().get(0);
        assertEquals("modified", stored.getTag(), "Changes to the child after addition must be reflected via the parent");
    }

    @Test
    @DisplayName("addSubModel – after resetForReuse clears previous subModels")
    void testResetForReuseClearsSubModels() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(200);
        Model firstChild = new Model();
        firstChild.setTag("first");
        firstChild.setLineNumber(201);
        Model secondChild = new Model();
        secondChild.setTag("second");
        secondChild.setLineNumber(202);
        // Add first child
        parent.addSubModel(firstChild);
        assertEquals(1, parent.getSubModels().size(), "List size should be 1 after adding first child");
        // Reset internal state (package‑private method, accessible because test is in same package)
        parent.resetForReuse();
        assertTrue(parent.getSubModels().isEmpty(), "After resetForReuse the sub‑model list must be empty");
        // Add second child
        parent.addSubModel(secondChild);
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size(), "List size should be 1 after adding second child post‑reset");
        assertSame(secondChild, subModels.get(0), "The stored child must be the second child instance");
    }

    @Test
    @DisplayName("addSubModel – internal subModels list is null (corrupted state)")
    void testInternalSubModelsNullThrowsNPE() throws Exception {
        Model corrupted = new Model();
        corrupted.setTag("corrupted");
        // Use reflection to set the private field 'subModels' to null
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(corrupted, null);
        // Expect a NullPointerException when addSubModel is invoked
        assertThrows(NullPointerException.class, () -> corrupted.addSubModel(new Model()), "Calling addSubModel on a Model with a null internal list must throw NPE");
    }

    @ParameterizedTest(name = "addSubModel – large list size {0}")
    @MethodSource("largeModelProvider")
    @DisplayName("addSubModel – large number of elements")
    void testAddLargeNumberOfElements(int count) {
        Model parent = new Model();
        parent.setTag("parentLarge");
        parent.setLineNumber(1);
        // Generate 'count' distinct child models with tags "m0".."m(count-1)"
        List<Model> generated = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Model child = new Model();
            child.setTag("m" + i);
            child.setLineNumber(i);
            generated.add(child);
            parent.addSubModel(child);
        }
        // Verify size
        List<Model> subModels = parent.getSubModels();
        assertEquals(count, subModels.size(), "Sub‑model list should contain exactly " + count + " elements");
        // Verify order and identity
        for (int i = 0; i < count; i++) {
            Model expected = generated.get(i);
            Model actual = subModels.get(i);
            assertSame(expected, actual, "Element at index " + i + " must be the same instance that was added");
            assertEquals("m" + i, actual.getTag(), "Tag of element at index " + i + " must match the generated tag");
        }
    }
}