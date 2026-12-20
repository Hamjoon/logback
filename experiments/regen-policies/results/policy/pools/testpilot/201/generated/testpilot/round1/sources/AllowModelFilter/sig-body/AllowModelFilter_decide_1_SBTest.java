package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 */
public class AllowModelFilter_decide_1_SBTest {

    // Simple Model implementations for testing
    static class ModelA implements Model { /* no members needed */ }
    static class ModelB implements Model { /* no members needed */ }

    @Test
    public void testDecide() throws Exception {
        // Create the filter instance
        AllowModelFilter filter = new AllowModelFilter();

        // Inject the allowed model type (ModelA) via reflection
        Field allowedModelTypeField = AllowModelFilter.class.getDeclaredField("allowedModelType");
        allowedModelTypeField.setAccessible(true);
        allowedModelTypeField.set(filter, ModelA.class);

        // Model whose class matches the allowed type → should be ACCEPT
        Model matchingModel = new ModelA();
        FilterReply replyForMatching = filter.decide(matchingModel);
        assertThat("When model class matches allowedModelType, decide() should return ACCEPT",
                replyForMatching, Matchers.is(FilterReply.ACCEPT));

        // Model whose class does NOT match the allowed type → should be NEUTRAL
        Model nonMatchingModel = new ModelB();
        FilterReply replyForNonMatching = filter.decide(nonMatchingModel);
        assertThat("When model class does not match allowedModelType, decide() should return NEUTRAL",
                replyForNonMatching, Matchers.is(FilterReply.NEUTRAL));
    }
}
