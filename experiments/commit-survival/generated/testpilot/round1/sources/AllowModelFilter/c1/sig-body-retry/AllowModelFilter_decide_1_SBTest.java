package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 */
public class AllowModelFilter_decide_1_SBTest {

    // Simple concrete Model implementations for testing
    static class MyModel extends Model { /* no members needed */ }

    static class OtherModel extends Model { /* no members needed */ }

    @Test
    public void testDecide() {
        // Create the filter instance, allowing only MyModel
        AllowModelFilter filter = new AllowModelFilter(MyModel.class);

        // Prepare model instances
        Model matchingModel = new MyModel();
        Model nonMatchingModel = new OtherModel();

        // Verify that a matching model is ACCEPTed
        assertEquals("Model of allowed type should be ACCEPTed",
                FilterReply.ACCEPT, filter.decide(matchingModel));

        // Verify that a non‑matching model is NEUTRAL
        assertEquals("Model of disallowed type should be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(nonMatchingModel));
    }
}
