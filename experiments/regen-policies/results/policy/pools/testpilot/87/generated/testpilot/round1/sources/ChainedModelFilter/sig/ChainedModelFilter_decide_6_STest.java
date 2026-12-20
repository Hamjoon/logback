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
public class ChainedModelFilter_decide_6_STest {

    @Test
    public void testDecide() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ChainedModelFilter and inject two mock filters
        // -----------------------------------------------------------------
        ChainedModelFilter chainedFilter = new ChainedModelFilter();

        // mock Model (the object being filtered)
        Model mockModel = Mockito.mock(Model.class);

        // mock ModelFilter – first returns NEUTRAL, second returns ACCEPT
        ModelFilter firstFilter = Mockito.mock(ModelFilter.class);
        ModelFilter secondFilter = Mockito.mock(ModelFilter.class);

        Mockito.when(firstFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(secondFilter.decide(mockModel)).thenReturn(FilterReply.ACCEPT);

        // The internal list that ChainedModelFilter iterates over is private.
        // We set it via reflection to contain our two mocks.
        Field filtersField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        filtersField.setAccessible(true);
        List<ModelFilter> filterList = new ArrayList<>();
        filterList.add(firstFilter);
        filterList.add(secondFilter);
        filtersField.set(chainedFilter, filterList);

        // -----------------------------------------------------------------
        // Act – invoke decide()
        // -----------------------------------------------------------------
        FilterReply result = chainedFilter.decide(mockModel);

        // -----------------------------------------------------------------
        // Assert – the result should be the first non‑NEUTRAL reply (ACCEPT)
        // -----------------------------------------------------------------
        assertEquals("ChainedModelFilter should return the first non‑NEUTRAL reply",
                FilterReply.ACCEPT, result);

        // -----------------------------------------------------------------
        // Additional check: when all filters return NEUTRAL the outcome is NEUTRAL
        // -----------------------------------------------------------------
        Mockito.when(firstFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(secondFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        FilterReply neutralResult = chainedFilter.decide(mockModel);
        assertEquals("When all filters are NEUTRAL the overall reply must be NEUTRAL",
                FilterReply.NEUTRAL, neutralResult);
    }
}
