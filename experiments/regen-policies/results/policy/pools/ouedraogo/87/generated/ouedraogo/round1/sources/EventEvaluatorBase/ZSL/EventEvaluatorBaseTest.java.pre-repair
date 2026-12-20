package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete subclass used only for exercising the non‑abstract behaviour
     * of {@link EventEvaluatorBase}.  The {@code evaluate} method is trivial because
     * the tests focus on the base‑class state handling.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) throws NullPointerException, EvaluationException {
            // simple deterministic implementation
            return event != null;
        }
    }

    @Test
    public void defaultState_isNotStartedAndNameIsNull() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // By default the evaluator should not be started
        assertFalse("Evaluator should be initially stopped", evaluator.isStarted());

        // Name is not set initially
        assertNull("Evaluator name should be null before being set", evaluator.getName());
    }

    @Test
    public void startChangesStartedFlagToTrue() {
        DummyEvaluator evaluator = new DummyEvaluator();

        evaluator.start();
        assertTrue("Evaluator should report started after start()", evaluator.isStarted());
    }

    @Test
    public void stopChangesStartedFlagToFalse() {
        DummyEvaluator evaluator = new DummyEvaluator();

        evaluator.start(); // first start
        evaluator.stop(); // then stop
        assertFalse("Evaluator should report not started after stop()", evaluator.isStarted());
    }

    @Test
    public void startStopSequenceTogglesCorrectly() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // start -> true
        evaluator.start();
        assertTrue(evaluator.isStarted());

        // stop -> false
        evaluator.stop();
        assertFalse(evaluator.isStarted());

        // start again -> true
        evaluator.start();
        assertTrue(evaluator.isStarted());
    }

    @Test
    public void setNameStoresValueAndIsRetrievable() {
        DummyEvaluator evaluator = new DummyEvaluator();

        String testName = "myEvaluator";
        evaluator.setName(testName);

        assertThat("getName should return the value set via setName",
                evaluator.getName(), is(equalTo(testName)));
    }

    @Test
    public void setNameCannotBeCalledTwice() {
        DummyEvaluator evaluator = new DummyEvaluator();

        evaluator.setName("first");
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> evaluator.setName("second")
        );
        assertThat(exception.getMessage(), containsString("name has been already set"));
    }

    @Test
    public void setNameAllowsNullWhenNeverSetBefore() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // Setting a null name is permitted because the internal field is still null
        evaluator.setName(null);
        assertNull(evaluator.getName());

        // Subsequent attempt to set (even to a non‑null value) must fail
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> evaluator.setName("nonNull")
        );
        assertThat(ex.getMessage(), containsString("name has been already set"));
    }

    @Test
    public void startAndStopDoNotAffectName() {
        DummyEvaluator evaluator = new DummyEvaluator();
        String name = "stableName";
        evaluator.setName(name);

        evaluator.start();
        assertTrue(evaluator.isStarted());
        assertEquals(name, evaluator.getName());

        evaluator.stop();
        assertFalse(evaluator.isStarted());
        assertEquals(name, evaluator.getName());
    }

    @Test
    public void evaluateReturnsTrueForNonNullAndFalseForNull() throws Exception {
        DummyEvaluator evaluator = new DummyEvaluator();

        assertTrue("Non‑null event should evaluate to true", evaluator.evaluate(new Object()));
        assertFalse("Null event should evaluate to false", evaluator.evaluate(null));
    }
}
