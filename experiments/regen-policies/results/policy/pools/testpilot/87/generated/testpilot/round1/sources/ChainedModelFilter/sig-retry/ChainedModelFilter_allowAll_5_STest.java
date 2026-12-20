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
        // obtain the filter that should allow every model
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();
        assertNotNull("allowAll() must not return null", filter);

        // a dummy model – the actual content is irrelevant because the filter should always allow
        Model dummyModel = Mockito.mock(Model.class);

        // invoke the filter
        FilterReply reply = filter.decide(dummyModel);

        // the contract of allowAll() is to return a neutral (i.e., allow) reply for any model
        assertEquals("allowAll() should return FilterReply.NEUTRAL for any model",
                FilterReply.NEUTRAL, reply);
    }
}
