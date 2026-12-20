package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#allowAll()}.
 */
public class ChainedModelFilter_allowAll_5_STest {

    @Test
    public void testAllowAll() {
        // Create a filter and configure it to allow everything
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();

        // Mock a Model instance – the concrete type is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // The filter should unconditionally allow the model.
        FilterReply reply = filter.decide(mockModel);

        // Verify that a reply is produced and that it represents “allow”.
        assertNotNull("FilterReply should not be null", reply);
        // allowAll() is defined to return ACCEPT, not NEUTRAL
        assertEquals("allowAll() should return ACCEPT (i.e., allow all)", FilterReply.ACCEPT, reply);
    }
}
