package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependencyDefinitions_Test {

    private ModelInterpretationContext mic;

    @Mock
    private Context // mock of the required Context dependency
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor under test only needs a Context (which we mock)
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
    }

    private static Stream<Arguments> emptyListMutatingOperations() {
        return Stream.of(Arguments.of("add", (Consumer<List<DependencyDefinition>>) list -> list.add(mock(DependencyDefinition.class))), Arguments.of("remove", (Consumer<List<DependencyDefinition>>) list -> list.remove(0)), Arguments.of("clear", (Consumer<List<DependencyDefinition>>) List::clear));
    }

    @Test
    void getDependencyDefinitions_ReturnsEmptyUnmodifiableList_WhenNoDefinitionsAdded() {
        // GIVEN: a fresh ModelInterpretationContext (setup in @BeforeEach)
        // WHEN
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        // THEN
        assertNotNull(deps, "Returned list should never be null");
        assertTrue(deps.isEmpty(), "List should be empty when no definitions have been added");
        // The list must be unmodifiable – attempting to add should throw
        assertThrows(UnsupportedOperationException.class, () -> deps.add(mock(DependencyDefinition.class)), "Returned list should be unmodifiable");
    }

    @Test
    void getDependencyDefinitions_ReflectsAddedDefinitions() {
        // GIVEN
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd1);
        // WHEN
        List<DependencyDefinition> firstView = mic.getDependencyDefinitions();
        // THEN
        assertEquals(1, firstView.size(), "List should contain the first added definition");
        assertSame(dd1, firstView.get(0), "The element in the list should be the one that was added");
        // Add another definition after the first view has been obtained
        mic.addDependencyDefinition(dd2);
        // The previously obtained view should reflect the new state because it is an unmodifiable view
        assertEquals(2, firstView.size(), "View should reflect the second addition");
        assertSame(dd2, firstView.get(1), "Second element should be the second definition added");
    }

    @Test
    void getDependencyDefinitions_ReturnedListIsUnmodifiable_EvenAfterFurtherModifications() {
        // GIVEN
        DependencyDefinition dd = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> view.remove(0), "Unmodifiable view should not allow removal");
        assertThrows(UnsupportedOperationException.class, () -> view.clear(), "Unmodifiable view should not allow clear operation");
    }

    /**
     * Returns the private {@code dependencyDefinitionList} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<DependencyDefinition> getInternalList() throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        f.setAccessible(true);
        return (List<DependencyDefinition>) f.get(mic);
    }

    @Test
    void getDependencyDefinitions_ReturnsSingleAddedDefinition() {
        // GIVEN
        DependencyDefinition dd = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd);
        // WHEN
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        // THEN
        assertEquals(1, deps.size(), "List should contain exactly one element");
        assertSame(dd, deps.get(0), "The element should be the one that was added");
    }

    @Test
    void getDependencyDefinitions_ReturnsAllAddedDefinitionsInOrder() {
        // GIVEN
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        DependencyDefinition dd3 = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        mic.addDependencyDefinition(dd3);
        // WHEN
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        // THEN
        assertEquals(3, deps.size(), "List size must match number of additions");
        assertIterableEquals(Arrays.asList(dd1, dd2, dd3), deps, "Elements must appear in insertion order");
    }

    @Test
    void getDependencyDefinitions_UnmodifiableAddAfterOneAddition() {
        // GIVEN
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> view.add(mock(DependencyDefinition.class)), "add() on the unmodifiable view must throw");
    }

    @Test
    void getDependencyDefinitions_UnmodifiableRemoveAfterMultipleAdditions() {
        // GIVEN
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> view.remove(0), "remove() on the unmodifiable view must throw");
    }

    @Test
    void getDependencyDefinitions_UnmodifiableClearAfterPopulation() {
        // GIVEN
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // THEN
        assertThrows(UnsupportedOperationException.class, view::clear, "clear() on the unmodifiable view must throw");
    }

    @Test
    void getDependencyDefinitions_ViewReflectsSecondAddition() {
        // GIVEN
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd1);
        // size 1
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // WHEN
        // internal list grows
        mic.addDependencyDefinition(dd2);
        // THEN
        assertEquals(2, view.size(), "Previously obtained view must reflect the new size");
        assertSame(dd2, view.get(1), "View must contain the second added definition");
    }

    @Test
    void getDependencyDefinitions_ViewReflectsInternalClearViaReflection() throws Exception {
        // GIVEN
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        mic.addDependencyDefinition(mock(DependencyDefinition.class));
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        assertEquals(2, view.size(), "Pre‑condition: view should have two elements");
        // WHEN: clear the internal list using reflection
        List<DependencyDefinition> internal = getInternalList();
        internal.clear();
        // THEN
        assertTrue(view.isEmpty(), "View must reflect that the internal list was cleared");
    }

    @Test
    void getDependencyDefinitions_TwoCallsReturnDistinctWrappersButSameContent() {
        // GIVEN
        DependencyDefinition dd = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd);
        // WHEN
        List<DependencyDefinition> first = mic.getDependencyDefinitions();
        List<DependencyDefinition> second = mic.getDependencyDefinitions();
        // THEN
        assertNotSame(first, second, "Each call should return a distinct wrapper instance");
        assertEquals(first, second, "Both wrappers must be equal (same elements in same order)");
        // Add another definition and verify both wrappers see the change
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        mic.addDependencyDefinition(dd2);
        assertEquals(2, first.size(), "First wrapper must see the newly added element");
        assertEquals(2, second.size(), "Second wrapper must also see the newly added element");
        assertSame(dd2, first.get(1), "Element order must be preserved in both wrappers");
        assertSame(dd2, second.get(1), "Element order must be preserved in both wrappers");
    }

//     @ParameterizedTest(name = "{index} => operation={0}")
//     @MethodSource("emptyListMutatingOperations")
//     void getDependencyDefinitions_EmptyListMutatingOperationsThrow(String operation, Runnable mutator) {
//         // GIVEN
//         List<DependencyDefinition> deps = mic.getDependencyDefinitions();
//         // THEN
//         assertThrows(UnsupportedOperationException.class, () -> mutator.accept(deps), operation + " on the empty unmodifiable list must throw");
//     }
}