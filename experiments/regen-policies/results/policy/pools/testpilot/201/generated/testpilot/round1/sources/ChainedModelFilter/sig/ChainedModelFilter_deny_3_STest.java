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

    // Simple Model implementations used only for the test
    public static class DeniedModel implements Model {}
    public static class AllowedModel implements Model {}

    @Test
    public void testDeny() {
        // Create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // Verify that the fluent API returns the same instance
        ChainedModelFilter returned = filter.deny(DeniedModel.class);
        assertSame("deny() should return the same filter instance for chaining", filter, returned);

        // Prepare mock model instances
        Model deniedInstance = Mockito.mock(DeniedModel.class);
        Model allowedInstance = Mockito.mock(AllowedModel.class);

        // The denied type must be filtered out (DENY)
        assertEquals("Instances of the denied type should be rejected",
                FilterReply.DENY, filter.decide(deniedInstance));

        // All other types should be left untouched (NEUTRAL)
        assertEquals("Instances of other types should be neutral",
                FilterReply.NEUTRAL, filter.decide(allowedInstance));
    }
}
