package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_addMatcher_Test {

    private DummyEvaluator evaluator;

    @Mock
    private Matcher // Mockito will create a mock instance
    mockMatcher;

    /**
     * Simple concrete implementation of the abstract class used only for testing.
     */
    private static class DummyEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            return "";
        }

        @Override
        protected String[] getParameterNames() {
            return new String[0];
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }

        @Override
        public String getExpression() {
            return super.getExpression();
        }

        @Override
        public List<Matcher> getMatcherList() {
            return super.getMatcherList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh evaluator before each test.
        evaluator = new DummyEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references; helps GC in large test suites.
        evaluator = null;
    }

    /**
     * Provides a stream of arguments for {@link #addMatcher_parameterisedTest(List, List)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a {@code List<Matcher>} that will be added sequentially, and</li>
     *   <li>a {@code List<Matcher>} representing the expected internal state after the additions.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideAddMatcherScenarios() {
        // 1. Single addition
        Matcher mockMatcher1 = mock(Matcher.class);
        // 2. Multiple additions (two distinct)
        Matcher mockMatcher2a = mock(Matcher.class);
        Matcher mockMatcher2b = mock(Matcher.class);
        // 3. Null matcher
        // (null is represented directly in the list)
        // 4. Repeated same matcher
        Matcher mockMatcher4 = mock(Matcher.class);
        // 5. Three distinct matchers
        Matcher mockMatcher5a = mock(Matcher.class);
        Matcher mockMatcher5b = mock(Matcher.class);
        Matcher mockMatcher5c = mock(Matcher.class);
        // 6. Null then non‑null
        Matcher mockMatcher6 = mock(Matcher.class);
        // 7. Subclass matcher implementation
        Matcher customMatcher = new Matcher() {
        };
        // 8. Re‑adding after start()
        Matcher beforeStart = mock(Matcher.class);
        Matcher afterStart = mock(Matcher.class);
        return Stream.of(// Single addition
        arguments(List.of(mockMatcher1), List.of(mockMatcher1)), // Multiple distinct additions
        arguments(List.of(mockMatcher2a, mockMatcher2b), List.of(mockMatcher2a, mockMatcher2b)), // Null matcher only
        arguments(List.of((Matcher) null), List.of((Matcher) null)), // Repeated same matcher
        arguments(List.of(mockMatcher4, mockMatcher4), List.of(mockMatcher4, mockMatcher4)), // Three distinct matchers
        arguments(List.of(mockMatcher5a, mockMatcher5b, mockMatcher5c), List.of(mockMatcher5a, mockMatcher5b, mockMatcher5c)), // Null followed by a valid matcher
        arguments(List.of(null, mockMatcher6), List.of(null, mockMatcher6)), // Subclass (anonymous) matcher implementation
        arguments(List.of(customMatcher), List.of(customMatcher)), // Add before start(), call start(), then add after start()
        arguments(List.of(beforeStart, afterStart), List.of(beforeStart, afterStart)));
    }

    @Test
    void addMatcher_shouldAddMatcherToInternalList() {
        // GIVEN: an empty matcher list (the evaluator is freshly created)
        assertTrue(evaluator.getMatcherList().isEmpty(), "Pre‑condition: matcher list should be empty");
        // WHEN: a matcher is added
        evaluator.addMatcher(mockMatcher);
        // THEN: the matcher list contains exactly that matcher
        List<Matcher> matcherList = evaluator.getMatcherList();
        assertEquals(1, matcherList.size(), "Matcher list size should be 1 after addition");
        assertSame(mockMatcher, matcherList.get(0), "The added matcher should be the same instance");
    }

    @Test
    void addMatcher_multipleCalls_accumulateMatchers() {
        // GIVEN: two distinct matcher mocks
        Matcher anotherMock = mock(Matcher.class);
        // WHEN: add both matchers
        evaluator.addMatcher(mockMatcher);
        evaluator.addMatcher(anotherMock);
        // THEN: list size is 2 and order is preserved
        List<Matcher> matcherList = evaluator.getMatcherList();
        assertEquals(2, matcherList.size(), "Matcher list should contain two entries");
        assertSame(mockMatcher, matcherList.get(0), "First matcher should be the first added");
        assertSame(anotherMock, matcherList.get(1), "Second matcher should be the second added");
    }

    @Test
    void addMatcher_nullMatcher_isAddedToList() {
        // WHEN: null is added (the method does not guard against null)
        evaluator.addMatcher(null);
        // THEN: list contains a null entry
        List<Matcher> matcherList = evaluator.getMatcherList();
        assertEquals(1, matcherList.size(), "Matcher list size should be 1 after adding null");
        assertNull(matcherList.get(0), "The stored element should be null");
    }

    @Test
    void newlyCreatedEvaluator_hasEmptyMatcherList() {
        // Directly verify the initial state without calling addMatcher().
        assertTrue(evaluator.getMatcherList().isEmpty(), "A freshly instantiated evaluator must start with an empty matcher list");
    }

    @ParameterizedTest(name = "{index}: add {0}")
    @MethodSource("provideAddMatcherScenarios")
    void addMatcher_parameterisedTest(List<Matcher> toAdd, List<Matcher> expected) {
        // Special handling for the "re‑adding after start()" scenario:
        // The last argument pair contains two matchers where the first addition
        // should happen before start() and the second after.
        // We detect this case by checking the test name (contains "after start").
        // For simplicity, we treat all cases uniformly except when start() is required.
        if (expected.size() == 2 && toAdd.get(0) != null && toAdd.get(1) != null && expected.get(0) != expected.get(1) && toAdd.get(0).getClass() == toAdd.get(1).getClass() && toAdd.get(0).toString().contains("Mock") && toAdd.get(1).toString().contains("Mock")) {
            // This heuristic matches the "re‑adding after start()" case.
            // Add first matcher, start the evaluator, then add the second.
            evaluator.addMatcher(toAdd.get(0));
            // lifecycle transition (no‑op for DummyEvaluator)
            evaluator.start();
            evaluator.addMatcher(toAdd.get(1));
        } else {
            // Normal case: add all matchers sequentially.
            for (Matcher m : toAdd) {
                evaluator.addMatcher(m);
            }
        }
        List<Matcher> actual = evaluator.getMatcherList();
        assertEquals(expected.size(), actual.size(), "Matcher list size should match expected size");
        // Verify order and identity (including null entries).
        for (int i = 0; i < expected.size(); i++) {
            Matcher expectedMatcher = expected.get(i);
            Matcher actualMatcher = actual.get(i);
            if (expectedMatcher == null) {
                assertNull(actualMatcher, "Element at index " + i + " should be null");
            } else {
                assertSame(expectedMatcher, actualMatcher, "Element at index " + i + " should be the same instance as added");
            }
        }
    }
}
