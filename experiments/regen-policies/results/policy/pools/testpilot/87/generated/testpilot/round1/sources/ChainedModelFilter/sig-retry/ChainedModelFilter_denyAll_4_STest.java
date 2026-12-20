package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ChainedModelFilter_denyAll_4_STest {

    @Test
    public void testDenyAll() {
        // Obtain the filter that should deny every model.
        // Since denyAll() is an instance method, we first create a filter instance
        // and then invoke denyAll() on it.
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();

        // Create a mock Model instance
        Model mockModel = Mockito.mock(Model.class);

        // Verify that the filter denies the mock model
        FilterReply reply = filter.decide(mockModel);
        assertEquals(FilterReply.DENY, reply);

        // Verify that subsequent calls also deny (idempotent behavior)
        FilterReply secondReply = filter.decide(Mockito.mock(Model.class));
        assertEquals(FilterReply.DENY, secondReply);
    }
}
