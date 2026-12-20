package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ChainedModelFilter_denyAll_4_SBTest {

    @Test
    public void testDenyAll() {
        // Arrange: create a fresh filter chain
        ChainedModelFilter filter = new ChainedModelFilter();

        // Act: add a DenyAllModelFilter via the denyAll() method
        ChainedModelFilter returned = filter.denyAll();

        // Assert: the method should return the same instance (fluent API)
        assertSame("denyAll() should return the same ChainedModelFilter instance", filter, returned);

        // Arrange: a dummy model (its content is irrelevant because DenyAllModelFilter always denies)
        Model dummyModel = Mockito.mock(Model.class);

        // Act: decide on the dummy model
        FilterReply reply = filter.decide(dummyModel);

        // Assert: the reply must be DENY
        assertEquals("After denyAll(), the filter chain should deny any model", FilterReply.DENY, reply);
    }
}
