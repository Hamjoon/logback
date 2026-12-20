package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 */
public class AllowModelFilter_decide_1_SBTest {

    // Simple Model implementations for testing
    static class MyModel implements Model { /* no members needed */ }
    static class OtherModel implements Model { /* no members needed */ }

    @Test
    public void testDecide() throws Exception {
        // Create the filter instance
        AllowModelFilter filter = new AllowModelFilter();

        // Inject the allowed model type (MyModel) via reflection
        Field allowedTypeField = AllowModelFilter.class.getDeclaredField("allowedModelType");
        allowedTypeField.setAccessible(true);
        allowedTypeField.set(filter, MyModel.class);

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
