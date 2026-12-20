package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EvaluatorFilter#decide(Object)} covering the main decision branches.
 */
public class EvaluatorFilter_decide_4_SBTest {

    @Test
    public void testDecide() throws Exception {
        Object dummyEvent = new Object();

        // --------------------------------------------------------------------
        // 1. Filter not started -> NEUTRAL
        // --------------------------------------------------------------------
        EventEvaluator<Object> evaluator1 = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator1.isStarted()).thenReturn(true);
        EvaluatorFilter<Object> filter1 = new EvaluatorFilter<>();
        filter1.setEvaluator(evaluator1);
        filter1.setOnMatch(FilterReply.ACCEPT);
        filter1.setOnMismatch(FilterReply.DENY);
        // note: we deliberately do NOT call filter1.start()
        assertThat(filter1.decide(dummyEvent), is(FilterReply.NEUTRAL));

        // --------------------------------------------------------------------
        // 2. Evaluator not started -> NEUTRAL
        // --------------------------------------------------------------------
        EventEvaluator<Object> evaluator2 = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator2.isStarted()).thenReturn(false);
        EvaluatorFilter<Object> filter2 = new EvaluatorFilter<>();
        filter2.setEvaluator(evaluator2);
        filter2.setOnMatch(FilterReply.ACCEPT);
        filter2.setOnMismatch(FilterReply.DENY);
        filter2.start(); // filter is started, evaluator is not
        assertThat(filter2.decide(dummyEvent), is(FilterReply.NEUTRAL));

        // --------------------------------------------------------------------
        // 3. Evaluator returns true -> onMatch (ACCEPT)
        // --------------------------------------------------------------------
        EventEvaluator<Object> evaluator3 = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator3.isStarted()).thenReturn(true);
        Mockito.when(evaluator3.evaluate(dummyEvent)).thenReturn(true);
        EvaluatorFilter<Object> filter3 = new EvaluatorFilter<>();
        filter3.setEvaluator(evaluator3);
        filter3.setOnMatch(FilterReply.ACCEPT);
        filter3.setOnMismatch(FilterReply.DENY);
        filter3.start();
        assertThat(filter3.decide(dummyEvent), is(FilterReply.ACCEPT));

        // --------------------------------------------------------------------
        // 4. Evaluator returns false -> onMismatch (DENY)
        // --------------------------------------------------------------------
        EventEvaluator<Object> evaluator4 = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator4.isStarted()).thenReturn(true);
        Mockito.when(evaluator4.evaluate(dummyEvent)).thenReturn(false);
        EvaluatorFilter<Object> filter4 = new EvaluatorFilter<>();
        filter4.setEvaluator(evaluator4);
        filter4.setOnMatch(FilterReply.ACCEPT);
        filter4.setOnMismatch(FilterReply.DENY);
        filter4.start();
        assertThat(filter4.decide(dummyEvent), is(FilterReply.DENY));

        // --------------------------------------------------------------------
        // 5. Evaluator throws EvaluationException -> NEUTRAL
        // --------------------------------------------------------------------
        EventEvaluator<Object> evaluator5 = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator5.isStarted()).thenReturn(true);
        Mockito.when(evaluator5.evaluate(dummyEvent))
               .thenThrow(new EvaluationException("forced exception"));
        EvaluatorFilter<Object> filter5 = new EvaluatorFilter<>();
        filter5.setEvaluator(evaluator5);
        filter5.setOnMatch(FilterReply.ACCEPT);
        filter5.setOnMismatch(FilterReply.DENY);
        filter5.start();
        assertThat(filter5.decide(dummyEvent), is(FilterReply.NEUTRAL));
    }
}
