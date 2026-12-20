package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AllowAllModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke decide with a non‑null model
        FilterReply replyWithModel = filter.decide(mockModel);

        // Assert: the filter must always return ACCEPT
        assertEquals(FilterReply.ACCEPT, replyWithModel);

        // Act: invoke decide with a null model (the implementation does not check for null)
        FilterReply replyWithNull = filter.decide(null);

        // Assert: still must return ACCEPT
        assertEquals(FilterReply.ACCEPT, replyWithNull);
    }
}
