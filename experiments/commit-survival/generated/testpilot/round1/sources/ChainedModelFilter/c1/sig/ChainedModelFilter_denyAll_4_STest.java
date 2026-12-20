package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ChainedModelFilter_denyAll_4_STest {

    @Test
    public void testDenyAll() {
        // Obtain a filter that should deny every model
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();
        assertNotNull("denyAll() should return a non‑null filter", filter);

        // Create a mock Model (the actual content is irrelevant)
        Model mockModel = Mockito.mock(Model.class);

        // The filter must reply DENY for any model
        FilterReply reply = filter.decide(mockModel);
        assertEquals("denyAll() filter must return FilterReply.DENY for any model",
                     FilterReply.DENY, reply);
    }
}
