package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependencyDefinitions_Test {

    @Mock
    Context // mocked dependency for the MIC constructor
    mockContext;

    // system under test
    ModelInterpretationContext mic;

    @Mock
    Model // mocked Model used to build DependencyDefinition instances
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper that creates a DependencyDefinition with a dummy name
     */
    private DependencyDefinition dd(String name) {
        return new DependencyDefinition(mockModel, name);
    }

    @Test
    void getDependencyDefinitions_ShouldReturnEmptyListInitially() {
        // GIVEN: a newly created ModelInterpretationContext (handled in @BeforeEach)
        // WHEN
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // THEN
        assertNotNull(result, "The returned list must never be null");
        assertTrue(result.isEmpty(), "A fresh context should have no dependency definitions");
    }

    @Test
    void getDependencyDefinitions_ShouldReflectAddedDefinitions() {
        // GIVEN
        DependencyDefinition dd1 = dd("first");
        DependencyDefinition dd2 = dd("second");
        mic.addDependencyDefinition(dd1);
        mic.addDependencyDefinition(dd2);
        // WHEN
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // THEN
        assertEquals(2, result.size(), "The list should contain exactly the added definitions");
        assertTrue(result.contains(dd1), "First added definition must be present");
        assertTrue(result.contains(dd2), "Second added definition must be present");
    }

    @Test
    void getDependencyDefinitions_ShouldReturnUnmodifiableList() {
        // GIVEN
        DependencyDefinition dd = dd("one");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> result.add(dd("new")), "The returned list must be unmodifiable");
    }

    @Test
    void getDependencyDefinitions_ListReflectsSubsequentAdditions() {
        // GIVEN: add a first definition and obtain the view
        DependencyDefinition first = dd("first");
        mic.addDependencyDefinition(first);
        List<DependencyDefinition> view = mic.getDependencyDefinitions();
        // sanity check
        assertEquals(1, view.size(), "Pre‑condition: view should contain the first definition");
        // WHEN: add another definition after the view has been obtained
        DependencyDefinition second = dd("second");
        mic.addDependencyDefinition(second);
        // THEN: the previously obtained view must reflect the new size and contain both items
        assertEquals(2, view.size(), "The unmodifiable view must be live and reflect the new element");
        assertTrue(view.contains(first), "First definition must still be present");
        assertTrue(view.contains(second), "Second definition must now be present");
    }

    @Test
    void getDependencyDefinitions_UnmodifiableListThrowsOnRemove() {
        // GIVEN
        DependencyDefinition dd = dd("one");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "Removing from the returned list must throw UnsupportedOperationException");
    }

    @Test
    void getDependencyDefinitions_ReturnedListIsUnmodifiableImplementationAndDistinct() throws Exception {
        // GIVEN
        DependencyDefinition dd = dd("one");
        mic.addDependencyDefinition(dd);
        List<DependencyDefinition> externalView = mic.getDependencyDefinitions();
        // THEN: verify that the class name contains "Unmodifiable"
        String className = externalView.getClass().getName();
        assertTrue(className.contains("Unmodifiable"), "Returned list implementation should be an unmodifiable collection (found: " + className + ")");
        // AND: verify that the returned list is NOT the same instance as the internal mutable list
        // (accessed via reflection because the field is private)
        Field internalListField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        internalListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<DependencyDefinition> internalList = (List<DependencyDefinition>) internalListField.get(mic);
        assertNotSame(internalList, externalView, "Returned list must be a different object than the internal mutable list");
        // Also ensure that modifications to the internal list are reflected in the external view
        DependencyDefinition extra = dd("extra");
        internalList.add(extra);
        assertEquals(2, externalView.size(), "External view should reflect changes made directly to the internal list");
    }

    @Test
    void getDependencyDefinitions_PreservesInsertionOrder() {
        // GIVEN: add definitions in a known order
        DependencyDefinition first = dd("first");
        DependencyDefinition second = dd("second");
        DependencyDefinition third = dd("third");
        mic.addDependencyDefinition(first);
        mic.addDependencyDefinition(second);
        mic.addDependencyDefinition(third);
        // WHEN
        List<DependencyDefinition> result = mic.getDependencyDefinitions();
        // THEN: order must be exactly as inserted
        assertEquals(3, result.size(), "List size must match number of added definitions");
        assertSame(first, result.get(0), "First element must be the first inserted definition");
        assertSame(second, result.get(1), "Second element must be the second inserted definition");
        assertSame(third, result.get(2), "Third element must be the third inserted definition");
    }
}