package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.codehaus.janino.ScriptEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link JaninoEventEvaluatorBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful start of the evaluator.</li>
 *   <li>Successful evaluation returning {@code true} and {@code false}.</li>
 *   <li>Handling of evaluation exceptions, error‑count increment and automatic stop after the threshold.</li>
 *   <li>Behaviour when the expression cannot be compiled (start failure).</li>
 *   <li>Matcher management (add / retrieve).</li>
 * </ul>
 */
public class JaninoEventEvaluatorBaseTest {

    /**
     * Minimal {@link Context} implementation required by {@link EventEvaluatorBase}.
     * All methods return {@code null} or do nothing – they are not needed for the
     * behaviour exercised by the tests.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Concrete implementation of the abstract {@link JaninoEventEvaluatorBase}
     * used for the tests.  The expression is taken from {@link #setExpression(String)}.
     *
     * @param <E> the event type (here a {@link String})
     */
    private static class TestEvaluator extends JaninoEventEvaluatorBase<String> {

        @Override
        protected String getDecoratedExpression() {
            // For the purpose of the tests we do not need any decoration.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "event" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { String.class };
        }

        @Override
        protected Object[] getParameterValues(String event) {
            return new Object[] { event };
        }
    }

    /**
     * Helper to create a ready‑to‑use evaluator with the supplied expression.
     */
    private TestEvaluator createEvaluator(String expression) {
        TestEvaluator ev = new TestEvaluator();
        ev.setContext(new DummyContext());
        ev.setExpression(expression);
        ev.setName("testEvaluator");
        ev.start();               // may succeed or fail depending on the expression
        return ev;
    }

    @Test
    public void testStartSuccess() {
        TestEvaluator ev = createEvaluator("event.equals(\"ok\")");
        assertTrue("Evaluator should be started", ev.isStarted());
    }

    @Test
    public void testStartFailureDueToBadExpression() {
        TestEvaluator ev = new TestEvaluator();
        ev.setContext(new DummyContext());
        ev.setExpression("this is not a valid java expression");
        ev.setName("badEvaluator");
        ev.start();               // start must swallow the compilation error
        assertFalse("Evaluator must not be started when expression is invalid", ev.isStarted());
    }

    @Test
    public void testEvaluateTrue() throws EvaluationException {
        TestEvaluator ev = createEvaluator("event.equals(\"yes\")");
        assertTrue(ev.evaluate("yes"));
    }

    @Test
    public void testEvaluateFalse() throws EvaluationException {
        TestEvaluator ev = createEvaluator("event.equals(\"yes\")");
        assertFalse(ev.evaluate("no"));
    }

    @Test
    public void testEvaluateExceptionAndAutoStopAfterThreshold() {
        // Expression that always throws a NullPointerException
        TestEvaluator ev = createEvaluator("((java.lang.Boolean) null).booleanValue()");
        assertTrue("Evaluator must be started before first evaluation", ev.isStarted());

        // The evaluator should throw EvaluationException on each call.
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                ev.evaluate("any");
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException e) {
                // expected
            }
            if (i < JaninoEventEvaluatorBase.ERROR_THRESHOLD) {
                assertTrue("Evaluator should still be started after " + i + " errors", ev.isStarted());
            } else {
                assertFalse("Evaluator must be stopped after reaching the error threshold", ev.isStarted());
            }
        }
    }

    @Test
    public void testAddAndRetrieveMatchers() {
        TestEvaluator ev = createEvaluator("true"); // trivial expression
        Matcher m1 = new Matcher();
        Matcher m2 = new Matcher();

        ev.addMatcher(m1);
        ev.addMatcher(m2);

        List<Matcher> list = ev.getMatcherList();
        assertEquals("Matcher list size must be 2", 2, list.size());
        assertSame("First matcher must be m1", m1, list.get(0));
        assertSame("Second matcher must be m2", m2, list.get(1));
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrowsIllegalStateException() throws EvaluationException {
        TestEvaluator ev = new TestEvaluator(); // never started
        ev.setContext(new DummyContext());
        ev.setExpression("true");
        ev.evaluate("whatever"); // should throw IllegalStateException
    }
}
