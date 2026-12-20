package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DenyModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter with the Model class and a mock model instance
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);
        // Assert: the filter should always deny
        assertEquals(FilterReply.DENY, replyWithModel);

        // Act: invoke decide with a null model (if the implementation tolerates null)
        FilterReply replyWithNull = filter.decide(null);
        // Assert: the result should still be DENY
        assertEquals(FilterReply.DENY, replyWithNull);
    }
}
