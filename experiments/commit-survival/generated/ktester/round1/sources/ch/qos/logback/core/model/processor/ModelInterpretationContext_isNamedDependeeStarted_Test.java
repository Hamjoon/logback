package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_isNamedDependeeStarted_Test {

    @Mock
    Context // mocked Context required by the constructor
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<Arguments> basicCasesProvider() {
        return Stream.of(// No dependees have been marked – should return false for any name
        Arguments.of(Collections.emptyList(), "anyName", false, "When no named dependees have been marked as started, the method should return false for any arbitrary name."), // Single started dependee, query the same name – true
        Arguments.of(Collections.singletonList("serviceA"), "serviceA", true, "After calling markStartOfNamedDependee(\"serviceA\"), isNamedDependeeStarted(\"serviceA\") must return true."), // Single started dependee, query a different name – false
        Arguments.of(Collections.singletonList("serviceA"), "serviceB", false, "Even if another dependee (\"serviceA\") has been marked as started, a different name (\"serviceB\") should still return false."), // Case‑sensitivity check
        Arguments.of(Collections.singletonList("ServiceA"), "servicea", false, "The check is case‑sensitive; after marking \"ServiceA\", querying \"servicea\" (different case) must return false."), // Null argument when list does not contain null – false, no exception
        Arguments.of(Collections.emptyList(), null, false, "When the argument is null and no null entry exists in the startedDependees list, the method should safely return false (no exception)."), // Null argument when null has been added – true
        Arguments.of(Collections.singletonList(null), null, true, "If a null value has been explicitly added via markStartOfNamedDependee(null), isNamedDependeeStarted(null) must return true."));
    }

    private static Stream<Arguments> additionalCasesProvider() {
        // Helper list for the scenario where multiple distinct dependees are marked
        List<String> multipleMarks = Arrays.asList("alpha", "beta", "gamma");
        return Stream.of(// Query each of the previously marked names – true
        Arguments.of(multipleMarks, "alpha", true, "After marking multiple dependees (\"alpha\", \"beta\", \"gamma\"), querying each individually must return true."), Arguments.of(multipleMarks, "beta", true, "Continuation of the previous scenario: \"beta\" was also marked and should be reported as started."), Arguments.of(multipleMarks, "gamma", true, "Continuation of the previous scenario: \"gamma\" was also marked and should be reported as started."), // Duplicate marking – still true
        Arguments.of(Arrays.asList("dup", "dup"), "dup", true, "Marking the same dependee name (\"dup\") twice must not affect the result; the method should still return true."), // Empty string as a valid name
        Arguments.of(Collections.singletonList(""), "", true, "An empty string can be a valid dependee name; after marking \"\" the method must return true for the empty string."), // Empty string marked, non‑empty queried – false
        Arguments.of(Collections.singletonList(""), "nonEmpty", false, "When only the empty string has been marked, any non‑empty name (e.g., \"nonEmpty\") must return false."), // Whitespace‑containing name – exact match true
        Arguments.of(Collections.singletonList("  spaced  "), "  spaced  ", true, "Names containing leading/trailing whitespace are treated as distinct strings; after marking \"  spaced  \" the same exact string must be reported as started."), // Whitespace‑containing name – trimmed version false
        Arguments.of(Collections.singletonList("  spaced  "), "spaced", false, "A trimmed version of a whitespace‑containing name is not considered equal; querying \"spaced\" must return false."), // Special characters allowed
        Arguments.of(Collections.singletonList("svc!@#"), "svc!@#", true, "Special characters are allowed in dependee names; after marking \"svc!@#\" the method must return true for the same string."), // Substring should not match
        Arguments.of(Collections.singletonList("serviceFull"), "service", false, "A name that is a substring of a started dependee (\"serviceFull\") must not be reported as started when querying the shorter string \"service\"."), // Literal string \"null\" vs actual null reference
        Arguments.of(Arrays.asList("someName", null), "null", false, "After marking a non‑null name and also a null entry, querying the literal string \"null\" (not the null reference) must return false."), // Null reference present alongside other names – true for null
        Arguments.of(Arrays.asList("first", null, "second"), null, true, "When a null value has been explicitly added via markStartOfNamedDependee(null), isNamedDependeeStarted(null) must return true even if other non‑null names are also present."), // Unicode characters supported
        Arguments.of(Collections.singletonList("服务"), "服务", true, "Unicode characters are supported; after marking the Chinese word \"服务\", the method must return true for the same Unicode string."));
    }

    @Test
    void isNamedDependeeStarted_returnsTrueWhenDependeeWasMarkedStarted() {
        // given
        String dependeeName = "myDependee";
        // adds the name to the internal list
        mic.markStartOfNamedDependee(dependeeName);
        // when
        boolean result = mic.isNamedDependeeStarted(dependeeName);
        // then
        assertTrue(result, "Expected isNamedDependeeStarted to return true for a started dependee");
    }

    @Test
    void isNamedDependeeStarted_returnsFalseWhenDependeeWasNotMarkedStarted() {
        // given
        String startedDependee = "startedDep";
        String notStartedDependee = "notStartedDep";
        // only this one is started
        mic.markStartOfNamedDependee(startedDependee);
        // when
        boolean result = mic.isNamedDependeeStarted(notStartedDependee);
        // then
        assertFalse(result, "Expected isNamedDependeeStarted to return false for a non‑started dependee");
    }

    @Test
    void isNamedDependeeStarted_isCaseSensitive() {
        // given
        String originalName = "CaseSensitive";
        String differentCase = "casesensitive";
        mic.markStartOfNamedDependee(originalName);
        // when
        boolean resultOriginal = mic.isNamedDependeeStarted(originalName);
        boolean resultDifferentCase = mic.isNamedDependeeStarted(differentCase);
        // then
        assertTrue(resultOriginal, "Expected true for the exact case used when marking start");
        assertFalse(resultDifferentCase, "Expected false for a name that differs only by case");
    }

    @Test
    void isNamedDependeeStarted_returnsFalseWhenListIsEmpty() {
        // given
        // No dependees have been marked as started; the internal list is empty
        // when
        boolean result = mic.isNamedDependeeStarted("anyName");
        // then
        assertFalse(result, "Expected false when no dependees have been started");
    }

    /* --------------------------------------------------------------
     *  Basic test group – corresponds to the first JSON group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicCasesProvider")
    void isNamedDependeeStarted_basicCases(List<String> marks, String query, boolean expected, String description) {
        // Arrange: mark the supplied names as started
        if (marks != null) {
            marks.forEach(mic::markStartOfNamedDependee);
        }
        // Act
        boolean result = mic.isNamedDependeeStarted(query);
        // Assert
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Additional test group – corresponds to the second JSON group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalCasesProvider")
    void isNamedDependeeStarted_additionalCases(List<String> marks, String query, boolean expected, String description) {
        // Arrange: mark all supplied names (including possible nulls)
        if (marks != null) {
            marks.forEach(mic::markStartOfNamedDependee);
        }
        // Act
        boolean result = mic.isNamedDependeeStarted(query);
        // Assert
        assertEquals(expected, result, description);
    }
}
