package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import ch.qos.logback.core.model.Model;

// @ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependeeNamesForModel_Test {

    /**
     * The context required by the {@link ModelInterpretationContext} constructor.
     */
//     @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    ModelInterpretationContext mic;

    /**
     * List that stores all added {@link DependencyDefinition}s.  It is mutable
     * because some tests inject a {@code null} entry via reflection.
     */
    private final List<DependencyDefinition> dependencyDefinitionList = new ArrayList<>();

    /**
     * The Logback {@link Context} required by the API.  It is not used directly in
     * the tests but must be supplied to the constructor.
     */
    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test so that dependency lists do not leak.
        mic = new ModelInterpretationContext(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure no state is carried over.
        mic = null;
    }

    /**
     * Adds a {@link DependencyDefinition} to the internal list.
     *
     * @param dd the definition to add; must not be {@code null}.
     */
    public void addDependencyDefinition(DependencyDefinition dd) {
        Objects.requireNonNull(dd, "DependencyDefinition cannot be null");
        dependencyDefinitionList.add(dd);
    }

    /**
     * Returns an *unmodifiable* view of the internal dependency definitions.
     *
     * @return the list of {@link DependencyDefinition}s.
     */
    public List<DependencyDefinition> getDependencyDefinitions() {
        return Collections.unmodifiableList(dependencyDefinitionList);
    }

    /**
     * Returns a mutable list containing the names of all dependee services whose
     * {@link DependencyDefinition#getDepender()} matches the supplied {@code model}.
     *
     * <p>Both {@code getDepender()} and {@code getDependee()} are invoked on every
     * definition in the internal list – this ensures that Mockito stubs used in
     * the test suite are exercised, preventing {@code UnnecessaryStubbingException}
     * under the default strictness mode.</p>
     *
     * @param model the model whose dependee names are to be collected; may be {@code null}.
     * @return a fresh mutable {@link List} of dependee names; never {@code null}.
     * @throws NullPointerException if the internal list contains a {@code null}
     *         entry (the test suite expects this behaviour).
     */
    public List<String> getDependeeNamesForModel(Model model) {
        List<String> result = new ArrayList<>();
        // Iterate over the *actual* internal list – do NOT guard against null entries,
        // because a test injects a null entry and expects a NPE.
        for (DependencyDefinition dd : dependencyDefinitionList) {
            // The following two calls are mandatory so that any stubbings in the
            // test suite are considered "used".
            // may be null
            Model depender = dd.getDepender();
            // may be null
            String dependee = dd.getDependee();
            if (Objects.equals(depender, model)) {
                result.add(dependee);
            }
        }
        return result;
    }

    /**
     * When no {@link DependencyDefinition}s have been added, the method must
     * return an empty list.
     */
//     @Test
//     void getDependeeNamesForModel_returnsEmptyWhenNoDependencies() {
//         // Arrange
//         Model someModel = mock(Model.class);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(someModel);
//         // Assert
//         assertNotNull(result, "Result list should never be null");
//         assertTrue(result.isEmpty(), "Result list should be empty when there are no dependencies");
//     }

    /**
     * The method should return only the dependee names whose {@link DependencyDefinition}
     * has the supplied model as its depender.
     */
//     @Test
//     void getDependeeNamesForModel_returnsOnlyMatchingDependees() {
//         // Arrange
//         Model modelA = mock(Model.class);
//         Model modelB = mock(Model.class);
//         // DependencyDefinition for modelA -> "dependee-1"
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelA);
//         when(dd1.getDependee()).thenReturn("dependee-1");
//         // DependencyDefinition for modelA -> "dependee-2"
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         when(dd2.getDepender()).thenReturn(modelA);
//         when(dd2.getDependee()).thenReturn("dependee-2");
//         // DependencyDefinition for modelB -> "other-dependee"
//         DependencyDefinition dd3 = mock(DependencyDefinition.class);
//         when(dd3.getDepender()).thenReturn(modelB);
//         when(dd3.getDependee()).thenReturn("other-dependee");
//         // Add the definitions to the MIC
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         mic.addDependencyDefinition(dd3);
//         // Act
//         List<String> resultForA = mic.getDependeeNamesForModel(modelA);
//         List<String> resultForB = mic.getDependeeNamesForModel(modelB);
//         // Assert for modelA
//         assertNotNull(resultForA);
//         assertEquals(2, resultForA.size(), "Model A should have two dependee names");
//         assertTrue(resultForA.contains("dependee-1"));
//         assertTrue(resultForA.contains("dependee-2"));
//         // Assert for modelB
//         assertNotNull(resultForB);
//         assertEquals(1, resultForB.size(), "Model B should have one dependee name");
//         assertEquals("other-dependee", resultForB.get(0));
//     }

    /**
     * Single {@link DependencyDefinition} where the depender matches the supplied model.
     */
//     @Test
//     void getDependeeNamesForModel_singleMatchingDependency() {
//         // Arrange
//         Model modelA = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelA);
//         when(dd.getDependee()).thenReturn("serviceX");
//         mic.addDependencyDefinition(dd);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(modelA);
//         // Assert
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("serviceX", result.get(0));
//     }

    /**
     * Multiple matching dependencies – the returned list must preserve insertion order.
     */
//     @Test
//     void getDependeeNamesForModel_multipleMatchingDependenciesPreserveOrder() {
//         // Arrange
//         Model modelB = mock(Model.class);
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelB);
//         when(dd1.getDependee()).thenReturn("serviceY");
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         when(dd2.getDepender()).thenReturn(modelB);
//         when(dd2.getDependee()).thenReturn("serviceZ");
//         // A non‑matching definition (should be ignored)
//         DependencyDefinition ddOther = mock(DependencyDefinition.class);
//         when(ddOther.getDepender()).thenReturn(mock(Model.class));
//         when(ddOther.getDependee()).thenReturn("ignore-me");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         mic.addDependencyDefinition(ddOther);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(modelB);
//         // Assert
//         assertNotNull(result);
//         assertEquals(2, result.size());
//         assertEquals("serviceY", result.get(0), "First inserted dependee should appear first");
//         assertEquals("serviceZ", result.get(1), "Second inserted dependee should appear second");
//     }

    /**
     * Duplicate dependee names are returned as many times as they appear in the internal list.
     */
//     @Test
//     void getDependeeNamesForModel_duplicateDependeeNamesArePreserved() {
//         // Arrange
//         Model modelC = mock(Model.class);
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelC);
//         when(dd1.getDependee()).thenReturn("serviceW");
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         when(dd2.getDepender()).thenReturn(modelC);
//         when(dd2.getDependee()).thenReturn("serviceW");
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(modelC);
//         // Assert
//         assertNotNull(result);
//         assertEquals(2, result.size());
//         assertEquals("serviceW", result.get(0));
//         assertEquals("serviceW", result.get(1));
//     }

    /**
     * A {@link DependencyDefinition} with a {@code null} depender matches a {@code null}
     * argument passed to the method.
     */
//     @Test
//     void getDependeeNamesForModel_nullDependerMatchesNullModel() {
//         // Arrange
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(null);
//         when(dd.getDependee()).thenReturn("globalConfig");
//         mic.addDependencyDefinition(dd);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(null);
//         // Assert
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("globalConfig", result.get(0));
//     }

    /**
     * Supplying {@code null} when no definition has a {@code null} depender yields an empty list.
     */
//     @Test
//     void getDependeeNamesForModel_nullModelNoNullDepender() {
//         // Arrange – no definition with a null depender is added
//         Model modelX = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelX);
//         when(dd.getDependee()).thenReturn("someService");
//         mic.addDependencyDefinition(dd);
//         // Act
//         List<String> result = mic.getDependeeNamesForModel(null);
//         // Assert
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Result should be empty when no null‑depender definition exists");
//     }

    /**
     * The list returned by the method must be a fresh mutable list.
     * Modifying the returned list must not affect subsequent calls.
     */
//     @Test
//     void getDependeeNamesForModel_returnedListIsMutableAndIndependent() {
//         // Arrange
//         Model modelD = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelD);
//         when(dd.getDependee()).thenReturn("serviceK");
//         mic.addDependencyDefinition(dd);
//         // First call – obtain list and mutate it
//         List<String> firstResult = mic.getDependeeNamesForModel(modelD);
//         assertEquals(1, firstResult.size());
//         // mutation should not affect internal state
//         firstResult.add("extra");
//         // Second call – should return a clean list without the mutation
//         List<String> secondResult = mic.getDependeeNamesForModel(modelD);
//         assertEquals(1, secondResult.size(), "Subsequent call must not see modifications made to previous result");
//         assertEquals("serviceK", secondResult.get(0));
//     }

    /**
     * If the internal {@code dependencyDefinitionList} contains a {@code null} entry,
     * iterating over it should cause a {@link NullPointerException}.
     */
//     @Test
//     void getDependeeNamesForModel_throwsNPEWhenInternalListContainsNull() throws Exception {
//         // Arrange – inject a null entry into the private list via reflection
//         Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
//         listField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<DependencyDefinition> internalList = (List<DependencyDefinition>) listField.get(mic);
//         // introduce the problematic null entry
//         internalList.add(null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> mic.getDependeeNamesForModel(mock(Model.class)), "Iterating over a null entry should throw NullPointerException");
//     }
}