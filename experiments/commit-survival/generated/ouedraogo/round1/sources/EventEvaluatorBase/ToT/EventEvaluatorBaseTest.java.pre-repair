package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorBaseTest {

    /**
     * Minimal concrete implementation of the abstract EventEvaluatorBase.
     * The evaluate method is irrelevant for the lifecycle / naming tests,
     * therefore it simply returns false.
     */
    private static class DummyEvaluator extends EventEvaluatorBase<Object> {
        @Override
        public boolean evaluate(Object event) throws NullPointerException, EvaluationException {
            return false;
        }
    }

    /***  getName()  ***/
    @Test
    public void getName_ShouldReturnNull_WhenNeverSet() {
        DummyEvaluator evaluator = new DummyEvaluator();
        assertThat("Name should be null before any call to setName()", evaluator.getName(), nullValue());
    }

    @Test
    public void getName_ShouldReturnAssignedValue_AfterSetName() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName("myEvaluator");
        assertThat(evaluator.getName(), is("myEvaluator"));
    }

    @Test
    public void getName_ShouldAllowNullValue_WhenSetNameIsCalledWithNull() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName(null); // allowed – the class does not forbid null
        assertThat(evaluator.getName(), nullValue());
    }

    /***  setName(String)  ***/
    @Test
    public void setName_ShouldAssignName_WhenFirstCall() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName("first");
        assertThat(evaluator.getName(), is("first"));
    }

    @Test
    public void setName_ShouldThrowIllegalStateException_WhenCalledMoreThanOnce() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.setName("first");

        try {
            evaluator.setName("second");
            fail("Expected IllegalStateException because name has already been set");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("name has been already set"));
        }
    }

    /***  isStarted()  ***/
    @Test
    public void isStarted_ShouldBeFalse_ByDefault() {
        DummyEvaluator evaluator = new DummyEvaluator();
        assertFalse("Evaluator should not be started initially", evaluator.isStarted());
    }

    @Test
    public void isStarted_ShouldReflectStartAndStopCalls() {
        DummyEvaluator evaluator = new DummyEvaluator();

        evaluator.start();
        assertTrue("After start() isStarted() must return true", evaluator.isStarted());

        evaluator.stop();
        assertFalse("After stop() isStarted() must return false", evaluator.isStarted());
    }

    /***  start()  ***/
    @Test
    public void start_ShouldSetStartedFlag_ToTrue() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start();
        assertTrue(evaluator.isStarted());
    }

    @Test
    public void start_ShouldBeIdempotent() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start();
        evaluator.start(); // second call must not change the flag
        assertTrue(evaluator.isStarted());
    }

    /***  stop()  ***/
    @Test
    public void stop_ShouldSetStartedFlag_ToFalse() {
        DummyEvaluator evaluator = new DummyEvaluator();
        evaluator.start(); // make sure we are in the started state first
        evaluator.stop();
        assertFalse(evaluator.isStarted());
    }

    @Test
    public void stop_ShouldBeIdempotent_WhenCalledWhileAlreadyStopped() {
        DummyEvaluator evaluator = new DummyEvaluator();
        // never started, directly stop
        evaluator.stop();
        assertFalse(evaluator.isStarted());

        // start then stop twice
        evaluator.start();
        evaluator.stop();
        evaluator.stop(); // second stop must leave the flag false
        assertFalse(evaluator.isStarted());
    }

    /***  Combined lifecycle & naming scenarios ***/
    @Test
    public void combinedScenario_NameAndLifecycle_ShouldBehaveIndependently() {
        DummyEvaluator evaluator = new DummyEvaluator();

        // set name first
        evaluator.setName("combo");
        assertThat(evaluator.getName(), is("combo"));
        assertFalse(evaluator.isStarted());

        // start
        evaluator.start();
        assertTrue(evaluator.isStarted());

        // stop
        evaluator.stop();
        assertFalse(evaluator.isStarted());

        // name must stay unchanged throughout
        assertThat(evaluator.getName(), is("combo"));
    }
}
