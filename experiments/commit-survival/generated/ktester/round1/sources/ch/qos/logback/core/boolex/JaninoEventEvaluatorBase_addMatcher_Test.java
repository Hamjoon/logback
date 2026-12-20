package ch.qos.logback.core.boolex;

import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_addMatcher_Test {

    /**
     * Concrete evaluator used for testing the abstract base class.
     */
    private JaninoEventEvaluatorBase<Object> evaluator;

    /**
     * Minimal concrete implementation of {@link JaninoEventEvaluatorBase}
     * that supplies the abstract members with harmless stubs.
     */
    private static class DummyEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        public boolean evaluate(Object event) {
            // Dummy implementation – not used in addMatcher tests.
            return false;
        }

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
            return new Class[0];
        }

        @Override
        protected Object[] getParameterValues(Object event) {
            return new Object[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a minimal concrete subclass of the abstract base.
        evaluator = new DummyEvaluator();
    }

    /**
     * Supplies the test data for {@link #addMatcherFunctionality(String, List, int, List)}.
     *
     * <p>Four scenarios correspond to the JSON test cases under the group
     * "addMatcher functionality".
     */
    private static Stream<Arguments> matcherScenariosProvider() {
        // 1️⃣ Single non‑null matcher
        Matcher dummyMatcher = mock(Matcher.class, "DummyMatcher");
        List<Matcher> case1Add = List.of(dummyMatcher);
        List<Matcher> case1Expected = List.of(dummyMatcher);
        // 2️⃣ Two distinct matchers
        Matcher firstMatcher = mock(Matcher.class, "FirstMatcher");
        Matcher secondMatcher = mock(Matcher.class, "SecondMatcher");
        List<Matcher> case2Add = List.of(firstMatcher, secondMatcher);
        List<Matcher> case2Expected = List.of(firstMatcher, secondMatcher);
        // 3️⃣ Adding a null matcher
        List<Matcher> case3Add = List.of((Matcher) null);
        List<Matcher> case3Expected = List.of((Matcher) null);
        // 4️⃣ Duplicate matcher (same instance added twice)
        Matcher duplicateMatcher = mock(Matcher.class, "DuplicateMatcher");
        List<Matcher> case4Add = List.of(duplicateMatcher, duplicateMatcher);
        List<Matcher> case4Expected = List.of(duplicateMatcher, duplicateMatcher);
        return Stream.of(Arguments.of("Adding a single non‑null matcher should store it in the internal list.", case1Add, 1, case1Expected), Arguments.of("Adding two distinct matchers sequentially should preserve insertion order.", case2Add, 2, case2Expected), Arguments.of("Adding a null matcher should result in a list containing a null element.", case3Add, 1, case3Expected), Arguments.of("Adding the same matcher instance twice should create two entries (duplicates allowed).", case4Add, 2, case4Expected));
    }

    @Test
    void addMatcherAddsMatcherToList() {
        // given
        Matcher matcher = mock(Matcher.class);
        // when
        evaluator.addMatcher(matcher);
        // then
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(1, list.size(), "Matcher list should contain exactly one element");
        assertSame(matcher, list.get(0), "The stored matcher should be the same instance that was added");
    }

    /**
     * Executes a series of addMatcher scenarios defined in {@link #matcherScenariosProvider()}.
     *
     * Each scenario supplies:
     * <ul>
     *   <li>a list of matchers (or {@code null}) to add sequentially,</li>
     *   <li>the expected final size of {@code matcherList},</li>
     *   <li>the expected order of elements inside the list.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("matcherScenariosProvider")
    void addMatcherFunctionality(String description, List<Matcher> matchersToAdd, int expectedSize, List<Matcher> expectedOrder) {
        // when – add each matcher in the order supplied by the scenario
        for (Matcher m : matchersToAdd) {
            evaluator.addMatcher(m);
        }
        // then – verify size and order (including possible null entries)
        List<Matcher> actual = evaluator.getMatcherList();
        assertEquals(expectedSize, actual.size(), "Matcher list size should match the expected size");
        for (int i = 0; i < expectedSize; i++) {
            assertSame(expectedOrder.get(i), actual.get(i), "Element at index " + i + " should be the same instance as expected");
        }
    }

    /**
     * Verifies that adding a third matcher to a list that already contains two
     * matchers preserves insertion order and updates the size correctly.
     */
    @Test
    void addMatcherAfterExistingElements() {
        // given – two pre‑existing matchers
        Matcher first = mock(Matcher.class, "FirstMatcher");
        Matcher second = mock(Matcher.class, "SecondMatcher");
        evaluator.addMatcher(first);
        evaluator.addMatcher(second);
        // when – add a third matcher
        Matcher third = mock(Matcher.class, "ThirdMatcher");
        evaluator.addMatcher(third);
        // then – list should contain three elements in the exact order of insertion
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(3, list.size(), "Matcher list should contain three elements after adding the third matcher");
        assertSame(first, list.get(0), "First element should be the first matcher added");
        assertSame(second, list.get(1), "Second element should be the second matcher added");
        assertSame(third, list.get(2), "Third element should be the third matcher added");
    }
}
