package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.Iterator;

class Model_getSubModels_Test {

    private Model modelUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        modelUnderTest = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        modelUnderTest = null;
    }

    @Test
    @DisplayName("getSubModels() returns an empty list for a newly created Model")
    void testEmptySubModels() {
        List<Model> subModels = modelUnderTest.getSubModels();
        assertNotNull(subModels, "The sub‑model list should never be null");
        assertTrue(subModels.isEmpty(), "A newly created Model should have no sub‑models");
    }

    @Test
    @DisplayName("addSubModel() makes the new model appear in getSubModels()")
    void testAddSubModelIsReflected() {
        Model child = new Model();
        modelUnderTest.addSubModel(child);
        List<Model> subModels = modelUnderTest.getSubModels();
        assertEquals(1, subModels.size(), "There should be exactly one sub‑model after adding one");
        assertSame(child, subModels.get(0), "The added sub‑model should be the same instance returned by getSubModels()");
    }

    @Test
    @DisplayName("The list returned by getSubModels() is the live internal list")
    void testReturnedListIsLive() {
        // Obtain the list reference.
        List<Model> subModels = modelUnderTest.getSubModels();
        // Directly modify the list.
        Model child1 = new Model();
        Model child2 = new Model();
        subModels.add(child1);
        subModels.add(child2);
        // Verify that the model's internal state reflects the modifications.
        List<Model> internalList = modelUnderTest.getSubModels();
        assertEquals(2, internalList.size(), "Internal list size should match modifications made through the returned list");
        assertTrue(internalList.contains(child1) && internalList.contains(child2), "Both added children should be present in the internal sub‑model list");
    }

    @Test
    @DisplayName("Modifying the returned list does not break subsequent calls")
    void testSubsequentCallsAfterExternalModification() {
        // Add a sub‑model via the public API.
        Model child = new Model();
        modelUnderTest.addSubModel(child);
        // Retrieve the list and clear it externally.
        List<Model> subModels = modelUnderTest.getSubModels();
        subModels.clear();
        // The model should now report zero sub‑models.
        assertTrue(modelUnderTest.getSubModels().isEmpty(), "Clearing the list obtained from getSubModels() should affect the model's internal collection");
    }

    @Test
    @DisplayName("The List returned is the exact internal instance (identity test)")
    void testInternalListIdentity() throws Exception {
        // Obtain the list via the public API.
        List<Model> viaGetter = modelUnderTest.getSubModels();
        // Access the private field 'subModels' via reflection.
        Field field = Model.class.getDeclaredField("subModels");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> internal = (List<Model>) field.get(modelUnderTest);
        // Identity check – both references must point to the same object.
        assertSame(internal, viaGetter, "getSubModels() should return the actual internal list, not a copy");
    }

    @Test
    @DisplayName("Adding two sub‑models preserves insertion order")
    void testAddTwoSubModelsPreservesOrder() {
        Model child1 = new Model();
        child1.setTag("child1");
        Model child2 = new Model();
        child2.setTag("child2");
        modelUnderTest.addSubModel(child1);
        modelUnderTest.addSubModel(child2);
        List<Model> subModels = modelUnderTest.getSubModels();
        assertEquals(2, subModels.size(), "List size should be 2 after adding two sub‑models");
        assertSame(child1, subModels.get(0), "First element should be the first added child");
        assertSame(child2, subModels.get(1), "Second element should be the second added child");
    }

    @Test
    @DisplayName("External addition via the returned list is reflected in the Model")
    void testExternalAddViaReturnedList() {
        // Directly add a child through the live list.
        Model external = new Model();
        external.setTag("external");
        modelUnderTest.getSubModels().add(external);
        List<Model> subModels = modelUnderTest.getSubModels();
        assertEquals(1, subModels.size(), "List size should be 1 after external addition");
        assertSame(external, subModels.get(0), "The externally added model should be present in the internal collection");
    }

    @Test
    @DisplayName("Model.duplicate creates a deep copy of the sub‑model list (content & size)")
    void testDuplicateModelIsolationContent() {
        // ----- original setup -----
        Model original = new Model();
        Model childA = new Model();
        childA.setTag("childA");
        Model childB = new Model();
        childB.setTag("childB");
        original.addSubModel(childA);
        original.addSubModel(childB);
        // ----- duplicate -----
        Model copy = Model.duplicate(original);
        // Verify size and content.
        List<Model> copyList = copy.getSubModels();
        assertEquals(2, copyList.size(), "Duplicated model should contain two sub‑models");
        assertEquals("childA", copyList.get(0).getTag(), "First duplicated sub‑model should retain tag 'childA'");
        assertEquals("childB", copyList.get(1).getTag(), "Second duplicated sub‑model should retain tag 'childB'");
        // Verify that the list instances are different.
        assertNotSame(original.getSubModels(), copy.getSubModels(), "The sub‑model list of the duplicate must not be the same instance as the original's list");
    }

    @Test
    @DisplayName("Modifying the duplicate's sub‑model list does not affect the original")
    void testDuplicateModelIsolationIndependence() {
        // ----- original setup -----
        Model original = new Model();
        Model child = new Model();
        child.setTag("child");
        original.addSubModel(child);
        // ----- duplicate -----
        Model copy = Model.duplicate(original);
        // Clear the duplicate's list.
        copy.getSubModels().clear();
        // Original must remain unchanged.
        assertEquals(1, original.getSubModels().size(), "Original model's sub‑model list should remain unchanged after clearing the duplicate's list");
        assertEquals("child", original.getSubModels().get(0).getTag(), "Original sub‑model should retain its tag");
    }

    @Test
    @DisplayName("resetForReuse clears the internal sub‑model collection")
    void testResetForReuseClearsSubModels() {
        // Populate the model.
        Model m1 = new Model();
        m1.setTag("a");
        modelUnderTest.addSubModel(m1);
        Model m2 = new Model();
        m2.setTag("b");
        modelUnderTest.addSubModel(m2);
        // Ensure the list is non‑empty before reset.
        assertFalse(modelUnderTest.getSubModels().isEmpty(), "Pre‑condition: list should contain elements before reset");
        // Invoke reset.
        modelUnderTest.resetForReuse();
        // Verify the list is now empty.
        assertTrue(modelUnderTest.getSubModels().isEmpty(), "After resetForReuse(), the sub‑model list must be empty");
    }

    @ParameterizedTest(name = "Bulk add {0} sub‑models")
    @ValueSource(ints = { 1000 })
    @DisplayName("Stress test: bulk addition preserves order and size")
    void testBulkSubModelHandling(int count) {
        // Add 'count' models with deterministic tags.
        for (int i = 0; i < count; i++) {
            Model m = new Model();
            m.setTag("model" + i);
            modelUnderTest.addSubModel(m);
        }
        List<Model> subModels = modelUnderTest.getSubModels();
        assertEquals(count, subModels.size(), "The list size should match the number of added sub‑models");
        // Verify first and last elements.
        assertEquals("model0", subModels.get(0).getTag(), "First element's tag should be 'model0'");
        assertEquals("model" + (count - 1), subModels.get(count - 1).getTag(), "Last element's tag should match the last added model");
    }

    @Test
    @DisplayName("Iterator.remove() updates the Model's internal state")
    void testIteratorRemoval() {
        // Setup three children.
        Model first = new Model();
        first.setTag("first");
        Model second = new Model();
        second.setTag("second");
        Model third = new Model();
        third.setTag("third");
        modelUnderTest.addSubModel(first);
        modelUnderTest.addSubModel(second);
        modelUnderTest.addSubModel(third);
        // Obtain iterator and remove the element with tag "second".
        Iterator<Model> iterator = modelUnderTest.getSubModels().iterator();
        while (iterator.hasNext()) {
            Model cur = iterator.next();
            if ("second".equals(cur.getTag())) {
                iterator.remove();
                break;
            }
        }
        List<Model> remaining = modelUnderTest.getSubModels();
        assertEquals(2, remaining.size(), "List size should be 2 after removing one element via iterator");
        assertTrue(remaining.stream().anyMatch(m -> "first".equals(m.getTag())), "Remaining list should contain the element with tag 'first'");
        assertTrue(remaining.stream().anyMatch(m -> "third".equals(m.getTag())), "Remaining list should contain the element with tag 'third'");
        assertFalse(remaining.stream().anyMatch(m -> "second".equals(m.getTag())), "Element with tag 'second' should have been removed");
    }

    @Test
    @DisplayName("addSubModel(null) does not store a null entry")
    void testNullSubModelHandling() {
        // The contract is not explicit – we accept either a no‑op or an NPE.
        try {
            modelUnderTest.addSubModel(null);
        } catch (NullPointerException npe) {
            // Expected behaviour for some implementations – test passes.
            return;
        }
        // If no exception, ensure the list does not contain null.
        List<Model> subModels = modelUnderTest.getSubModels();
        assertTrue(subModels.isEmpty(), "After adding null, the sub‑model list should remain empty");
        assertFalse(subModels.contains(null), "The sub‑model list must not contain a null entry");
    }
}
