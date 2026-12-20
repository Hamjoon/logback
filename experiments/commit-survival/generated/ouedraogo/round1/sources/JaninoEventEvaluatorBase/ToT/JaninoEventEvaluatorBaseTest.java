package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link JaninoEventEvaluatorBase}.
 *
 * The suite contains one test for each public method of the class and
 * also covers normal, edge and error scenarios (failed compilation,
 * evaluation exceptions and the error‑threshold stop logic).
 *
 * No external mocking frameworks are used – concrete helper classes are
 * provided for the {@link Context} and {@link StatusManager} interfaces
 * that the base class requires.
 */
public class JaninoEventEvaluatorBaseTest {

    /* -------------------------------------------------------------------- */
    /* Helper implementations required by the abstract base class            */
    /* -------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods used by
     *  {@link ContextAwareBase} are provided. */
    static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining Context methods are not used by the code under test,
        // but they have to exist to satisfy the interface contract.
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public List<ch.qos.logback.core.spi.LifeCycle> getListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link StatusManager} implementation – all operations are
     *  no‑ops because the test suite only needs a non‑null instance. */
    static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Concrete evaluator used for the “happy path” tests.
     *  It evaluates the expression that is stored via {@code setExpression}. */
    static class SimpleEvaluator extends JaninoEventEvaluatorBase<Object> {
        @Override protected String getDecoratedExpression() {
            // the abstract base expects a *decorated* expression; for our tests the raw
            // expression supplied by the user is sufficient.
            return getExpression();
        }
        @Override protected String[] getParameterNames() { return new String[0]; }
        @Override protected Class<?>[] getParameterTypes() { return new Class[0]; }
        @Override protected Object[] getParameterValues(Object event) { return new Object[0]; }
    }

    /** Evaluator that deliberately returns {@code null} for the parameter array.
     *  This forces a {@link NullPointerException} inside Janino's
     *  {@code ScriptEvaluator.evaluate(..)} method, allowing us to test the
     *  error‑count and auto‑stop behaviour. */
    static class NullParamEvaluator extends JaninoEventEvaluatorBase<Object> {
        @Override protected String getDecoratedExpression() { return getExpression(); }
        @Override protected String[] getParameterNames() { return new String[0]; }
        @Override protected Class<?>[] getParameterTypes() { return new Class[0]; }
        @Override protected Object[] getParameterValues(Object event) { return null; } // <-- provoke NPE
    }

    /* -------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* -------------------------------------------------------------------- */

    @Test
    public void testSetAndGetExpression() {
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setExpression("true");
        assertEquals("true", ev.getExpression());
    }

    @Test
    public void testStartSuccess() {
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setExpression("true");                // a valid boolean expression
        ev.setContext(new SimpleContext());       // required by the base class
        ev.start();

        assertTrue("Evaluator should be started after a successful compilation",
                ev.isStarted());
    }

    @Test
    public void testStartFailureDueToBadExpression() {
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setExpression("this is not valid java"); // compilation will fail
        ev.setContext(new SimpleContext());

        ev.start(); // start() catches the exception and does NOT call super.start()

        assertFalse("Evaluator must stay stopped when the expression cannot be compiled",
                ev.isStarted());
    }

    @Test
    public void testEvaluateWhenStarted() throws EvaluationException {
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setExpression("true");
        ev.setContext(new SimpleContext());
        ev.start();

        // any non‑null object can be used as the event – it is ignored by this evaluator
        assertTrue("The evaluation of the constant expression \"true\" should return true",
                ev.evaluate(new Object()));
    }

    @Test(expected = IllegalStateException.class)
    public void testEvaluateWhenNotStartedThrows() throws EvaluationException {
        SimpleEvaluator ev = new SimpleEvaluator();
        ev.setExpression("true");
        // deliberately do NOT call start()
        ev.evaluate(new Object()); // should throw IllegalStateException
    }

    @Test
    public void testEvaluationExceptionIncrementsErrorCountAndStopsAfterThreshold() {
        NullParamEvaluator ev = new NullParamEvaluator();
        ev.setExpression("true");               // expression itself is fine
        ev.setContext(new SimpleContext());
        ev.start();

        // We expect an EvaluationException on each call because the evaluator
        // returns null for the parameter array, causing a NullPointerException
        // inside Janino.
        for (int i = 0; i < JaninoEventEvaluatorBase.ERROR_THRESHOLD; i++) {
            try {
                ev.evaluate(new Object());
                fail("Expected EvaluationException on iteration " + i);
            } catch (EvaluationException ignored) {
                // expected
            }
        }

        // After reaching the threshold the evaluator must have stopped itself.
        assertFalse("Evaluator should be stopped after reaching the error threshold",
                ev.isStarted());
    }

    @Test
    public void testAddAndRetrieveMatcher() {
        SimpleEvaluator ev = new SimpleEvaluator();
        Matcher matcher = new Matcher();
        matcher.setRegex(".*test.*");
        ev.addMatcher(matcher);

        List<Matcher> list = ev.getMatcherList();
        assertEquals("Matcher list should contain exactly one element", 1, list.size());
        assertSame("The stored matcher must be the same instance that was added",
                matcher, list.get(0));
    }
}
