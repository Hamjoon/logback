package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ChainedModelFilter_decide_6_SBTest {

    @Test
    public void testDecide() {
        // --------------------------------------------------------------------
        // Scenario 1 – the chain returns ACCEPT as soon as a filter does so.
        // --------------------------------------------------------------------
        Model model = Mockito.mock(Model.class);

        ModelFilter filter1 = Mockito.mock(ModelFilter.class);
        ModelFilter filter2 = Mockito.mock(ModelFilter.class);
        ModelFilter filter3 = Mockito.mock(ModelFilter.class);

        Mockito.when(filter1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter2.decide(model)).thenReturn(FilterReply.ACCEPT);
        // filter3 should never be invoked
        Mockito.when(filter3.decide(model)).thenReturn(FilterReply.DENY);

        ChainedModelFilter chain = new ChainedModelFilter();
        chain.addModelFilter(filter1);
        chain.addModelFilter(filter2);
        chain.addModelFilter(filter3);

        FilterReply reply = chain.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);

        Mockito.verify(filter1).decide(model);
        Mockito.verify(filter2).decide(model);
        Mockito.verify(filter3, Mockito.never()).decide(model);

        // --------------------------------------------------------------------
        // Scenario 2 – all filters are NEUTRAL, the chain must return NEUTRAL.
        // --------------------------------------------------------------------
        ModelFilter f1 = Mockito.mock(ModelFilter.class);
        ModelFilter f2 = Mockito.mock(ModelFilter.class);

        Mockito.when(f1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(f2.decide(model)).thenReturn(FilterReply.NEUTRAL);

        ChainedModelFilter chainAllNeutral = new ChainedModelFilter();
        chainAllNeutral.addModelFilter(f1);
        chainAllNeutral.addModelFilter(f2);

        FilterReply reply2 = chainAllNeutral.decide(model);
        assertEquals(FilterReply.NEUTRAL, reply2);

        Mockito.verify(f1).decide(model);
        Mockito.verify(f2).decide(model);
    }
}
