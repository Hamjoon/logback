package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the static factory method {@code ChainedModelFilter.newInstance()}.
 */
public class ChainedModelFilter_newInstance_1_STest {

    @Test
    public void testNewInstance() throws Exception {
        // Obtain a new instance via the static factory.
        ChainedModelFilter filter = ChainedModelFilter.newInstance();

        // Basic sanity checks.
        assertNotNull("newInstance() must not return null", filter);
        assertTrue("Returned object must be a ChainedModelFilter", filter instanceof ChainedModelFilter);

        // The freshly created filter should contain no delegated filters.
        // Use reflection to inspect the private 'filters' field (implementation detail).
        Field filtersField = ChainedModelFilter.class.getDeclaredField("filters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> internalFilters = (List<?>) filtersField.get(filter);
        assertThat("The internal filter list should be empty", internalFilters, Matchers.empty());

        // The default decision for any model should be NEUTRAL because there are no filters.
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("With no delegated filters the decision must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }
}
