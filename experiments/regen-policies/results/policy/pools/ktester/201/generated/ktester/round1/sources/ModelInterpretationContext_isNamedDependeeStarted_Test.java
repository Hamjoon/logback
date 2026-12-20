package ch.qos.logback.core.model.processor;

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
class ModelInterpretationContext_isNamedDependeeStarted_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    /**
     * Container for a single test scenario.
     */
    private static final class Scenario {

        // names that must be marked before the query
        final List<String> preMarks;

        // argument passed to isNamedDependeeStarted
        final String query;

        // expected return value
        final boolean expected;

        // human‑readable description for assertion messages
        final String description;

        Scenario(List<String> preMarks, String query, boolean expected, String description) {
            this.preMarks = preMarks;
            this.query = query;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test – the constructor only needs a Context
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies all scenarios from both JSON groups, except the special
     * “repeat three times” case which is handled by a dedicated test.
     */
    private static Stream<Arguments> provideIsNamedDependeeStartedScenarios() {
        List<Scenario> scenarios = new ArrayList<>();
        // ----- Group: isNamedDependeeStarted Tests -----
        scenarios.add(new Scenario(List.of("serviceA"), "serviceA", true, "After marking a dependee named \"serviceA\" via markStartOfNamedDependee, should return true."));
        scenarios.add(new Scenario(List.of("serviceA"), "serviceB", false, "Only \"serviceA\" has been marked as started; querying a different name \"serviceB\" must return false."));
        scenarios.add(new Scenario(Collections.emptyList(), "anyName", false, "When no dependee has been marked (startedDependees list is empty), any name query should return false."));
        scenarios.add(new Scenario(Collections.emptyList(), null, false, "Passing null should not throw an exception; List.contains(null) returns false unless a null entry exists."));
        scenarios.add(new Scenario(List.of("duplicate", "duplicate"), "duplicate", true, "Mark the same dependee name \"duplicate\" twice; the method should still return true."));
        scenarios.add(new Scenario(List.of("ServiceA"), "servicea", false, "Mark \"ServiceA\" (capital S) and query \"servicea\" (lowercase). The check is case‑sensitive, so it must return false."));
        // ----- Group: isNamedDependeeStarted Additional Tests -----
        scenarios.add(new Scenario(List.of("alpha"), "alpha", true, "Mark \"alpha\" as a started dependee, then query the same name; should return true."));
        scenarios.add(new Scenario(List.of("alpha", "beta"), "beta", true, "Mark \"beta\" as a started dependee (after previous mark), then query \"beta\"; should return true."));
        scenarios.add(new Scenario(List.of("alpha", "beta", "gamma"), "gamma", true, "Mark \"gamma\" as a started dependee, then query \"gamma\"; should return true."));
        scenarios.add(new Scenario(Collections.emptyList(), "", false, "Query the empty string when no empty name has been marked; should return false."));
        scenarios.add(new Scenario(List.of(""), "", true, "Mark an empty string as a started dependee and then query it; should return true."));
        scenarios.add(new Scenario(List.of("   "), "   ", true, "Mark a name consisting of three spaces and query the same; should return true."));
        scenarios.add(new Scenario(List.of("name!@#"), "name!@#", true, "Mark a name with special characters and query it; should return true."));
        String longName = "a".repeat(200);
        scenarios.add(new Scenario(List.of(longName), longName, true, "Mark a very long name (200 'a's) and query it; should return true."));
        scenarios.add(new Scenario(List.of("serviceAB"), "serviceA", false, "Mark \"serviceAB\" as a started dependee, then query \"serviceA\" (a substring); should return false."));
        scenarios.add(new Scenario(List.of("serviceA"), "serviceAB", false, "Mark \"serviceA\" as a started dependee, then query \"serviceAB\" (superset); should return false."));
        scenarios.add(new Scenario(List.of("serviceA"), " serviceA", false, "Mark \"serviceA\" as a started dependee, then query with a leading space; should return false."));
        // Convert to JUnit Arguments
        return scenarios.stream().map(s -> Arguments.of(s.preMarks, s.query, s.expected, s.description));
    }

    @Test
    void isNamedDependeeStarted_returnsFalse_whenDependeeHasNotBeenMarked() {
        // GIVEN – a fresh ModelInterpretationContext with no started dependees
        String unknownDependee = "someDependee";
        // WHEN
        boolean result = mic.isNamedDependeeStarted(unknownDependee);
        // THEN
        assertFalse(result, "Dependee that has never been started should return false");
    }

    @Test
    void isNamedDependeeStarted_returnsTrue_afterDependeeIsMarkedStarted() {
        // GIVEN
        String dependee = "myDependee";
        // registers the dependee as started
        mic.markStartOfNamedDependee(dependee);
        // WHEN
        boolean result = mic.isNamedDependeeStarted(dependee);
        // THEN
        assertTrue(result, "Dependee that has been marked as started should return true");
    }

    @Test
    void isNamedDependeeStarted_isIndependentForMultipleDependees() {
        // GIVEN
        String first = "firstDep";
        String second = "secondDep";
        // only the first one is started
        mic.markStartOfNamedDependee(first);
        // WHEN / THEN
        assertTrue(mic.isNamedDependeeStarted(first), "First dependee should be reported as started");
        assertFalse(mic.isNamedDependeeStarted(second), "Second dependee (not started) should be reported as not started");
    }

    @Test
    void isNamedDependeeStarted_isCaseSensitive() {
        // GIVEN
        String name = "CaseDep";
        mic.markStartOfNamedDependee(name);
        // WHEN
        boolean resultExact = mic.isNamedDependeeStarted("CaseDep");
        boolean resultDifferentCase = mic.isNamedDependeeStarted("casedep");
        // THEN
        assertTrue(resultExact, "Exact case match should be true");
        assertFalse(resultDifferentCase, "Different case should be false (method is case‑sensitive)");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideIsNamedDependeeStartedScenarios")
    void isNamedDependeeStarted_parameterisedTest(List<String> preMarks, String query, boolean expected, String description) {
        // GIVEN – pre‑mark the supplied names
        preMarks.forEach(mic::markStartOfNamedDependee);
        // WHEN
        boolean result = mic.isNamedDependeeStarted(query);
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void isNamedDependeeStarted_consistentResultWhenQueriedMultipleTimes() {
        // GIVEN
        String name = "repeat";
        // mark once
        mic.markStartOfNamedDependee(name);
        // WHEN / THEN – call three times and expect the same true result each time
        for (int i = 1; i <= 3; i++) {
            boolean result = mic.isNamedDependeeStarted(name);
            assertTrue(result, "Call #" + i + " should return true for a started dependee");
        }
    }
}