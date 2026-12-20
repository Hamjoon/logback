package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class EvaluatorFilterTest {

    /**
     * Simple concrete EventEvaluator used in the tests.
     */
    static class DummyEvaluator<E> implements EventEvaluator<E> {

        private boolean started = false;
        private boolean result = false;
        private boolean throwEvalException = false;
        private EvaluationException evalException = null;
        private String name = "dummy";

        void setResult(boolean result) { this.result = result; }
        void setThrowEvalException(EvaluationException ex) {
            this.throwEvalException = true;
            this.evalException = ex;
        }
        void setStarted(boolean started) { this.started = started; }

        // LifeCycle
        @Override public void start() { this.started = true; }
        @Override public void stop() { this.started = false; }
        @Override public boolean isStarted() { return started; }

        // EventEvaluator
        @Override
        public boolean evaluate(E event) throws EvaluationException {
            if (throwEvalException) {
                if (evalException != null) {
                    throw evalException;
                }
                throw new EvaluationException("forced");
            }
            return result;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // ContextAware – no‑op for the purpose of these unit tests
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /* ---------------------------------------------------------------------- */
    /*  1. start()                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void start_WithEvaluator_ShouldStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        filter.setEvaluator(ev);

        // both filter and evaluator are not started yet
        assertFalse(filter.isStarted());
        assertFalse(ev.isStarted());

        filter.start();

        // start() on the filter delegates to AbstractMatcherFilter.start()
        // which marks the filter as started (the concrete implementation is
        // inside the library – we only verify the observable state).
        assertTrue(filter.isStarted());
    }

    @Test
    public void start_WithoutEvaluator_ShouldNotStartFilter() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();

        filter.start();

        // because evaluator is null the filter must stay not‑started
        assertFalse(filter.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. getEvaluator() / setEvaluator(..)                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setAndGetEvaluator_ShouldReturnSameInstance() {
        EvaluatorFilter<Integer> filter = new EvaluatorFilter<>();
        DummyEvaluator<Integer> ev = new DummyEvaluator<>();

        filter.setEvaluator(ev);
        assertSame(ev, filter.getEvaluator());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. decide(E) – normal behaviour                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void decide_EvaluatorTrue_ReturnsOnMatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setResult(true);
        ev.start();                     // evaluator is started
        filter.setEvaluator(ev);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();                 // starts the filter

        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.ACCEPT, reply);
    }

    @Test
    public void decide_EvaluatorFalse_ReturnsOnMismatch() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setResult(false);
        ev.start();
        filter.setEvaluator(ev);
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        filter.start();

        FilterReply reply = filter.decide("any event");
        assertEquals(FilterReply.DENY, reply);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. decide(E) – edge cases                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void decide_FilterNotStarted_ReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setResult(true);
        ev.start();
        filter.setEvaluator(ev);
        // note: we do NOT call filter.start()
        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_EvaluatorNotStarted_ReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setResult(true);
        // evaluator is left not started
        filter.setEvaluator(ev);
        filter.start();                 // filter itself is started
        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_EvaluatorThrowsEvaluationException_ReturnsNeutral() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setThrowEvalException(new EvaluationException("forced"));
        ev.start();
        filter.setEvaluator(ev);
        filter.start();

        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
        // The filter logs the error internally – we cannot inspect the log
        // without a full Logback context, but the contract is that NEUTRAL is
        // returned.
    }

    @Test(expected = NullPointerException.class)
    public void decide_EvaluatorThrowsNullPointerException_Propagates() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<String>() {
            @Override
            public boolean evaluate(String event) {
                throw new NullPointerException("forced NPE");
            }
        };
        ev.start();
        filter.setEvaluator(ev);
        filter.start();

        // The NPE is not caught by the filter, so the test expects it.
        filter.decide(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Additional sanity checks                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void decide_WithDefaultOnMatchAndOnMismatch_ReturnsNeutralByDefault() {
        EvaluatorFilter<String> filter = new EvaluatorFilter<>();
        DummyEvaluator<String> ev = new DummyEvaluator<>();
        ev.setResult(true);
        ev.start();
        filter.setEvaluator(ev);
        filter.start();                 // defaults are NEUTRAL for both
        FilterReply reply = filter.decide("event");
        assertEquals(FilterReply.NEUTRAL, reply);
    }
}
