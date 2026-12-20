package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link AllowModelFilter#decide(Model)} method.
 */
public class AllowModelFilter_decide_1_SBTest {

    // Simple concrete Model subclasses for testing
    static class MyModel extends Model {
        // No additional behaviour required for the test
    }

    static class OtherModel extends Model {
        // No additional behaviour required for the test
    }

    @Test
    public void testDecide() {
        // Create the filter, specifying the allowed model type via the constructor
        AllowModelFilter filter = new AllowModelFilter(MyModel.class);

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
