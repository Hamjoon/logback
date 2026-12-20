package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#decide(Model)}.
 */
public class ChainedModelFilter_decide_6_STest {

    @Test
    public void testDecide() {
        // --------------------------------------------------------------------
        // Scenario 1: a DENY filter should short‑circuit the chain even if a later
        // filter would return ACCEPT.
        // --------------------------------------------------------------------
        ChainedModelFilter chain1 = new ChainedModelFilter();
        Model model = Mockito.mock(Model.class);

        @SuppressWarnings("unchecked")
        Filter<Model> denyFilter = (Filter<Model>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(model)).thenReturn(FilterReply.DENY);

        @SuppressWarnings("unchecked")
        Filter<Model> acceptFilter = (Filter<Model>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter.decide(model)).thenReturn(FilterReply.ACCEPT);

        chain1.addFilter(denyFilter);
        chain1.addFilter(acceptFilter);

        assertEquals("Chain should return DENY when a filter denies the model",
                FilterReply.DENY, chain1.decide(model));

        // --------------------------------------------------------------------
        // Scenario 2: when the first filter is NEUTRAL and a later filter ACCEPTs,
        // the chain should return ACCEPT.
        // --------------------------------------------------------------------
        ChainedModelFilter chain2 = new ChainedModelFilter();

        @SuppressWarnings("unchecked")
        Filter<Model> neutralFilter = (Filter<Model>) Mockito.mock(Filter.class);
        Mockito.when(neutralFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);

        @SuppressWarnings("unchecked")
        Filter<Model> acceptFilter2 = (Filter<Model>) Mockito.mock(Filter.class);
        Mockito.when(acceptFilter2.decide(model)).thenReturn(FilterReply.ACCEPT);

        chain2.addFilter(neutralFilter);
        chain2.addFilter(acceptFilter2);

        assertEquals("Chain should return ACCEPT when a later filter accepts the model",
                FilterReply.ACCEPT, chain2.decide(model));
    }
}
