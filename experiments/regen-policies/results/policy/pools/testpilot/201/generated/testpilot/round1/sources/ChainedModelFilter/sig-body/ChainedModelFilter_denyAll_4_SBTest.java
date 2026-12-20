package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ChainedModelFilter_denyAll_4_SBTest {

    @Test
    public void testDenyAll() {
        // Arrange: create a fresh filter and a dummy model
        ChainedModelFilter filter = new ChainedModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: add the deny‑all filter
        ChainedModelFilter returned = filter.denyAll();

        // Assert: the method returns the same instance (fluent API)
        assertSame("denyAll() should return the same ChainedModelFilter instance", filter, returned);

        // Act: evaluate a model
        FilterReply reply = filter.decide(dummyModel);

        // Assert: the reply must be DENY because a DenyAllModelFilter was added
        assertEquals("After denyAll() the filter should always deny the model",
                FilterReply.DENY, reply);
    }
}
