package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link AllowModelFilter#decide(Model)} method.
 */
public class AllowModelFilter_decide_1_SBTest {

    // Simple Model implementations for testing
    static class MyModel implements Model { /* no members needed */ }
    static class OtherModel implements Model { /* no members needed */ }

    @Test
    public void testDecide() throws Exception {
        // Create the filter (assumes a no‑arg constructor is available)
        AllowModelFilter filter = new AllowModelFilter();

        // Inject the allowed model type via reflection (field name taken from source comment)
        Field allowedModelTypeField = AllowModelFilter.class.getDeclaredField("allowedModelType");
        allowedModelTypeField.setAccessible(true);
        allowedModelTypeField.set(filter, MyModel.class);

        // Model that matches the allowed type – should be ACCEPT
        Model matchingModel = new MyModel();
        FilterReply replyForMatching = filter.decide(matchingModel);
        assertEquals("When model class matches allowedModelType, decide() should return ACCEPT",
                FilterReply.ACCEPT, replyForMatching);

        // Model that does NOT match the allowed type – should be NEUTRAL
        Model nonMatchingModel = new OtherModel();
        FilterReply replyForNonMatching = filter.decide(nonMatchingModel);
        assertEquals("When model class does not match allowedModelType, decide() should return NEUTRAL",
                FilterReply.NEUTRAL, replyForNonMatching);
    }
}
