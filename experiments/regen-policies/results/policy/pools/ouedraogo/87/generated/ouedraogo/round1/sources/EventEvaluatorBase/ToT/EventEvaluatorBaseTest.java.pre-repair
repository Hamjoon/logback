package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link EventEvaluatorBase}
     * that simply returns {@code false} for any event.  This class is only used
     * to instantiate an object so that the non‑abstract behaviour of the base
     * class can be exercised.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<String> {
        @Override
        public boolean evaluate(String event) {
            return false;
        }
    }

    /*** getName / setName ***/

    @Test
    public void getName_ShouldReturnNullWhenNeverSet() {
        DummyEvaluator evaluator = new DummyEvaluator();
        assertThat(evaluator.getName(), is(nullValue()));
    }

    @Test
    public void setName_ShouldStoreProvidedName() {
        DummyEvaluator evaluator = new DummyEvaluator();
        String expected = "myEvaluator";
        evaluator.setName(expected);
        assertThat(evaluator.getName(), is(expected));
    }

    @Test
    public void setName_ShouldAllowNullValue() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName(null);               // allowed – no validation in code
        assertThat(evaluator.getName(), is(nullValue()));
    }

    @Test(expected = IllegalStateException.class)
    public void setName_ShouldThrowWhenNameAlreadySet() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName("first");
        // second call must fail
        evaluator.setName("second");
    }

    @Test
    public void setName_SecondCallThrows_WithCorrectMessage() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName("once");
        try {
            evaluator.setName("twice");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("name has been already set"));
        }
    }

    /*** LifeCycle (isStarted / start / stop) ***/

    @Test
    public void isStarted_ShouldReturnFalseBeforeStart() {
        DummyEvaluator evaluator = new DummyEvaluator();
        assertFalse(evaluator.isStarted());
    }

    @Test
    public void start_ShouldMarkEvaluatorAsStarted() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start();
        assertTrue(evaluator.isStarted());
    }

    @Test
    public void stop_ShouldMarkEvaluatorAsNotStarted() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start();   // move to started state first
        evaluator.stop();
        assertFalse(evaluator.isStarted());
    }

    @Test
    public void start_IsIdempotent() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start();
        assertTrue(evaluator.isStarted());
        evaluator.start();   // second call should keep the state true
        assertTrue(evaluator.isStarted());
    }

    @Test
    public void stop_IsIdempotent() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.stop();   // calling stop before start – should stay false
        assertFalse(evaluator.isStarted());
        evaluator.start();
        evaluator.stop();
        assertFalse(evaluator.isStarted());
        evaluator.stop();   // second stop – still false
        assertFalse(evaluator.isStarted());
    }

    @Test
    public void lifecycleSequence_StartStopStart_ShouldToggleCorrectly() {
        DummyEvaluator evaluator = new DummyEvaluator();

        evaluator.start();
        assertTrue(evaluator.isStarted());

        evaluator.stop();
        assertFalse(evaluator.isStarted());

        evaluator.start();
        assertTrue(evaluator.isStarted());
    }
}
