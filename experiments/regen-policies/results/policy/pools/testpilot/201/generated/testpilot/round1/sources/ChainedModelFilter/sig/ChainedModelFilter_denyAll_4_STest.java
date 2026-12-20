package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#denyAll()}.
 */
public class ChainedModelFilter_denyAll_4_STest {

    @Test
    public void testDenyAll() {
        // Create a filter that is configured to deny everything.
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();

        // A mock Model instance – the actual content is irrelevant because the filter should deny all.
        Model mockModel = Mockito.mock(Model.class);

        // The filter should return DENY for any model.
        FilterReply reply = filter.decide(mockModel);
        assertEquals("denyAll() should cause the filter to return DENY for any model",
                     FilterReply.DENY, reply);
    }
}
