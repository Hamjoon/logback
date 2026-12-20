package ch.qos.logback.core.model.processor;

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
        // Obtain the filter that should deny every model.
        // denyAll() is an instance method, so we first create a filter instance
        // and then invoke the method on that instance.
        ChainedModelFilter filter = new ChainedModelFilter().denyAll();
        assertNotNull("denyAll() must not return null", filter);

        // Create a dummy model (the actual content is irrelevant).
        Model dummyModel = Mockito.mock(Model.class);

        // The filter must return DENY for any model.
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("denyAll() filter should always return DENY",
                FilterReply.DENY, reply);
    }
}
