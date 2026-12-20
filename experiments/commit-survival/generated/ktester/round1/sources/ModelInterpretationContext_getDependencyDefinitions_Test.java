package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.function.UnaryOperator;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependencyDefinitions_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @Mock
    Model // mock of the required Model dependency
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        mic = null;
    }

    /**
     * Helper to create a DependencyDefinition with the mocked Model.
     */
    private DependencyDefinition createDependencyDefinition(String name) {
        return new DependencyDefinition(mockModel, name);
    }

    @Test
    void getDependencyDefinitions_returnsEmptyUnmodifiableList_whenNoDefinitionsAdded() {
        // Given: a freshly created ModelInterpretationContext (setup in @BeforeEach)
        // When
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // Then
        assertNotNull(result, "Resulting list should never be null");
        assertTrue(result.isEmpty(), "List should be empty when no DependencyDefinition has been added");
        // The list must be unmodifiable – attempts to modify should throw
        assertThrows(UnsupportedOperationException.class, () -> result.add(createDependencyDefinition("test")));
    }

    @Test
    void getDependencyDefinitions_reflectsAddedDefinitions_andRemainsUnmodifiable() {
        // Given
        DependencyDefinition dd1 = createDependencyDefinition("dd1");
        DependencyDefinition dd2 = createDependencyDefinition("dd2");
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        // When
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // Then
        assertEquals(2, result.size(), "List should contain the two added definitions");
        assertTrue(result.contains(dd1), "List should contain the first added definition");
        assertTrue(result.contains(dd2), "List should contain the second added definition");
        // Verify unmodifiable nature
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "Removing an element from the returned list should throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, result::clear, "Clearing the returned list should throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_returnsSameUnmodifiableInstance_onMultipleCalls() {
        // Given
        DependencyDefinition dd = createDependencyDefinition("dd");
        mic.addDependencyDefinition(dd);
        // When
        List<DependencyDefinition> firstCall = mic.getDependencyDefinitions();
        List<DependencyDefinition> secondCall = mic.getDependencyDefinitions();
        // Then
        // Both calls should return an unmodifiable view of the same underlying list.
        // Equality of contents is sufficient; we also verify both are unmodifiable.
        assertEquals(firstCall, secondCall, "Multiple calls should return equal lists");
        assertThrows(UnsupportedOperationException.class, () -> firstCall.add(createDependencyDefinition("extra")));
        assertThrows(UnsupportedOperationException.class, () -> secondCall.add(createDependencyDefinition("extra")));
    }

    @Test
    void getDependencyDefinitions_nonNullReturn() {
        // Verify that the method never returns null, even when no definitions exist.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertNotNull(list, "The returned list must never be null");
    }

    @Test
    void getDependencyDefinitions_iteratorRemoveUnsupported() {
        // The iterator of the unmodifiable list must reject remove().
        mic.addDependencyDefinition(createDependencyDefinition("one"));
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        Iterator<DependencyDefinition> it = list.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_addAllUnsupported() {
        // Bulk add operations must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        Collection<DependencyDefinition> toAdd = Collections.singletonList(createDependencyDefinition("addAll"));
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd), "addAll(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_clearUnsupported() {
        // clear() must be unsupported.
        mic.addDependencyDefinition(createDependencyDefinition("clear"));
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertThrows(UnsupportedOperationException.class, list::clear, "clear() must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_setUnsupported() {
        // set(index, element) must be unsupported.
        DependencyDefinition dd = createDependencyDefinition("original");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        DependencyDefinition another = createDependencyDefinition("another");
        assertThrows(UnsupportedOperationException.class, () -> list.set(0, another), "set(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_subListUnmodifiable() {
        // A subList derived from the unmodifiable list must also be unmodifiable.
        mic.addDependencyDefinition(createDependencyDefinition("a"));
        mic.addDependencyDefinition(createDependencyDefinition("b"));
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        List<DependencyDefinition> sub = list.subList(0, list.size());
        DependencyDefinition extra = createDependencyDefinition("extra");
        assertThrows(UnsupportedOperationException.class, () -> sub.add(extra), "subList.add(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_viewReflectsLaterAdditions() {
        // Obtain a view, add a new definition later, and verify both old and new views see the change.
        List<DependencyDefinition> list1 = mic.getDependencyDefinitions();
        assertEquals(0, list1.size(), "Initially the view should be empty");
        DependencyDefinition dd = createDependencyDefinition("later");
        // mutate internal list
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> list2 = mic.getDependencyDefinitions();
        assertEquals(1, list1.size(), "First view should reflect the later addition");
        assertEquals(1, list2.size(), "Second view should also reflect the addition");
        assertTrue(list1.contains(dd), "First view must contain the newly added definition");
        assertTrue(list2.contains(dd), "Second view must contain the newly added definition");
    }

    @Test
    void getDependencyDefinitions_distinctWrapperInstances() {
        // Each call must return a *different* wrapper instance (though equal in content).
        List<DependencyDefinition> list1 = mic.getDependencyDefinitions();
        List<DependencyDefinition> list2 = mic.getDependencyDefinitions();
        assertNotSame(list1, list2, "Each call should return a distinct wrapper object");
        // Content equality is also expected.
        assertEquals(list1, list2, "Both wrappers should be equal in content");
    }

    @Test
    void getDependencyDefinitions_removeAllUnsupported() {
        // Bulk removal must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        Collection<DependencyDefinition> toRemove = Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> list.removeAll(toRemove), "removeAll(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_retainAllUnsupported() {
        // retainAll must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        Collection<DependencyDefinition> toRetain = Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> list.retainAll(toRetain), "retainAll(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_replaceAllUnsupported() {
        // replaceAll must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        UnaryOperator<DependencyDefinition> identity = UnaryOperator.identity();
        assertThrows(UnsupportedOperationException.class, () -> list.replaceAll(identity), "replaceAll(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_sortUnsupported() {
        // sort must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        Comparator<DependencyDefinition> comparator = Comparator.comparing(Object::toString);
        assertThrows(UnsupportedOperationException.class, () -> list.sort(comparator), "sort(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_removeIfUnsupported() {
        // removeIf must be prohibited.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertThrows(UnsupportedOperationException.class, () -> list.removeIf(Objects::nonNull), "removeIf(...) must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_listIteratorRemoveUnsupported() {
        // ListIterator.remove() must be prohibited.
        mic.addDependencyDefinition(createDependencyDefinition("iter"));
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        ListIterator<DependencyDefinition> it = list.listIterator();
        assertTrue(it.hasNext(), "ListIterator should have next element");
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "ListIterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_subListInvalidRange() {
        // subList with an invalid range must throw IndexOutOfBoundsException.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(1, 2), "subList with start index > size must throw IndexOutOfBoundsException");
    }

    @Test
    void getDependencyDefinitions_getInvalidIndex() {
        // Accessing an out‑of‑range index must throw IndexOutOfBoundsException.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "get(0) on empty list must throw IndexOutOfBoundsException");
    }
}
