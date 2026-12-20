package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#denyAll()}.
 */
public class ChainedModelFilter_denyAll_4_SBTest {

    @Test
    public void testDenyAll() {
        // Arrange: create a fresh filter chain and a dummy model
        ChainedModelFilter filterChain = new ChainedModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: add a DenyAllModelFilter to the chain
        filterChain.denyAll();

        // Assert: the chain should now deny any model it evaluates
        FilterReply reply = filterChain.decide(dummyModel);
        assertEquals("denyAll() should cause the chain to return DENY for any model",
                     FilterReply.DENY, reply);
    }
}
