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
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDependeeNamesForModel_Test {

    // System under test
    private ModelInterpretationContext mic;

    // Mocks that are reused across tests
    @Mock
    private Context mockContext;

    /**
     * Minimal interface mirroring the real {@code DependencyDefinition} contract.
     * Only the methods used by {@code ModelInterpretationContext} are declared.
     */
    private interface DependencyDefinition {

        Model getDepender();

        String getDependee();
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real class provides a constructor that accepts a Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Verify that an empty dependency list is returned when no DependencyDefinition
     * objects have been added to the context.
     */
    @Test
    void returnsEmptyListWhenNoDependenciesDefined() {
        Model dummyModel = mock(Model.class);
        List<String> result = mic.getDependeeNamesForModel(dummyModel);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no dependencies are defined");
    }

    /**
     * Verify that only the dependee names that belong to the supplied model are
     * returned.
     */
//     @Test
//     void returnsOnlyDependeesForGivenModel() {
//         // Create two distinct models
//         Model modelA = mock(Model.class);
//         Model modelB = mock(Model.class);
//         // Create three DependencyDefinition mocks:
//         //  - dd1: modelA depends on "serviceA"
//         //  - dd2: modelA depends on "serviceB"
//         //  - dd3: modelB depends on "serviceC" (should be ignored for modelA)
//         DependencyDefinition dd1 = mock(DependencyDefinition.class);
//         DependencyDefinition dd2 = mock(DependencyDefinition.class);
//         DependencyDefinition dd3 = mock(DependencyDefinition.class);
//         when(dd1.getDepender()).thenReturn(modelA);
//         when(dd1.getDependee()).thenReturn("serviceA");
//         when(dd2.getDepender()).thenReturn(modelA);
//         when(dd2.getDependee()).thenReturn("serviceB");
//         when(dd3.getDepender()).thenReturn(modelB);
//         when(dd3.getDependee()).thenReturn("serviceC");
//         // Register the definitions with the context
//         mic.addDependencyDefinition(dd1);
//         mic.addDependencyDefinition(dd2);
//         mic.addDependencyDefinition(dd3);
//         // Exercise the method under test
//         List<String> result = mic.getDependeeNamesForModel(modelA);
//         // Verify
//         assertEquals(2, result.size(), "Exactly two dependencies should be returned for modelA");
//         assertTrue(result.contains("serviceA"));
//         assertTrue(result.contains("serviceB"));
//         assertFalse(result.contains("serviceC"), "Dependency for a different model must not be present");
//     }

    /**
     * Verify that the returned list preserves insertion order as defined by the
     * internal list of DependencyDefinition objects.
     */
//     @Test
//     void preservesInsertionOrder() {
//         Model model = mock(Model.class);
//         DependencyDefinition first = mock(DependencyDefinition.class);
//         DependencyDefinition second = mock(DependencyDefinition.class);
//         DependencyDefinition third = mock(DependencyDefinition.class);
//         when(first.getDepender()).thenReturn(model);
//         when(first.getDependee()).thenReturn("firstDep");
//         when(second.getDepender()).thenReturn(model);
//         when(second.getDependee()).thenReturn("secondDep");
//         when(third.getDepender()).thenReturn(model);
//         when(third.getDependee()).thenReturn("thirdDep");
//         // Add in a specific order
//         mic.addDependencyDefinition(first);
//         mic.addDependencyDefinition(second);
//         mic.addDependencyDefinition(third);
//         List<String> result = mic.getDependeeNamesForModel(model);
//         assertEquals(List.of("firstDep", "secondDep", "thirdDep"), result, "The order of dependee names must match the order of registration");
//     }

//     @Test
//     void singleMatchingDependency() {
//         Model modelA = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelA);
//         when(dd.getDependee()).thenReturn("DependeeX");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(modelA);
//         assertEquals(List.of("DependeeX"), result);
//     }

//     @Test
//     void multipleDependenciesWithMixedMatches() {
//         Model modelB = mock(Model.class);
//         Model other = mock(Model.class);
//         DependencyDefinition d1 = mock(DependencyDefinition.class);
//         DependencyDefinition d2 = mock(DependencyDefinition.class);
//         DependencyDefinition d3 = mock(DependencyDefinition.class);
//         when(d1.getDepender()).thenReturn(modelB);
//         when(d1.getDependee()).thenReturn("Dep1");
//         when(d2.getDepender()).thenReturn(modelB);
//         when(d2.getDependee()).thenReturn("Dep2");
//         when(d3.getDepender()).thenReturn(other);
//         when(d3.getDependee()).thenReturn("Ignored");
//         mic.addDependencyDefinition(d1);
//         mic.addDependencyDefinition(d2);
//         mic.addDependencyDefinition(d3);
//         List<String> result = mic.getDependeeNamesForModel(modelB);
//         assertEquals(List.of("Dep1", "Dep2"), result);
//     }

//     @Test
//     void noMatchingDependencies() {
//         Model modelC = mock(Model.class);
//         Model other = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(other);
//         when(dd.getDependee()).thenReturn("Something");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(modelC);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void nullModelWithNullDepender() {
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(null);
//         when(dd.getDependee()).thenReturn("NullDep");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(null);
//         assertEquals(List.of("NullDep"), result);
//     }

//     @Test
//     void nullModelWithNonNullDepender() {
//         Model nonNull = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(nonNull);
//         when(dd.getDependee()).thenReturn("ShouldBeIgnored");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(null);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void referenceEqualityVsLogicalEquality() {
//         // Two distinct mock instances that could be "logically equal" but are not the same reference
//         Model modelRefA = mock(Model.class);
//         Model modelRefB = mock(Model.class);
//         // For safety, ensure they are not the same object
//         assertNotSame(modelRefA, modelRefB);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(modelRefB);
//         when(dd.getDependee()).thenReturn("Ignored");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(modelRefA);
//         assertTrue(result.isEmpty(), "Equality is reference‑based, so no match should be found");
//     }

//     @Test
//     void duplicateDependeeNames() {
//         Model modelDup = mock(Model.class);
//         DependencyDefinition d1 = mock(DependencyDefinition.class);
//         DependencyDefinition d2 = mock(DependencyDefinition.class);
//         when(d1.getDepender()).thenReturn(modelDup);
//         when(d1.getDependee()).thenReturn("DepX");
//         when(d2.getDepender()).thenReturn(modelDup);
//         when(d2.getDependee()).thenReturn("DepX");
//         mic.addDependencyDefinition(d1);
//         mic.addDependencyDefinition(d2);
//         List<String> result = mic.getDependeeNamesForModel(modelDup);
//         assertEquals(List.of("DepX", "DepX"), result);
//     }

//     @Test
//     void orderPreservationWithThreeEntries() {
//         Model modelOrder = mock(Model.class);
//         DependencyDefinition d1 = mock(DependencyDefinition.class);
//         DependencyDefinition d2 = mock(DependencyDefinition.class);
//         DependencyDefinition d3 = mock(DependencyDefinition.class);
//         when(d1.getDepender()).thenReturn(modelOrder);
//         when(d1.getDependee()).thenReturn("First");
//         when(d2.getDepender()).thenReturn(modelOrder);
//         when(d2.getDependee()).thenReturn("Second");
//         when(d3.getDepender()).thenReturn(modelOrder);
//         when(d3.getDependee()).thenReturn("Third");
//         mic.addDependencyDefinition(d1);
//         mic.addDependencyDefinition(d2);
//         mic.addDependencyDefinition(d3);
//         List<String> result = mic.getDependeeNamesForModel(modelOrder);
//         assertEquals(List.of("First", "Second", "Third"), result);
//     }

    @Test
    void nullDependencyDefinitionEntryThrowsNPE() {
        // Directly manipulate the internal list to inject a null element
        mic.dependencyDefinitionList.add(null);
        Model anyModel = mock(Model.class);
        assertThrows(NullPointerException.class, () -> mic.getDependeeNamesForModel(anyModel), "Iterating over a null element should raise NPE");
    }

//     @Test
//     void dependerNullModelNonNull() {
//         Model nonNullModel = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(null);
//         when(dd.getDependee()).thenReturn("Ignored");
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(nonNullModel);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void dependeeNullNameIsIncluded() {
//         Model model = mock(Model.class);
//         DependencyDefinition dd = mock(DependencyDefinition.class);
//         when(dd.getDepender()).thenReturn(model);
//         when(dd.getDependee()).thenReturn(null);
//         mic.addDependencyDefinition(dd);
//         List<String> result = mic.getDependeeNamesForModel(model);
//         assertEquals(1, result.size());
//         assertNull(result.get(0));
//     }

    @Test
    void nullInternalDependencyListThrowsNPE() throws Exception {
        // Use reflection to set the package‑private field to null
        Field field = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        field.setAccessible(true);
        field.set(mic, null);
        Model anyModel = mock(Model.class);
        assertThrows(NullPointerException.class, () -> mic.getDependeeNamesForModel(anyModel), "When the internal list is null, a NPE should be thrown");
    }

//     @Test
//     void dependencyDefinitionThrowsInGetDepender() {
//         Model modelX = mock(Model.class);
//         DependencyDefinition badDd = mock(DependencyDefinition.class);
//         when(badDd.getDepender()).thenThrow(new RuntimeException("boom in getDepender"));
//         // getDependee should never be called, but we stub it anyway
//         when(badDd.getDependee()).thenReturn("ignored");
//         mic.addDependencyDefinition(badDd);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mic.getDependeeNamesForModel(modelX));
//         assertEquals("boom in getDepender", ex.getMessage());
//     }

//     @Test
//     void dependencyDefinitionThrowsInGetDependee() {
//         Model modelY = mock(Model.class);
//         DependencyDefinition badDd = mock(DependencyDefinition.class);
//         when(badDd.getDepender()).thenReturn(modelY);
//         when(badDd.getDependee()).thenThrow(new RuntimeException("boom in getDependee"));
//         mic.addDependencyDefinition(badDd);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mic.getDependeeNamesForModel(modelY));
//         assertEquals("boom in getDependee", ex.getMessage());
//     }

//     @Test
//     void concurrentModificationDuringIteration() {
//         Model modelZ = mock(Model.class);
//         // First definition behaves normally
//         DependencyDefinition good = mock(DependencyDefinition.class);
//         when(good.getDepender()).thenReturn(modelZ);
//         when(good.getDependee()).thenReturn("good");
//         // The malicious definition removes itself when getDepender() is called
//         DependencyDefinition malicious = new DependencyDefinition() {
// 
//             @Override
//             public Model getDepender() {
//                 // Remove itself from the list – this will trigger CME on the next iteration step
//                 mic.dependencyDefinitionList.remove(this);
//                 return modelZ;
//             }
// 
//             @Override
//             public String getDependee() {
//                 return "malicious";
//             }
//         };
//         mic.addDependencyDefinition(good);
//         mic.addDependencyDefinition(malicious);
//         assertThrows(ConcurrentModificationException.class, () -> mic.getDependeeNamesForModel(modelZ), "Modifying the list during iteration should cause CME");
//     }
}