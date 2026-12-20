package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ChainedModelFilter_allowAll_5_SBTest {

    @Test
    public void testAllowAll() {
        // instantiate the filter
        ChainedModelFilter filter = new ChainedModelFilter();

        // allowAll should return the same instance (fluent API)
        ChainedModelFilter returned = filter.allowAll();
        assertSame("allowAll() must return the same ChainedModelFilter instance", filter, returned);

        // any model should be accepted after allowAll()
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("After allowAll(), the filter must return ACCEPT for any model",
                FilterReply.ACCEPT, reply);
    }
}
