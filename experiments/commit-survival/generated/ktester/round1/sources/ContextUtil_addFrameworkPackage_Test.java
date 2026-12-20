package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addFrameworkPackage_Test {

    @Mock
    private Context // mocked dependency
    mockContext;

    // system under test
    private ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked Context.
        // ContextUtil has a constructor that accepts a Context (as used in the original test framework).
        contextUtil = new ContextUtil(mockContext);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// When the list does not contain the given package, the method should add it.
        Arguments.of(List.of("com.example"), "org.example", List.of("com.example", "org.example"), null, "Add new package to non‑empty list"), // When the list already contains the given package, the method must leave the list unchanged.
        Arguments.of(List.of("org.example"), "org.example", List.of("org.example"), null, "Do not add duplicate package"), // Adding to an empty list should result in a list containing only the new package.
        Arguments.of(Collections.emptyList(), "net.sample", List.of("net.sample"), null, "Add package to empty list"));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Passing a null list should throw NullPointerException (frameworkPackages is dereferenced).
        Arguments.of(null, "org.example", null, NullPointerException.class, "Null list should cause NPE"), // If packageName is null and the list does not already contain null, the method adds null.
        Arguments.of(List.of("org.example"), null, Arrays.asList("org.example", null), null, "Add null package when not present"), // When the list already contains null, adding a null package should not change the list.
        Arguments.of(Arrays.asList((String) null), null, Collections.singletonList(null), null, "Do not add duplicate null"));
    }

    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(// Package name differs only by case; `contains` is case‑sensitive, so the new value should be added.
        Arguments.of(List.of("org.example", "com.test"), "ORG.EXAMPLE", List.of("org.example", "com.test", "ORG.EXAMPLE"), null, "Case‑sensitive addition"), // Package name has leading/trailing whitespace; it is a distinct string and should be added.
        Arguments.of(List.of("org.example"), " org.example ", List.of("org.example", " org.example "), null, "Whitespace‑sensitive addition"));
    }

    private static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(// Empty string is already present; method must not add a duplicate.
        Arguments.of(List.of(""), "", List.of(""), null, "Do not duplicate empty string"), // Adding an empty string to an empty list should result in a list containing only the empty string.
        Arguments.of(Collections.emptyList(), "", List.of(""), null, "Add empty string to empty list"));
    }

    private static Stream<Arguments> duplicateElementsProvider() {
        return Stream.of(// The list already contains duplicate entries of the same package; the method should detect containment and leave the list unchanged.
        Arguments.of(List.of("org.example", "org.example"), "org.example", List.of("org.example", "org.example"), null, "Do not add duplicate when list already has duplicates"), // List already contains a `null` element; adding `null` again must not modify the list.
        Arguments.of(Arrays.asList(null, "org.example"), null, Arrays.asList(null, "org.example"), null, "Do not duplicate existing null element"));
    }

    @Test
    void shouldAddPackageWhenNotPresent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        String newPackage = "com.example";
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, newPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "The list should contain exactly one element after adding a new package");
        assertTrue(frameworkPackages.contains(newPackage), "The newly added package should be present in the list");
    }

    @Test
    void shouldNotAddDuplicatePackage() {
        // given
        String existingPackage = "org.example";
        List<String> frameworkPackages = new ArrayList<>();
        // already present
        frameworkPackages.add(existingPackage);
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, existingPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "The list size should remain unchanged when the package already exists");
        assertTrue(frameworkPackages.contains(existingPackage), "The existing package should still be present");
    }

    /* --------------------------------------------------------------
     *  Basic functionality
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionality(List<String> initialList, String packageName, List<String> expectedResult, Class<? extends Throwable> expectedException, String description) {
        // given
        List<String> frameworkPackages = new ArrayList<>(initialList);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> contextUtil.addFrameworkPackage(frameworkPackages, packageName), description);
        } else {
            contextUtil.addFrameworkPackage(frameworkPackages, packageName);
            assertEquals(expectedResult, frameworkPackages, description);
        }
    }

    /* --------------------------------------------------------------
     *  Edge cases / null handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("edgeCasesProvider")
    void edgeCasesNullHandling(List<String> initialList, String packageName, List<String> expectedResult, Class<? extends Throwable> expectedException, String description) {
        // given
        List<String> frameworkPackages = (initialList == null) ? null : new ArrayList<>(initialList);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> contextUtil.addFrameworkPackage(frameworkPackages, packageName), description);
        } else {
            contextUtil.addFrameworkPackage(frameworkPackages, packageName);
            assertEquals(expectedResult, frameworkPackages, description);
        }
    }

    /* --------------------------------------------------------------
     *  Case sensitivity and whitespace
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("caseSensitivityProvider")
    void caseSensitivityAndWhitespace(List<String> initialList, String packageName, List<String> expectedResult, Class<? extends Throwable> expectedException, String description) {
        // given
        List<String> frameworkPackages = new ArrayList<>(initialList);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> contextUtil.addFrameworkPackage(frameworkPackages, packageName), description);
        } else {
            contextUtil.addFrameworkPackage(frameworkPackages, packageName);
            assertEquals(expectedResult, frameworkPackages, description);
        }
    }

    /* --------------------------------------------------------------
     *  Empty and whitespace strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("emptyAndWhitespaceProvider")
    void emptyAndWhitespaceStrings(List<String> initialList, String packageName, List<String> expectedResult, Class<? extends Throwable> expectedException, String description) {
        // given
        List<String> frameworkPackages = new ArrayList<>(initialList);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> contextUtil.addFrameworkPackage(frameworkPackages, packageName), description);
        } else {
            contextUtil.addFrameworkPackage(frameworkPackages, packageName);
            assertEquals(expectedResult, frameworkPackages, description);
        }
    }

    /* --------------------------------------------------------------
     *  Immutable list handling
     * -------------------------------------------------------------- */
    @Test
    void immutableListHandling() {
        // given
        List<String> mutable = new ArrayList<>(List.of("org.example"));
        List<String> unmodifiable = Collections.unmodifiableList(mutable);
        String newPkg = "new.pkg";
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addFrameworkPackage(unmodifiable, newPkg), "Adding to an unmodifiable list must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------
     *  Duplicate elements already present
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("duplicateElementsProvider")
    void duplicateElementsAlreadyPresent(List<String> initialList, String packageName, List<String> expectedResult, Class<? extends Throwable> expectedException, String description) {
        // given
        List<String> frameworkPackages = new ArrayList<>(initialList);
        // when / then
        if (expectedException != null) {
            assertThrows(expectedException, () -> contextUtil.addFrameworkPackage(frameworkPackages, packageName), description);
        } else {
            contextUtil.addFrameworkPackage(frameworkPackages, packageName);
            assertEquals(expectedResult, frameworkPackages, description);
        }
    }
}