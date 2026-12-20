package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#deny(Class)}.
 */
public class ChainedModelFilter_deny_3_STest {

    // Simple concrete Model implementations for the test
    static class TestModel implements Model { }
    static class AnotherModel implements Model { }

    @Test
    public void testDeny() {
        // Create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // Verify that the method returns the same instance (fluent API)
        assertSame("deny should return the same filter instance for chaining",
                filter, filter.deny(TestModel.class));

        // Prepare mock model instances
        Model deniedInstance = Mockito.mock(TestModel.class);
        Model allowedInstance = Mockito.mock(AnotherModel.class);

        // The denied type must be filtered out
        FilterReply deniedReply = filter.decide(deniedInstance);
        assertEquals("Model of a denied type should be filtered with DENY",
                FilterReply.DENY, deniedReply);

        // A type that has not been denied should not be filtered out (NEUTRAL)
        FilterReply allowedReply = filter.decide(allowedInstance);
        assertEquals("Model of an allowed type should be filtered with NEUTRAL",
                FilterReply.NEUTRAL, allowedReply);
    }
}
