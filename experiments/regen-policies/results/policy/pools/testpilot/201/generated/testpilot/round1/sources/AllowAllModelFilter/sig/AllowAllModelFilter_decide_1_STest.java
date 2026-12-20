package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AllowAllModelFilter#decide(Model)}.
 */
public class AllowAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock model instance
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model and with null
        FilterReply replyWithModel = filter.decide(mockModel);
        FilterReply replyWithNull = filter.decide(null);

        // Assert: the filter must allow everything, i.e. return NEUTRAL in both cases
        assertEquals("AllowAllModelFilter should return NEUTRAL for a non‑null model",
                FilterReply.NEUTRAL, replyWithModel);
        assertEquals("AllowAllModelFilter should return NEUTRAL for a null model",
                FilterReply.NEUTRAL, replyWithNull);
    }
}
