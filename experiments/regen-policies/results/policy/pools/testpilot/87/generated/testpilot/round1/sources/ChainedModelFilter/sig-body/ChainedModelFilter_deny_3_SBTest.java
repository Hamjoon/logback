package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilter_deny_3_SBTest {

    // Simple Model implementations for testing
    static class TestModel implements Model { }
    static class OtherModel implements Model { }

    @Test
    public void testDeny() {
        // Arrange: create a fresh filter chain and deny TestModel
        ChainedModelFilter filterChain = new ChainedModelFilter();
        filterChain.deny(TestModel.class);

        // Act: evaluate the filter chain for a denied and an allowed model
        FilterReply replyForDenied = filterChain.decide(new TestModel());
        FilterReply replyForAllowed = filterChain.decide(new OtherModel());

        // Assert: the denied type must yield DENY, everything else must be NEUTRAL
        assertEquals("Denied model should return FilterReply.DENY", FilterReply.DENY, replyForDenied);
        assertEquals("Non‑denied model should return FilterReply.NEUTRAL", FilterReply.NEUTRAL, replyForAllowed);
    }
}
