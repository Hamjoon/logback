package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link EventEvaluatorBase}.
 *
 * Because {@code EventEvaluatorBase} is abstract we create a minimal concrete
 * subclass that implements the {@code evaluate} method. The subclass is defined
 * as a static inner class so that the tests can focus solely on the behaviour
 * provided by the base class (name handling and LifeCycle management).
 */
public class EventEvaluatorBaseTest {

    /** Simple concrete implementation used for testing. */
    private static class StringEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) throws NullPointerException, EvaluationException {
            // For testing purposes simply return true if the event is non‑null.
            if (event == null) {
                throw new NullPointerException("event is null");
            }
            return true;
        }
    }

    /** Helper to create a fresh evaluator for each test. */
    private StringEvaluator newEvaluator() {
        return new StringEvaluator();
    }

    @Test
    public void defaultState_ShouldBeNotStartedAndNameNull() {
        StringEvaluator ev = newEvaluator();

        assertNull("Name should be null before being set", ev.getName());
        assertFalse("Evaluator should not be started by default", ev.isStarted());
    }

    @Test
    public void setName_Once_ShouldStoreName() {
        StringEvaluator ev = newEvaluator();
        String expectedName = "myEvaluator";

        ev.setName(expectedName);

        assertEquals("Name getter should return the value set via setName", expectedName, ev.getName());
    }

    @Test
    public void setName_Twice_ShouldThrowIllegalStateException() {
        StringEvaluator ev = newEvaluator();
        ev.setName("first");

        try {
            ev.setName("second");
            fail("Calling setName a second time must throw IllegalStateException");
        } catch (IllegalStateException ise) {
            // Expected exception – verify the message is meaningful.
            assertThat(ise.getMessage(), Matchers.containsString("name has been already set"));
        }
    }

    @Test
    public void lifecycle_StartAndStop_ShouldToggleStartedFlag() {
        StringEvaluator ev = newEvaluator();

        // start
        ev.start();
        assertTrue("After start() the evaluator must report isStarted() == true", ev.isStarted());

        // stop
        ev.stop();
        assertFalse("After stop() the evaluator must report isStarted() == false", ev.isStarted());
    }

    @Test
    public void evaluate_NonNullEvent_ShouldReturnTrue() throws Exception {
        StringEvaluator ev = newEvaluator();
        ev.start(); // life‑cycle not required for evaluate but exercising start does no harm

        assertTrue("evaluate should return true for a non‑null event", ev.evaluate("test"));
    }

    @Test
    public void evaluate_NullEvent_ShouldThrowNullPointerException() {
        StringEvaluator ev = newEvaluator();

        try {
            ev.evaluate(null);
            fail("evaluate(null) must throw NullPointerException");
        } catch (NullPointerException npe) {
            // Expected – verify the message
            assertThat(npe.getMessage(), Matchers.containsString("event is null"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
