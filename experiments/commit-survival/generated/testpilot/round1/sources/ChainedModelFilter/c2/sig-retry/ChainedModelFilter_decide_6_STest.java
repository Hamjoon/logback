package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.filter.Filter;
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
 *
 * The original test used a non‑existent {@code addFilter} method.  The
 * {@link ChainedModelFilter} class does not expose a public API for adding
 * filters; instead it keeps an internal {@code List<Filter<Model>>} named
 * {@code filters}.  The test now injects the desired filters via reflection,
 * which is safe in a unit‑test context and keeps the test focused on the
 * {@code decide} logic.
 */
public class ChainedModelFilter_decide_6_STest {

    @SuppressWarnings("unchecked")
    private static <T> Filter<T> mockFilter(Model model, FilterReply reply) {
        Filter<T> filter = (Filter<T>) Mockito.mock(Filter.class);
        Mockito.when(filter.decide(model)).thenReturn(reply);
        return filter;
    }

    private static void injectFilters(ChainedModelFilter chain,
                                      List<Filter<Model>> filters) throws Exception {
        Field f = ChainedModelFilter.class.getDeclaredField("filters");
        f.setAccessible(true);
        f.set(chain, filters);
    }

    @Test
    public void testDecide() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1: a DENY filter should short‑circuit the chain even if a later
        // filter would return ACCEPT.
        // --------------------------------------------------------------------
        ChainedModelFilter chain1 = new ChainedModelFilter();
        Model model = Mockito.mock(Model.class);

        Filter<Model> denyFilter   = mockFilter(model, FilterReply.DENY);
        Filter<Model> acceptFilter = mockFilter(model, FilterReply.ACCEPT);

        List<Filter<Model>> list1 = new ArrayList<>();
        list1.add(denyFilter);
        list1.add(acceptFilter);
        injectFilters(chain1, list1);

        assertEquals("Chain should return DENY when a filter denies the model",
                FilterReply.DENY, chain1.decide(model));

        // --------------------------------------------------------------------
        // Scenario 2: when the first filter is NEUTRAL and a later filter ACCEPTs,
        // the chain should return ACCEPT.
        // --------------------------------------------------------------------
        ChainedModelFilter chain2 = new ChainedModelFilter();

        Filter<Model> neutralFilter = mockFilter(model, FilterReply.NEUTRAL);
        Filter<Model> acceptFilter2 = mockFilter(model, FilterReply.ACCEPT);

        List<Filter<Model>> list2 = new ArrayList<>();
        list2.add(neutralFilter);
        list2.add(acceptFilter2);
        injectFilters(chain2, list2);

        assertEquals("Chain should return ACCEPT when a later filter accepts the model",
                FilterReply.ACCEPT, chain2.decide(model));
    }
}
