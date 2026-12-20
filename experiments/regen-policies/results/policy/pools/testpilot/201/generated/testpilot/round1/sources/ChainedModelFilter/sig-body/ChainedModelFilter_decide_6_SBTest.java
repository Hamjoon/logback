package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

public class ChainedModelFilter_decide_6_SBTest {

    @Test
    public void testDecide() {
        // ----- Scenario 1: first NEUTRAL, second ACCEPT, third should NOT be invoked -----
        Model model = Mockito.mock(Model.class);

        ModelFilter f1 = Mockito.mock(ModelFilter.class);
        ModelFilter f2 = Mockito.mock(ModelFilter.class);
        ModelFilter f3 = Mockito.mock(ModelFilter.class);

        Mockito.when(f1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(model)).thenReturn(FilterReply.ACCEPT);
        // f3 is set to DENY but must never be called
        Mockito.when(f3.decide(model)).thenReturn(FilterReply.DENY);

        ChainedModelFilter chain = new ChainedModelFilter();
        chain.addModelFilter(f1);
        chain.addModelFilter(f2);
        chain.addModelFilter(f3);

        FilterReply reply = chain.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
        // verify that the third filter was never consulted
        Mockito.verify(f3, Mockito.never()).decide(Mockito.any());

        // ----- Scenario 2: all filters return NEUTRAL -> overall NEUTRAL -----
        ModelFilter n1 = Mockito.mock(ModelFilter.class);
        ModelFilter n2 = Mockito.mock(ModelFilter.class);
        Mockito.when(n1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(n2.decide(model)).thenReturn(FilterReply.NEUTRAL);

        ChainedModelFilter allNeutral = new ChainedModelFilter();
        allNeutral.addModelFilter(n1);
        allNeutral.addModelFilter(n2);

        FilterReply neutralReply = allNeutral.decide(model);
        assertEquals(FilterReply.NEUTRAL, neutralReply);
    }
}
