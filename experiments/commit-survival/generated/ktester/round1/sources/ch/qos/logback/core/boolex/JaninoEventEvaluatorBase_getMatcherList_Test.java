package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_getMatcherList_Test {

    private TestJaninoEventEvaluator evaluator;

    @Mock
    private Matcher // Mockito mock of the Matcher dependency
    mockMatcher;

    /**
     * Minimal concrete implementation used only for testing the base‑class behaviour.
     */
    private static class TestJaninoEventEvaluator extends JaninoEventEvaluatorBase<Object> {

        @Override
        protected String getDecoratedExpression() {
            return "";
        }

        @Override
        public String getExpression() {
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

        @Override
        public void setExpression(String expression) {
            // no‑op for the test
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestJaninoEventEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(mockMatcher);
    }

    @Test
    @DisplayName("Initially the matcher list is empty")
    void shouldReturnEmptyListWhenNoMatcherAdded() {
        List<Matcher> list = evaluator.getMatcherList();
        assertNotNull(list, "The returned matcher list must never be null");
        assertTrue(list.isEmpty(), "The matcher list should be empty before any matcher is added");
    }

    @Test
    @DisplayName("Adding a matcher via addMatcher() is reflected in getMatcherList()")
    void shouldContainAddedMatcher() {
        // Exercise the public API
        evaluator.addMatcher(mockMatcher);
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(1, list.size(), "Matcher list should contain exactly one element after addMatcher()");
        assertSame(mockMatcher, list.get(0), "The stored matcher should be the same instance that was added");
    }

    @Test
    @DisplayName("The list returned by getMatcherList() is the live internal list")
    void shouldReturnLiveListReference() {
        List<Matcher> list = evaluator.getMatcherList();
        // Directly modify the returned list
        list.add(mockMatcher);
        // The internal state of the evaluator must reflect the modification
        assertEquals(1, evaluator.getMatcherList().size(), "Modifying the list obtained from getMatcherList() should affect the internal matcher list");
        assertSame(mockMatcher, evaluator.getMatcherList().get(0), "The element added through the returned list must be visible inside the evaluator");
    }

    @Test
    @DisplayName("Multiple matchers are stored in insertion order")
    void shouldPreserveInsertionOrderForMultipleMatchers() {
        Matcher matcher1 = mock(Matcher.class);
        Matcher matcher2 = mock(Matcher.class);
        Matcher matcher3 = mock(Matcher.class);
        evaluator.addMatcher(matcher1);
        evaluator.addMatcher(matcher2);
        evaluator.addMatcher(matcher3);
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(3, list.size(), "List size must equal the number of added matchers");
        assertSame(matcher1, list.get(0), "First added matcher must be at index 0");
        assertSame(matcher2, list.get(1), "Second added matcher must be at index 1");
        assertSame(matcher3, list.get(2), "Third added matcher must be at index 2");
    }

    @Test
    @DisplayName("External removal of an element updates the internal list")
    void shouldReflectExternalRemoval() {
        Matcher matcherA = mock(Matcher.class);
        Matcher matcherB = mock(Matcher.class);
        evaluator.addMatcher(matcherA);
        evaluator.addMatcher(matcherB);
        // Obtain the live list and remove the first element
        List<Matcher> liveList = evaluator.getMatcherList();
        liveList.remove(0);
        List<Matcher> afterRemoval = evaluator.getMatcherList();
        assertEquals(1, afterRemoval.size(), "After removal the internal list size should be 1");
        assertSame(matcherB, afterRemoval.get(0), "Only the second matcher should remain");
    }

    @Test
    @DisplayName("Adding a matcher directly to the returned list updates internal state")
    void shouldUpdateInternalStateWhenAddingViaReturnedList() {
        // No matcher added yet – the list is empty
        List<Matcher> liveList = evaluator.getMatcherList();
        liveList.add(mockMatcher);
        List<Matcher> afterAdd = evaluator.getMatcherList();
        assertEquals(1, afterAdd.size(), "Internal list size must reflect the addition made through the returned list");
        assertSame(mockMatcher, afterAdd.get(0), "The matcher added via the returned list must be present internally");
    }

    @Test
    @DisplayName("Multiple calls to getMatcherList() return the same instance")
    void shouldReturnSameInstanceOnRepeatedCalls() {
        List<Matcher> firstCall = evaluator.getMatcherList();
        List<Matcher> secondCall = evaluator.getMatcherList();
        assertSame(firstCall, secondCall, "Repeated calls must return the exact same List object (identity)");
    }

    @Test
    @DisplayName("getMatcherList() never returns null, even after modifications")
    void shouldNeverReturnNull() {
        // Directly manipulate the list to an empty state
        evaluator.getMatcherList().clear();
        List<Matcher> list = evaluator.getMatcherList();
        assertNotNull(list, "The matcher list must never be null");
        assertTrue(list.isEmpty(), "The list should be empty after explicit clear");
    }

    @Test
    @DisplayName("Adding a null matcher does not break getMatcherList()")
    void shouldHandleNullMatcherGracefully() {
        // The contract of addMatcher(null) is not defined; we only assert that
        // getMatcherList() continues to behave correctly afterwards.
        assertDoesNotThrow(() -> evaluator.addMatcher(null), "addMatcher(null) should not throw an unexpected exception");
        List<Matcher> list = evaluator.getMatcherList();
        // Two acceptable behaviours: either the list stays empty or it contains a null element.
        // The test asserts that the method itself never returns null and does not crash.
        assertNotNull(list, "Matcher list must still be non‑null after adding null");
        assertTrue(list.isEmpty() || (list.size() == 1 && list.get(0) == null), "List should either stay empty or contain a single null element");
    }
}
