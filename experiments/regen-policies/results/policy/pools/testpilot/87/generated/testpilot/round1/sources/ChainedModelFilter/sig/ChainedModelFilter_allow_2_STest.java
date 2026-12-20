package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChainedModelFilter_allow_2_STest {

    // Simple Model implementations for testing
    static class DummyModelA implements Model {}
    static class DummyModelB implements Model {}

    @Test
    public void testAllow() {
        // Create a fresh filter and add an allowed type
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.allow(DummyModelA.class);

        // The allow method should return the same instance (fluent API)
        assertSame("allow should return the same ChainedModelFilter instance", filter, returned);

        // Prepare model instances
        Model allowed = new DummyModelA();
        Model notAllowed = new DummyModelB();

        // The allowed type must be accepted
        assertEquals("Allowed model type should be accepted",
                FilterReply.ACCEPT, filter.decide(allowed));

        // Any other type should be neutral (i.e., not explicitly accepted or denied)
        assertEquals("Non‑allowed model type should be neutral",
                FilterReply.NEUTRAL, filter.decide(notAllowed));
    }
}
