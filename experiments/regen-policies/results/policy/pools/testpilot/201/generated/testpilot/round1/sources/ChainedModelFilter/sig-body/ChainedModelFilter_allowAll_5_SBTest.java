package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ChainedModelFilter_allowAll_5_SBTest {

    @Test
    public void testAllowAll() throws Exception {
        // Arrange: create a fresh filter chain
        ChainedModelFilter filterChain = new ChainedModelFilter();

        // Act: add the AllowAllModelFilter via the public API
        filterChain.allowAll();

        // Use reflection to inspect the private 'modelFilters' list
        Field modelFiltersField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        modelFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> modelFilters = (List<Object>) modelFiltersField.get(filterChain);

        // Assert: exactly one filter has been added
        assertEquals("modelFilters should contain exactly one element after allowAll()", 1, modelFilters.size());

        // Assert: the added filter is an instance of the expected inner class AllowAllModelFilter
        Object addedFilter = modelFilters.get(0);
        String simpleName = addedFilter.getClass().getSimpleName();
        assertEquals("The added filter should be AllowAllModelFilter", "AllowAllModelFilter", simpleName);

        // Additionally, verify that the filter behaves as expected (accepts any model)
        // We locate the 'decide' method (inherited from Filter<Model>) via reflection
        // and invoke it with a dummy Model instance.
        Model dummyModel = new Model() {}; // anonymous concrete Model
        FilterReply reply = (FilterReply) addedFilter.getClass()
                .getMethod("decide", Model.class)
                .invoke(addedFilter, dummyModel);
        assertEquals("AllowAllModelFilter should return FilterReply.ACCEPT for any model",
                FilterReply.ACCEPT, reply);
    }
}
