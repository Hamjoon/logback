package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class ChainedModelFilter_decide_6_SBTest {

    @Test
    public void testDecide() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: first filter NEUTRAL, second ACCEPT → result ACCEPT,
        // third filter must NOT be consulted.
        // -----------------------------------------------------------------
        Model model = mock(Model.class);

        ModelFilter f1 = mock(ModelFilter.class);
        ModelFilter f2 = mock(ModelFilter.class);
        ModelFilter f3 = mock(ModelFilter.class);

        when(f1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(f2.decide(model)).thenReturn(FilterReply.ACCEPT);
        // f3 is left to return DENY if it were called, but we will verify it is not.
        when(f3.decide(model)).thenReturn(FilterReply.DENY);

        ChainedModelFilter chained = new ChainedModelFilter();
        // inject the list of filters via reflection (the field is package‑private in the real class)
        Field field = ChainedModelFilter.class.getDeclaredField("modelFilters");
        field.setAccessible(true);
        List<ModelFilter> list1 = new ArrayList<>(Arrays.asList(f1, f2, f3));
        field.set(chained, list1);

        FilterReply reply1 = chained.decide(model);
        assertEquals("The chain should stop at the first non‑NEUTRAL reply (ACCEPT).",
                FilterReply.ACCEPT, reply1);
        // verify that the third filter was never invoked
        verify(f3, never()).decide(any(Model.class));

        // -----------------------------------------------------------------
        // Scenario 2: all filters return NEUTRAL → result NEUTRAL.
        // -----------------------------------------------------------------
        ModelFilter g1 = mock(ModelFilter.class);
        ModelFilter g2 = mock(ModelFilter.class);
        when(g1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(g2.decide(model)).thenReturn(FilterReply.NEUTRAL);

        ChainedModelFilter chainedAllNeutral = new ChainedModelFilter();
        List<ModelFilter> list2 = new ArrayList<>(Arrays.asList(g1, g2));
        field.set(chainedAllNeutral, list2);

        FilterReply reply2 = chainedAllNeutral.decide(model);
        assertEquals("When every filter is NEUTRAL the chain must return NEUTRAL.",
                FilterReply.NEUTRAL, reply2);
    }
}
