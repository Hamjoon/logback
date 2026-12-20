package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_hasDependers_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // A mock Context is sufficient – the constructor only stores the reference.
        mockContext = org.mockito.Mockito.mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean dependency list.
        mic.dependencyDefinitionList.clear();
    }

    private static Stream<String> invalidInputProvider() {
        return Stream.of(null, "", "   ");
    }

    /**
     * Helper that creates a DependencyDefinition whose {@code dependee} is a mocked {@link Model}
     *  returning the supplied {@code dependeeName} from {@code getName()}.
     */
//     private static DependencyDefinition depDef(String dependeeName, String dependent) {
//         // Create a mock Model that returns the desired name.
//         Model mockModel = org.mockito.Mockito.mock(Model.class);
//         org.mockito.Mockito.when(mockModel.getName()).thenReturn(dependeeName);
//         // DependencyDefinition expects a Model (the dependee) and the dependent name.
//         return new DependencyDefinition(mockModel, dependent);
//     }

    @Test
    void hasDependers_returnsTrue_whenDependeeIsPresent() {
        // Arrange – create a DependencyDefinition whose dependee matches the query
        DependencyDefinition dd = depDef("myAppender", "someDependent");
        mic.dependencyDefinitionList.add(dd);
        // Act
        boolean result = mic.hasDependers("myAppender");
        // Assert
        assertTrue(result, "hasDependers should return true when the dependee name is present");
    }

    @Test
    void hasDependers_returnsFalse_whenDependeeIsAbsent() {
        // Arrange – a definition with a different dependee.
        mic.dependencyDefinitionList.add(depDef("otherDep", "someDependent"));
        // Act
        boolean result = mic.hasDependers("myDep");
        // Assert
        assertFalse(result, "hasDependers should return false when the dependee name is not present");
    }

    @Test
    void hasDependers_returnsFalse_forNullOrEmptyInput() {
        // Arrange – add a normal definition to prove the method does not throw
        mic.dependencyDefinitionList.add(depDef("someAppender", "dependent"));
        // Act & Assert
        assertFalse(mic.hasDependers(null), "Null dependeeName should yield false");
        assertFalse(mic.hasDependers(""), "Empty dependeeName should yield false");
        assertFalse(mic.hasDependers("   "), "Blank dependeeName should yield false");
    }

    /* ------------------------------------------------------------
     *  Input validation tests (null / empty / blank)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] dependeeName=''{0}'' → false")
    @MethodSource("invalidInputProvider")
    void hasDependers_returnsFalse_forInvalidInput(String invalidInput) {
        // No dependencies are added – the list is empty by default.
        boolean result = mic.hasDependers(invalidInput);
        assertFalse(result, "Method should return false for null/empty/blank input");
    }

    /* ------------------------------------------------------------
     *  Multiple dependencies with exactly one match
     * ------------------------------------------------------------ */
    @Test
    void hasDependers_returnsTrue_whenOneOfMultipleDependeesMatches() {
        mic.dependencyDefinitionList.add(depDef("firstDep", "d1"));
        mic.dependencyDefinitionList.add(depDef("targetDep", "d2"));
        mic.dependencyDefinitionList.add(depDef("lastDep", "d3"));
        boolean result = mic.hasDependers("targetDep");
        assertTrue(result, "Method must detect the matching entry among many definitions");
    }

    /* ------------------------------------------------------------
     *  Case‑sensitivity test
     * ------------------------------------------------------------ */
    @Test
    void hasDependers_isCaseSensitive() {
        mic.dependencyDefinitionList.add(depDef("MyDep", "d"));
        boolean result = mic.hasDependers("mydep");
        assertFalse(result, "Lookup is case‑sensitive; different capitalisation must yield false");
    }

    /* ------------------------------------------------------------
     *  Whitespace handling test
     * ------------------------------------------------------------ */
    @Test
    void hasDependers_doesNotTrimQueryString() {
        mic.dependencyDefinitionList.add(depDef("myDep", "d"));
        boolean result = mic.hasDependers("  myDep  ");
        assertFalse(result, "Method does not trim the supplied name before comparison");
    }

    /* ------------------------------------------------------------
     *  DependencyDefinition with a null 'dependee' field – expect NPE
     * ------------------------------------------------------------ */
    @Test
    void hasDependers_throwsNPE_whenDependeeFieldIsNull() {
        // DependencyDefinition whose dependee is null.
        DependencyDefinition dd = new DependencyDefinition(null, "someDependent");
        mic.dependencyDefinitionList.add(dd);
        assertThrows(NullPointerException.class, () -> mic.hasDependers("anyName"), "Accessing dd.dependee.equals(...) should throw NPE when dependee is null");
    }

    /* ------------------------------------------------------------
     *  Null element inside the dependency list – expect NPE
     * ------------------------------------------------------------ */
    @Test
    void hasDependers_throwsNPE_whenDependencyDefinitionIsNull() {
        // deliberately insert a null element
        mic.dependencyDefinitionList.add(null);
        assertThrows(NullPointerException.class, () -> mic.hasDependers("anyName"), "Iterating over a null DependencyDefinition should cause NPE");
    }
}