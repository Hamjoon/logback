package ch.qos.logback.core.filter;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class EvaluatorFilter_decide_4_SBTest {

    @Test
    public void testDecide() {
        // --------------------------------------------------------------------
        // Common test data
        // --------------------------------------------------------------------
        Object event = new Object();

        // --------------------------------------------------------------------
        // 1. Filter not started → always NEUTRAL
        // --------------------------------------------------------------------
        EvaluatorFilter<Object> filter1 = Mockito.spy(new EvaluatorFilter<>());
        EventEvaluator<Object> eval1 = mock(EventEvaluator.class);
        when(eval1.isStarted()).thenReturn(true);
        filter1.setEvaluator(eval1);
        filter1.setOnMatch(FilterReply.ACCEPT);
        filter1.setOnMismatch(FilterReply.DENY);
        // filter1.start() is NOT called → not started
        assertEquals(FilterReply.NEUTRAL, filter1.decide(event));

        // --------------------------------------------------------------------
        // 2. Filter started but evaluator not started → NEUTRAL
        // --------------------------------------------------------------------
        EvaluatorFilter<Object> filter2 = Mockito.spy(new EvaluatorFilter<>());
        EventEvaluator<Object> eval2 = mock(EventEvaluator.class);
        when(eval2.isStarted()).thenReturn(false); // evaluator not started
        filter2.setEvaluator(eval2);
        filter2.setOnMatch(FilterReply.ACCEPT);
        filter2.setOnMismatch(FilterReply.DENY);
        filter2.start(); // filter is started
        assertEquals(FilterReply.NEUTRAL, filter2.decide(event));

        // --------------------------------------------------------------------
        // 3. Both started, evaluator returns true → onMatch
        // --------------------------------------------------------------------
        EvaluatorFilter<Object> filter3 = Mockito.spy(new EvaluatorFilter<>());
        EventEvaluator<Object> eval3 = mock(EventEvaluator.class);
        when(eval3.isStarted()).thenReturn(true);
        when(eval3.evaluate(event)).thenReturn(true);
        filter3.setEvaluator(eval3);
        filter3.setOnMatch(FilterReply.ACCEPT);
        filter3.setOnMismatch(FilterReply.DENY);
        filter3.start();
        assertEquals(FilterReply.ACCEPT, filter3.decide(event));

        // --------------------------------------------------------------------
        // 4. Both started, evaluator returns false → onMismatch
        // --------------------------------------------------------------------
        EvaluatorFilter<Object> filter4 = Mockito.spy(new EvaluatorFilter<>());
        EventEvaluator<Object> eval4 = mock(EventEvaluator.class);
        when(eval4.isStarted()).thenReturn(true);
        when(eval4.evaluate(event)).thenReturn(false);
        filter4.setEvaluator(eval4);
        filter4.setOnMatch(FilterReply.ACCEPT);
        filter4.setOnMismatch(FilterReply.DENY);
        filter4.start();
        assertEquals(FilterReply.DENY, filter4.decide(event));

        // --------------------------------------------------------------------
        // 5. Evaluator throws EvaluationException → NEUTRAL and error logged
        // --------------------------------------------------------------------
        EvaluatorFilter<Object> filter5 = Mockito.spy(new EvaluatorFilter<>());
        EventEvaluator<Object> eval5 = mock(EventEvaluator.class);
        when(eval5.isStarted()).thenReturn(true);
        when(eval5.getName()).thenReturn("myEvaluator");
        when(eval5.evaluate(event)).thenThrow(new EvaluationException("boom"));
        filter5.setEvaluator(eval5);
        filter5.setOnMatch(FilterReply.ACCEPT);
        filter5.setOnMismatch(FilterReply.DENY);
        filter5.start();

        FilterReply result = filter5.decide(event);
        assertEquals(FilterReply.NEUTRAL, result);
        // verify that addError was invoked with a message containing the evaluator name
        verify(filter5).addError(argThat((String s) -> s.contains("myEvaluator")), any(EvaluationException.class));
    }
}
