package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#newInstance()}.
 */
public class ChainedModelFilter_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Obtain two instances via the static factory method.
        ChainedModelFilter filter1 = ChainedModelFilter.newInstance();
        ChainedModelFilter filter2 = ChainedModelFilter.newInstance();

        // Verify that the instances are not null.
        assertNotNull("first instance should not be null", filter1);
        assertNotNull("second instance should not be null", filter2);

        // Verify that both objects are of the expected type.
        assertTrue("instance should be of type ChainedModelFilter", filter1 instanceof ChainedModelFilter);
        assertTrue("instance should be of type ChainedModelFilter", filter2 instanceof ChainedModelFilter);

        // Verify that the factory creates a new object each time (no singleton behavior).
        assertNotSame("newInstance should return a new object each call", filter1, filter2);

        // Verify the default filtering behaviour (no filters added yet).
        Model mockModel = Mockito.mock(Model.class);
        FilterReply reply = filter1.decide(mockModel);
        assertEquals("Default reply should be NEUTRAL when no filters are configured",
                FilterReply.NEUTRAL, reply);
    }
}
