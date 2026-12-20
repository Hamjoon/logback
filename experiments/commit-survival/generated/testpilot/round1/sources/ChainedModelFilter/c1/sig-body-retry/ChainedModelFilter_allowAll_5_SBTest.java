package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ChainedModelFilter#allowAll()}.
 */
public class ChainedModelFilter_allowAll_5_SBTest {

    @Test
    public void testAllowAll() throws Exception {
        // Arrange: create a fresh filter instance
        ChainedModelFilter filter = new ChainedModelFilter();

        // Use reflection to obtain the private List<ModelFilter> field that stores the chain
        Field modelFiltersField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        modelFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> beforeList = (List<Object>) modelFiltersField.get(filter);
        int sizeBefore = beforeList.size();

        // Act: invoke allowAll()
        ChainedModelFilter returned = filter.allowAll();

        // Assert: the method returns the same instance (fluent API)
        assertSame("allowAll() should return the same ChainedModelFilter instance", filter, returned);

        // Retrieve the list again after the call
        @SuppressWarnings("unchecked")
        List<Object> afterList = (List<Object>) modelFiltersField.get(filter);
        int sizeAfter = afterList.size();

        // The list size must have increased by exactly one
        assertEquals("modelFilters size should increase by one after allowAll()", sizeBefore + 1, sizeAfter);

        // The newly added element should be a filter that allows everything.
        // We verify this indirectly by checking the overall decision of the chain.
        Model dummyModel = new Model() {};
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("After allowAll(), the chain should return NEUTRAL (allow‑all) for any model",
                FilterReply.NEUTRAL, reply);
    }
}
