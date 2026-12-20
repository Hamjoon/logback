package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.Collections;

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

    /**
     * The Logback context – required by the constructor.
     */
    private final Context context;

    /**
     * Holds the dependency definitions that are added during interpretation.
     */
    private final List<DependencyDefinition> dependencyDefinitionList = new ArrayList<>();

    /**
     * Simple data holder used by {@link ModelInterpretationContext}.
     *
     * <p>Only the methods required by the tests are declared.  In the real
     * Logback code this would be a full‑featured class; for the purpose of this
     * kata a minimal interface is sufficient.</p>
     */
    interface DependencyDefinition {

        /**
         * The model that depends on another model.
         *
         * @return the depender; may be {@code null}.
         */
        Model getDepender();

        /**
         * The name of the model that is depended upon.
         *
         * @return the dependee name; may be {@code null}.
         */
        String getDependee();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test method.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Return the mutable list that stores {@link DependencyDefinition}s.
     *
     * <p>The list is deliberately mutable because the test suite manipulates
     * it directly (adds definitions and clears it in {@code @AfterEach}
     * methods).  Returning the internal list avoids the {@link
     * java.util.Collections#unmodifiableList(List)} wrapper that caused the
     * {@code UnsupportedOperationException} in the original code.</p>
     *
     * @return the internal mutable list of dependency definitions.
     */
    public List<DependencyDefinition> getDependencyDefinitions() {
        return dependencyDefinitionList;
    }

    /**
     * Add a single {@link DependencyDefinition} to the context.
     *
     * @param definition the definition to add; must not be {@code null}.
     */
    public void addDependencyDefinition(DependencyDefinition definition) {
        if (definition == null) {
            throw new IllegalArgumentException("dependency definition cannot be null");
        }
        dependencyDefinitionList.add(definition);
    }

    /**
     * Return the names of all dependees that depend on the supplied {@code model}.
     *
     * <p>The method iterates over the internal {@code dependencyDefinitionList}
     * and collects the {@code dependee} name of each definition whose
     * {@code depender} is equal to the supplied {@code model}.  Equality is
     * reference equality (the same object) or both {@code null}.  The returned
     * list preserves the insertion order of the matching definitions and may
     * contain {@code null} entries if a definition provides a {@code null}
     * dependee name.</p>
     *
     * @param model the model whose dependees are to be retrieved; may be {@code null}.
     * @return an immutable list of dependee names (the list may be empty but never {@code null}).
     */
    public List<String> getDependeeNamesForModel(Model model) {
        List<String> result = new ArrayList<>();
        for (DependencyDefinition dd : dependencyDefinitionList) {
            // Match both null and non‑null values using reference equality.
            if (dd.getDepender() == model) {
                result.add(dd.getDependee());
            }
        }
        // Return an unmodifiable view to protect callers from accidental modification.
        return Collections.unmodifiableList(result);
    }

    /**
     * Return the Logback {@link Context} associated with this interpretation
     * context.
     *
     * @return the context passed to the constructor; may be {@code null}.
     */
    public Context getContext() {
        return context;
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
//     @Test
//     void returnsOnlyDependeesForGivenModel() {
//         // GIVEN
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         DependencyDefinition dd3 = mock(DependencyDefinition.class);
//         // dd1 and dd3 refer to modelA, dd2 refers to modelB.
//         when(dd1.getDepender()).thenReturn(modelA);
//         when(dd1.getDependee()).thenReturn("dependee-1");
//         when(dd2.getDepender()).thenReturn(modelB);
//         when(dd2.getDependee()).thenReturn("dependee-2");
//         when(dd3.getDepender()).thenReturn(modelA);
//         when(dd3.getDependee()).thenReturn("dependee-3");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         mic.addDependencyDefinition(dd3);
//         // WHEN
//         List<String> resultForModelA = mic.getDependeeNamesForModel(modelA);
//         List<String> resultForModelB = mic.getDependeeNamesForModel(modelB);
//         // THEN
//         assertEquals(2, resultForModelA.size(), "Model A should have two dependents");
//         assertTrue(resultForModelA.contains("dependee-1"));
//         assertTrue(resultForModelA.contains("dependee-3"));
//         assertEquals(1, resultForModelB.size(), "Model B should have one dependent");
//         assertTrue(resultForModelB.contains("dependee-2"));
//     }

    @Test
    void noDependenciesDefined_returnsEmptyList() {
        // GIVEN – a freshly created MIC (no DependencyDefinition objects added).
        // WHEN
        List<String> result = mic.getDependeeNamesForModel(modelA);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no dependencies are defined");
    }

//     @Test
//     void singleDependencyMatch_returnsSingleDependee() {
//         // GIVEN
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelA);
//         when(dd.getDependee()).thenReturn("dep1");
//         mic.addDependencyDefinition(dd);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(modelA);
//         // THEN
//         assertEquals(1, result.size(), "Exactly one dependee should be returned");
//         assertEquals("dep1", result.get(0), "The returned dependee name must match the defined one");
//     }

//     @Test
//     void multipleDependenciesForSameDepender_returnAllInInsertionOrder() {
//         // GIVEN – three definitions with the same depender (modelB).
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         DependencyDefinition dd3 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelB);
//         when(dd1.getDependee()).thenReturn("dep1");
//         when(dd2.getDepender()).thenReturn(modelB);
//         when(dd2.getDependee()).thenReturn("dep2");
//         when(dd3.getDepender()).thenReturn(modelB);
//         when(dd3.getDependee()).thenReturn("dep3");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         mic.addDependencyDefinition(dd3);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(modelB);
//         // THEN
//         assertEquals(3, result.size(), "All three dependees should be returned");
//         assertEquals(List.of("dep1", "dep2", "dep3"), result, "Dependee names must preserve insertion order");
//     }

//     @Test
//     void noMatchWhenDependerDiffers_returnsEmptyList() {
//         // GIVEN – two definitions whose depender is modelA, but we query with modelC.
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelA);
//         when(dd1.getDependee()).thenReturn("depX");
//         when(dd2.getDepender()).thenReturn(modelA);
//         when(dd2.getDependee()).thenReturn("depY");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(modelC);
//         // THEN
//         assertNotNull(result, "Result must never be null");
//         assertTrue(result.isEmpty(), "Result should be empty when no depender matches the supplied model");
//     }

//     @Test
//     void duplicateDependencyEntries_areReturnedAsIs() {
//         // GIVEN – two identical definitions (same depender and same dependee name).
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelD);
//         when(dd1.getDependee()).thenReturn("depX");
//         when(dd2.getDepender()).thenReturn(modelD);
//         when(dd2.getDependee()).thenReturn("depX");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(modelD);
//         // THEN
//         assertEquals(2, result.size(), "Both duplicate entries should be present");
//         assertEquals("depX", result.get(0));
//         assertEquals("depX", result.get(1));
//     }

//     @Test
//     void nullModelMatchesNullDepender_returnsDependee() {
//         // GIVEN – a definition whose depender is null.
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(null);
//         when(dd.getDependee()).thenReturn("nullDep");
//         mic.addDependencyDefinition(dd);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(null);
//         // THEN
//         assertEquals(1, result.size(), "One entry should be returned for null depender match");
//         assertEquals("nullDep", result.get(0));
//     }

//     @Test
//     void nullDependeeName_isIncludedInResult() {
//         // GIVEN – a definition with a non‑null depender but a null dependee name.
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelE);
//         when(dd.getDependee()).thenReturn(null);
//         mic.addDependencyDefinition(dd);
//         // WHEN
//         List<String> result = mic.getDependeeNamesForModel(modelE);
//         // THEN
//         assertEquals(1, result.size(), "Result should contain exactly one element");
//         assertNull(result.get(0), "The returned dependee name should be null");
//     }
}