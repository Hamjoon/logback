package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 * The filter is expected to allow any model, i.e. always return {@link FilterReply#NEUTRAL}.
 */
public class AllowModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter with a Model class argument and a mock model instance
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test with a regular model
        FilterReply replyWithModel = filter.decide(mockModel);

        // Act: invoke the method under test with a null model (if the implementation tolerates it)
        FilterReply replyWithNull = filter.decide(null);

        // Assert: both calls should return NEUTRAL, meaning the filter allows the model to pass through
        assertEquals("AllowModelFilter should return NEUTRAL for a non‑null model",
                FilterReply.NEUTRAL, replyWithModel);
        assertEquals("AllowModelFilter should return NEUTRAL for a null model",
                FilterReply.NEUTRAL, replyWithNull);
    }
}
