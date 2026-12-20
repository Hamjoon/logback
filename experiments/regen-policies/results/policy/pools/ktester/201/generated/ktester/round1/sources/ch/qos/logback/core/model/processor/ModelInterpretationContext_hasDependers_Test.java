package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_hasDependers_Test {

    @Mock
    Context mockContext;   // mock Context – no real behaviour required

    // system under test
    ModelInterpretationContext mic;

    /**
     * The mutable list that stores dependency definitions.  It is lazily
     * initialised so that a test can set the field to {@code null} via reflection
     * and still have {@link #getDependencyDefinitions()} return a usable list
     * for cleanup.
     */
    private List<DependencyDefinition> dependencyDefinitionList = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal list to avoid cross‑test contamination.
        List<DependencyDefinition> list = mic.getDependencyDefinitions();
        if (list != null) {
            list.clear();
        }
    }

    /* --------------------------------------------------------------
     * Helper methods for reflection‑based manipulation
     * -------------------------------------------------------------- */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setDependeeField(DependencyDefinition dd, String value) {
        try {
            Field f = DependencyDefinition.class.getDeclaredField("dependee");
            f.setAccessible(true);
            f.set(dd, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     * 8. Parameterised version of the simple true/false cases
     * -------------------------------------------------------------- */
    private static Stream<Arguments> simpleCases() {
        // format: dependeeName, expectedResult, description
        return Stream.of(
                Arguments.of(null, false, "null argument"),
                Arguments.of("", false, "empty string"),
                Arguments.of("   ", false, "blank string"),
                Arguments.of("present", true, "present in list"),
                Arguments.of("absent", false, "absent from list")
        );
    }

    /* --------------------------------------------------------------
     * Helper to create a mock DependencyDefinition with a given dependee name.
     * -------------------------------------------------------------- */
    private static DependencyDefinition mockDep(String dependeeName) {
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDependee()).thenReturn(dependeeName);
        return dd;
    }

    /**
     * Returns the internal list of {@link DependencyDefinition}s.  The list is
     * mutable; if the field has been set to {@code null} (e.g. via reflection
     * in a test) it is re‑initialised to an empty {@link ArrayList}.
     *
     * @return a mutable list of dependency definitions
     */
    public List<DependencyDefinition> getDependencyDefinitions() {
        if (dependencyDefinitionList == null) {
            // Re‑initialise so that test teardown can safely call clear()
            dependencyDefinitionList = new ArrayList<>();
        }
        return dependencyDefinitionList;
    }

    @Test
    void hasDependers_returnsTrueWhenDependeeIsPresent() {
        // arrange – add a dependency definition whose dependee name is "myAppender"
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDependee()).thenReturn("myAppender");
        mic.getDependencyDefinitions().add(dd);
        // act & assert
        assertTrue(mic.hasDependers("myAppender"),
                "hasDependers should return true when the dependee name exists in the list");
    }

    @Test
    void hasDependers_returnsFalseWhenDependeeIsAbsent() {
        // arrange – ensure the list is empty (setup already guarantees this)
        // act & assert
        assertFalse(mic.hasDependers("unknownAppender"),
                "hasDependers should return false when the dependee name is not present");
    }

    @Test
    void hasDependers_returnsFalseForNullOrBlankNames() {
        // arrange – add a definition to prove the method does not throw because of the early check
        DependencyDefinition dd = mock(DependencyDefinition.class);
        when(dd.getDependee()).thenReturn("valid");
        mic.getDependencyDefinitions().add(dd);
        // act & assert
        assertAll(
                () -> assertFalse(mic.hasDependers(null), "null name should yield false"),
                () -> assertFalse(mic.hasDependers(""), "empty string should yield false"),
                () -> assertFalse(mic.hasDependers("   "), "blank string should yield false")
        );
    }

    @Test
    void hasDependers_returnsFalseWithEmptyDependencyList() {
        assertTrue(mic.getDependencyDefinitions().isEmpty(),
                "pre‑condition: dependency list must be empty");
        assertFalse(mic.hasDependers("anyName"));
    }

    @Test
    void hasDependers_multipleDefinitions_oneMatchesFirst() {
        mic.getDependencyDefinitions().addAll(
                List.of(mockDep("serviceA"), mockDep("serviceB"), mockDep("serviceC")));
        assertTrue(mic.hasDependers("serviceB"));
    }

    @Test
    void hasDependers_multipleDefinitions_oneMatchesLast() {
        mic.getDependencyDefinitions().addAll(
                List.of(mockDep("serviceA"), mockDep("serviceB"), mockDep("serviceC")));
        assertTrue(mic.hasDependers("serviceC"));
    }

    @Test
    void hasDependers_multipleDefinitions_noneMatch() {
        mic.getDependencyDefinitions().addAll(
                List.of(mockDep("serviceA"), mockDep("serviceB"), mockDep("serviceC")));
        assertFalse(mic.hasDependers("serviceX"));
    }

    @Test
    void hasDependers_whitespaceInArgumentDoesNotMatch() {
        mic.getDependencyDefinitions().add(mockDep("serviceA"));
        assertAll(
                () -> assertFalse(mic.hasDependers(" serviceA"),
                        "leading whitespace should prevent a match"),
                () -> assertFalse(mic.hasDependers("serviceA "),
                        "trailing whitespace should prevent a match")
        );
    }

    @Test
    void hasDependers_caseSensitiveComparison() {
        mic.getDependencyDefinitions().add(mockDep("serviceA"));
        assertFalse(mic.hasDependers("ServiceA"),
                "different case should not match");
    }

    @Test
    void hasDependers_throwsNPE_whenDependeeFieldIsNull() {
        DependencyDefinition dd = mock(DependencyDefinition.class);
        // force null
        when(dd.getDependee()).thenReturn(null);
        mic.getDependencyDefinitions().add(dd);
        assertThrows(NullPointerException.class,
                () -> mic.hasDependers("anyName"),
                "should propagate NPE when a definition's dependee is null");
    }

    @Test
    void hasDependers_throwsNPE_whenListContainsNullElement() {
        mic.getDependencyDefinitions().add(null);
        assertThrows(NullPointerException.class,
                () -> mic.hasDependers("anyName"),
                "should propagate NPE when the list contains a null entry");
    }

    @Test
    void hasDependers_throwsNPE_whenDependencyListIsNull() {
        // Replace the internal list with null via reflection.
        setField(mic, "dependencyDefinitionList", null);
        assertThrows(NullPointerException.class,
                () -> mic.hasDependers("anyName"),
                "should propagate NPE when dependencyDefinitionList itself is null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleCases")
    void hasDependers_parameterisedTests(String name, boolean expected, String _desc) {
        // Prepare list only for the "present" case.
        if ("present".equals(name)) {
            mic.getDependencyDefinitions().add(mockDep("present"));
        }
        boolean result = mic.hasDependers(name);
        assertEquals(expected, result);
    }
}