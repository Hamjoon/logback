package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilter_deny_3_STest {

    // Simple concrete Model subclasses for testing
    public static class DummyModel extends Model {
        // No additional behaviour required for the test
    }

    public static class OtherModel extends Model {
        // No additional behaviour required for the test
    }

    @Test
    public void testDeny() {
        // Arrange: create a fresh filter instance
        ChainedModelFilter filter = new ChainedModelFilter();

        // Act: deny the DummyModel type and capture the returned filter for fluency check
        ChainedModelFilter returned = filter.deny(DummyModel.class);

        // Assert: the deny method returns the same filter instance (fluent API)
        assertSame("deny should return the same filter instance for chaining", filter, returned);

        // Assert: an instance of the denied type is rejected (DENY)
        FilterReply dummyReply = filter.decide(new DummyModel());
        assertEquals("Instances of the denied type must be denied", FilterReply.DENY, dummyReply);

        // Assert: an instance of a non‑denied type is not denied (should be NEUTRAL)
        FilterReply otherReply = filter.decide(new OtherModel());
        assertEquals("Instances of other types should not be denied", FilterReply.NEUTRAL, otherReply);
    }
}
