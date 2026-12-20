package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ChainedModelFilter#decide(Model)}.
 */
public class ChainedModelFilter_decide_6_SBTest {

    @Test
    public void testDecide() throws Exception {
        // --------------------------------------------------------------------
        // Common mock objects
        // --------------------------------------------------------------------
        Model model = Mockito.mock(Model.class);
        ModelFilter acceptFilter = Mockito.mock(ModelFilter.class);
        ModelFilter neutralFilter = Mockito.mock(ModelFilter.class);
        ModelFilter denyFilter = Mockito.mock(ModelFilter.class);

        Mockito.when(acceptFilter.decide(model)).thenReturn(FilterReply.ACCEPT);
        Mockito.when(neutralFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(denyFilter.decide(model)).thenReturn(FilterReply.DENY);

        // --------------------------------------------------------------------
        // Scenario 1: first filter returns ACCEPT → overall ACCEPT,
        // later filters must NOT be invoked.
        // --------------------------------------------------------------------
        ChainedModelFilter chain1 = new ChainedModelFilter();
        setModelFilters(chain1, acceptFilter, neutralFilter, denyFilter);
        assertEquals(FilterReply.ACCEPT, chain1.decide(model));

        Mockito.verify(acceptFilter).decide(model);
        Mockito.verifyNoMoreInteractions(neutralFilter, denyFilter);

        // --------------------------------------------------------------------
        // Scenario 2: first filter NEUTRAL, second DENY → overall DENY.
        // --------------------------------------------------------------------
        ChainedModelFilter chain2 = new ChainedModelFilter();
        setModelFilters(chain2, neutralFilter, denyFilter);
        assertEquals(FilterReply.DENY, chain2.decide(model));

        Mockito.verify(neutralFilter, Mockito.times(1)).decide(model);
        Mockito.verify(denyFilter, Mockito.times(1)).decide(model);

        // --------------------------------------------------------------------
        // Scenario 3: all filters NEUTRAL → overall NEUTRAL.
        // --------------------------------------------------------------------
        ModelFilter neutral1 = Mockito.mock(ModelFilter.class);
        ModelFilter neutral2 = Mockito.mock(ModelFilter.class);
        Mockito.when(neutral1.decide(model)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(neutral2.decide(model)).thenReturn(FilterReply.NEUTRAL);

        ChainedModelFilter chain3 = new ChainedModelFilter();
        setModelFilters(chain3, neutral1, neutral2);
        assertEquals(FilterReply.NEUTRAL, chain3.decide(model));

        Mockito.verify(neutral1).decide(model);
        Mockito.verify(neutral2).decide(model);
    }

    /**
     * Helper that injects a list of {@link ModelFilter}s into a {@link ChainedModelFilter}
     * via reflection. This avoids reliance on any public mutator that the class may or may
     * not expose.
     */
    private static void setModelFilters(ChainedModelFilter target, ModelFilter... filters) throws Exception {
        Field field = ChainedModelFilter.class.getDeclaredField("modelFilters");
        field.setAccessible(true);
        List<ModelFilter> list = new ArrayList<>();
        for (ModelFilter f : filters) {
            list.add(f);
        }
        field.set(target, list);
    }
}
