package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JaninoEventEvaluatorBase_getMatcherList_Test {

    private TestEvaluator evaluator;

    /**
     * Concrete test subclass providing dummy implementations.
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<Object> {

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

        /**
         * The super‑class already defines {@code public void addMatcher(Matcher matcher)}.
         * To satisfy the {@code @Override} contract we keep the same (raw) type.
         */
        @Override
        public void addMatcher(Matcher matcher) {
            // The real implementation simply adds the matcher to the list.
            // Replicating that behaviour here for the purpose of the test.
            matcherList.add(matcher);
        }
    }

    /**
     * Simple Matcher implementation used for non‑mocked test cases.
     */
    private static class DummyMatcher extends Matcher {

        private final String name;

        DummyMatcher(String name) {
            this.name = name;
        }

//         @Override
//         public boolean matches(Object event) {
//             return false;
//         }

        @Override
        public String toString() {
            return "DummyMatcher{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        evaluator = new TestEvaluator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        evaluator = null;
    }

    @Test
    void matcherListIsInitiallyEmpty() {
        // Verify that a freshly created evaluator returns an empty list.
        List<Matcher> list = evaluator.getMatcherList();
        assertNotNull(list, "Matcher list should never be null");
        assertTrue(list.isEmpty(), "Matcher list should be empty on fresh evaluator");
    }

    @Test
    void matcherListReflectsAdditionsViaAddMatcher(@Mock Matcher mockMatcher) {
        // Use the public addMatcher method (the real implementation adds to matcherList)
        evaluator.addMatcher(mockMatcher);
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(1, list.size(), "Matcher list should contain one element after addMatcher");
        assertSame(mockMatcher, list.get(0), "The stored matcher should be the same instance that was added");
    }

    @Test
    void matcherListIsMutableAndReturnedInstanceIsConsistent(@Mock Matcher mockMatcher) {
        // Directly mutate the list obtained from the getter
        List<Matcher> listFromGetter = evaluator.getMatcherList();
        listFromGetter.add(mockMatcher);
        // The same instance should be returned on a subsequent call
        List<Matcher> secondCall = evaluator.getMatcherList();
        assertSame(listFromGetter, secondCall, "Subsequent calls should return the same list instance");
        assertEquals(1, secondCall.size(), "Mutations via the returned list must be reflected");
        assertSame(mockMatcher, secondCall.get(0), "Element added via the returned list should be present");
    }

    @Test
    void matcherListPreservesInsertionOrderWhenAddingMultipleMatchers() {
        // Add two distinct matchers and verify order and size.
        DummyMatcher matcher1 = new DummyMatcher("first");
        DummyMatcher matcher2 = new DummyMatcher("second");
        evaluator.addMatcher(matcher1);
        evaluator.addMatcher(matcher2);
        List<Matcher> list = evaluator.getMatcherList();
        assertEquals(2, list.size(), "Matcher list should contain two elements after adding two matchers");
        assertSame(matcher1, list.get(0), "First added matcher should be at index 0");
        assertSame(matcher2, list.get(1), "Second added matcher should be at index 1");
    }

    @Test
    void clearingReturnedListEmptiesEvaluatorState() {
        // After adding a matcher, clearing the list obtained from the getter must empty the evaluator's list.
        DummyMatcher matcher = new DummyMatcher("toBeCleared");
        evaluator.addMatcher(matcher);
        List<Matcher> list = evaluator.getMatcherList();
        assertFalse(list.isEmpty(), "Pre‑condition: list should contain the added matcher");
        // mutate the returned list
        list.clear();
        List<Matcher> afterClear = evaluator.getMatcherList();
        assertTrue(afterClear.isEmpty(), "Calling clear() on the returned list must empty the evaluator's matcher list");
    }
}