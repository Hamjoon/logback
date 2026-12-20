package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class JaninoEventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract JaninoEventEvaluatorBase.
     * It evaluates a simple boolean expression that uses a single boolean
     * parameter named {@code arg}.
     */
    private static class BooleanEvaluator extends JaninoEventEvaluatorBase<Boolean> {

        @Override
        protected String getDecoratedExpression() {
            // The evaluator decorates the raw expression exactly as it is stored.
            return getExpression();
        }

        @Override
        protected String[] getParameterNames() {
            return new String[] { "arg" };
        }

        @Override
        protected Class<?>[] getParameterTypes() {
            return new Class<?>[] { boolean.class };
        }

        @Override
        protected Object[] getParameterValues(Boolean event) {
            // The event itself is the only parameter.
            return new Object[] { event };
        }
    }

    /**
     * Helper that builds a started evaluator with the supplied expression.
     */
    private BooleanEvaluator createStartedEvaluator(String expression) {
        BooleanEvaluator ev = new BooleanEvaluator();
        // a real Context implementation from Logback (allowed – it is part of the library)
        Context ctx = new LoggerContext();
        ev.setContext(ctx);
        ev.setExpression(expression);
        ev.start();
        return ev;
    }

    @Test
    public void testStartSuccessAndEvaluateTrue() throws Exception {
        BooleanEvaluator ev = createStartedEvaluator("arg == true");
        assertTrue("Evaluator should be started", ev.isStarted());

        // true -> true
        assertTrue(ev.evaluate(Boolean.TRUE));

        // false -> false
        assertFalse(ev.evaluate(Boolean.FALSE));
    }

    @Test
    public void testStartSuccessAndEvaluateFalse() throws Exception {
        BooleanEvaluator ev = createStartedEvaluator("!arg");
        assertTrue(ev.isStarted());

        // true -> false
        assertFalse(ev.evaluate(Boolean.TRUE));

        // false -> true
        assertTrue(ev.evaluate(Boolean.FALSE));
    }

    @Test
    public void testEvaluateWithoutStartThrowsIllegalStateException() {
        BooleanEvaluator ev = new BooleanEvaluator();
        ev.setExpression("arg");
        // intentionally do NOT call start()
        try {
            ev.evaluate(Boolean.TRUE);
            fail("Expected IllegalStateException because evaluator was not started");
        } catch (IllegalStateException ex) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testStartFailureDueToInvalidExpression() {
        BooleanEvaluator ev = new BooleanEvaluator();
        ev.setContext(new LoggerContext());
        // an expression that cannot be compiled by Janino
        ev.setExpression("this is not a valid java expression");
        ev.start();

        // start should have failed – evaluator must not be marked as started
        assertFalse("Evaluator should not be started with invalid expression", ev.isStarted());
    }

    @Test
    public void testEvaluationExceptionAndErrorThresholdStopsEvaluator() {
        // expression that triggers a NullPointerException by unboxing a null Boolean
        BooleanEvaluator ev = createStartedEvaluator("arg && ((Boolean) null)");
        assertTrue(ev.isStarted());

        // invoke evaluate 4 times – each call should throw EvaluationException
        for (int i = 1; i <= JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                ev.evaluate(Boolean.TRUE);
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException e) {
                // expected
            } catch (Exception e) {
                fail("Unexpected exception type on iteration " + i + ": " + e);
            }
        }

        // after reaching the threshold the evaluator must be stopped
        assertFalse("Evaluator should be stopped after reaching error threshold", ev.isStarted());

        // further calls should now raise IllegalStateException
        try {
            ev.evaluate(Boolean.TRUE);
            fail("Expected IllegalStateException after evaluator has been stopped");
        } catch (IllegalStateException ex) {
            // expected
        } catch (Exception e) {
            fail("Unexpected exception type after stop: " + e);
        }
    }

    @Test
    public void testAddMatcherAndGetMatcherList() {
        BooleanEvaluator ev = new BooleanEvaluator();
        ev.setContext(new LoggerContext());
        ev.setExpression("arg");
        ev.start();

        Matcher m1 = new Matcher();
        m1.setName("first");
        m1.setRegex(".*");
        m1.start();

        Matcher m2 = new Matcher();
        m2.setName("second");
        m2.setRegex("test");
        m2.start();

        ev.addMatcher(m1);
        ev.addMatcher(m2);

        assertEquals(2, ev.getMatcherList().size());
        assertTrue(ev.getMatcherList().contains(m1));
        assertTrue(ev.getMatcherList().contains(m2));
    }

    @Test
    public void testGetSetExpression() {
        BooleanEvaluator ev = new BooleanEvaluator();
        String expr = "arg == true";
        ev.setExpression(expr);
        assertEquals("Expression getter should return the value set via setter", expr, ev.getExpression());
    }
}
