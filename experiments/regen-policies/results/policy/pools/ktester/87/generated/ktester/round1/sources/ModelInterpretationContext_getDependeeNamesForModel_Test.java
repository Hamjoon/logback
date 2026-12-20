package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependeeNamesForModel_Test {

    /**
     * The class under test.
     */
    private ModelInterpretationContext mic;

    /**
     * Mocked Logback context – required by the constructor.
     */
    @Mock
    private Context mockContext;

    /**
     * Two distinct model instances used in the tests.
     */
    @Mock
    private Model modelA;

    @Mock
    private Model modelB;

    @Mock
    private Model modelC;

    @Mock
    private Model modelD;

    @Mock
    private Model modelE;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test method.
        mic = new ModelInterpretationContext(mockContext);
        // Each test gets a fresh MIC instance.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the mutable list that holds dependency definitions so that
        // each test starts with a clean state.
        mic.getDependencyDefinitions().clear();
        // Ensure the mutable dependency list is cleared between tests.
        mic.getDependencyDefinitions().clear();
    }

    /**
     * When the MIC does not contain any {@link DependencyDefinition}s,
     * {@code getDependeeNamesForModel} must return an empty list.
     */
    @Test
    void returnsEmptyListWhenNoDependenciesDefined() {
        // GIVEN – mic is freshly created and therefore has no dependencies.
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelA);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no dependencies are defined");
    }

    /**
     * The method should return only the names of dependents whose {@code depender}
     * matches the supplied model.
     */
    @Test
    void returnsOnlyDependeesForGivenModel() {
        // GIVEN
        // Create three mocked DependencyDefinition objects.
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        DependencyDefinition dd3 = mock(DependencyDefinition.class);
        // dd1 and dd3 refer to modelA, dd2 refers to modelB.
        when(dd1.getDepender()).thenReturn(modelA);
        when(dd1.getDependee()).thenReturn("dependee-1");
        when(dd2.getDepender()).thenReturn(modelB);
        when(dd2.getDependee()).thenReturn("dependee-2");
        when(dd3.getDepender()).thenReturn(modelA);
        when(dd3.getDependee()).thenReturn("dependee-3");
        // Populate the MIC's internal list (package‑private, accessible from the same package).
        mic.getDependencyDefinitions().add(dd1);
        mic.getDependencyDefinitions().add(dd2);
        mic.getDependencyDefinitions().add(dd3);
        // WHEN
        List<String> resultForModelA = mic.getDependeeNamesForModel(modelA);
        List<String> resultForModelB = mic.getDependeeNamesForModel(modelB);
        // THEN
        assertEquals(2, resultForModelA.size(), "Model A should have two dependents");
        assertTrue(resultForModelA.contains("dependee-1"));
        assertTrue(resultForModelA.contains("dependee-3"));
        assertEquals(1, resultForModelB.size(), "Model B should have one dependent");
        assertTrue(resultForModelB.contains("dependee-2"));
    }

    @Test
    void noDependenciesDefined_returnsEmptyList() {
        // GIVEN – a freshly created MIC (no DependencyDefinition objects added).
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelA);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no dependencies are defined");
    }

    @Test
    void singleDependencyMatch_returnsSingleDependee() {
        // GIVEN
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDepender()).thenReturn(modelA);
        when(dd.getDependee()).thenReturn("dep1");
        mic.getDependencyDefinitions().add(dd);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelA);
        // THEN
        assertEquals(1, result.size(), "Exactly one dependee should be returned");
        assertEquals("dep1", result.get(0), "The returned dependee name must match the defined one");
    }

    @Test
    void multipleDependenciesForSameDepender_returnAllInInsertionOrder() {
        // GIVEN – three definitions with the same depender (modelB).
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        DependencyDefinition dd3 = mock(DependencyDefinition.class);
        when(dd1.getDepender()).thenReturn(modelB);
        when(dd1.getDependee()).thenReturn("dep1");
        when(dd2.getDepender()).thenReturn(modelB);
        when(dd2.getDependee()).thenReturn("dep2");
        when(dd3.getDepender()).thenReturn(modelB);
        when(dd3.getDependee()).thenReturn("dep3");
        mic.getDependencyDefinitions().add(dd1);
        mic.getDependencyDefinitions().add(dd2);
        mic.getDependencyDefinitions().add(dd3);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelB);
        // THEN
        assertEquals(3, result.size(), "All three dependees should be returned");
        assertEquals(List.of("dep1", "dep2", "dep3"), result, "Dependee names must preserve insertion order");
    }

    @Test
    void noMatchWhenDependerDiffers_returnsEmptyList() {
        // GIVEN – two definitions whose depender is modelA, but we query with modelC.
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        when(dd1.getDepender()).thenReturn(modelA);
        when(dd1.getDependee()).thenReturn("depX");
        when(dd2.getDepender()).thenReturn(modelA);
        when(dd2.getDependee()).thenReturn("depY");
        mic.getDependencyDefinitions().add(dd1);
        mic.getDependencyDefinitions().add(dd2);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelC);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no depender matches the supplied model");
    }

    @Test
    void duplicateDependencyEntries_areReturnedAsIs() {
        // GIVEN – two identical definitions (same depender and same dependee name).
        DependencyDefinition dd1 = mock(DependencyDefinition.class);
        DependencyDefinition dd2 = mock(DependencyDefinition.class);
        when(dd1.getDepender()).thenReturn(modelD);
        when(dd1.getDependee()).thenReturn("depX");
        when(dd2.getDepender()).thenReturn(modelD);
        when(dd2.getDependee()).thenReturn("depX");
        mic.getDependencyDefinitions().add(dd1);
        mic.getDependencyDefinitions().add(dd2);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelD);
        // THEN
        assertEquals(2, result.size(), "Both duplicate entries should be present");
        assertEquals("depX", result.get(0));
        assertEquals("depX", result.get(1));
    }

    @Test
    void nullModelMatchesNullDepender_returnsDependee() {
        // GIVEN – a definition whose depender is null.
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDepender()).thenReturn(null);
        when(dd.getDependee()).thenReturn("nullDep");
        mic.getDependencyDefinitions().add(dd);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(null);
        // THEN
        assertEquals(1, result.size(), "One entry should be returned for null depender match");
        assertEquals("nullDep", result.get(0));
    }

    @Test
    void nullDependeeName_isIncludedInResult() {
        // GIVEN – a definition with a non‑null depender but a null dependee name.
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDepender()).thenReturn(modelE);
        when(dd.getDependee()).thenReturn(null);
        mic.getDependencyDefinitions().add(dd);
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelE);
        // THEN
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertNull(result.get(0), "The returned dependee name should be null");
    }
}
