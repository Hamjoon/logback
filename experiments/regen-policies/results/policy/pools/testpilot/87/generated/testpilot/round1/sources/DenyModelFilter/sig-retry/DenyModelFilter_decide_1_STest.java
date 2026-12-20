package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DenyModelFilter#decide(Model)}.
 * The filter is expected to always return {@link FilterReply#DENY},
 * irrespective of the supplied {@link Model} instance (including {@code null}).
 */
public class DenyModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create a filter instance (the constructor requires the model class)
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);
        // Act again: invoke the method with a null model to ensure robustness
        FilterReply replyWithNull = filter.decide(null);

        // Assert: both calls must return DENY
        assertEquals("DenyModelFilter should return DENY for a non‑null model",
                     FilterReply.DENY, replyWithModel);
        assertEquals("DenyModelFilter should return DENY for a null model",
                     FilterReply.DENY, replyWithNull);
    }
}
