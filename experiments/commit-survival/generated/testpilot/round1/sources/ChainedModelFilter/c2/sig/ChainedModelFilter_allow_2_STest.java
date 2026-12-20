package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChainedModelFilter_allow_2_STest {

    // Simple Model implementations for testing
    static class MyModel implements Model { /* no members needed */ }
    static class OtherModel implements Model { /* no members needed */ }

    @Test
    public void testAllow() {
        // Create a fresh filter instance
        ChainedModelFilter filter = new ChainedModelFilter();

        // The allow method should return the same instance (fluent API)
        ChainedModelFilter returned = filter.allow(MyModel.class);
        assertSame("allow should return the same filter instance for chaining", filter, returned);

        // Prepare model instances
        Model allowed = new MyModel();
        Model denied  = new OtherModel();

        // The allowed type must be accepted
        assertEquals("Allowed model type should be accepted",
                FilterReply.ACCEPT, filter.decide(allowed));

        // Any other type must be denied
        assertEquals("Non‑allowed model type should be denied",
                FilterReply.DENY, filter.decide(denied));
    }
}
