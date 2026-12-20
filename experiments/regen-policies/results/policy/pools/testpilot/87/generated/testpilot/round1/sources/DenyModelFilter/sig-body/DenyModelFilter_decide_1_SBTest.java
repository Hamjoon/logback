package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DenyModelFilter#decide(Model)}.
 */
public class DenyModelFilter_decide_1_SBTest {

    // Simple Model implementations for testing
    public static class ModelA implements Model { }
    public static class ModelB implements Model { }

    @Test
    public void testDecide() throws Exception {
        // Create the filter instance
        DenyModelFilter filter = new DenyModelFilter();

        // Use reflection to set the private 'deniedModelType' field to ModelA.class
        Field deniedModelTypeField = DenyModelFilter.class.getDeclaredField("deniedModelType");
        deniedModelTypeField.setAccessible(true);
        deniedModelTypeField.set(filter, ModelA.class);

        // Prepare model instances
        Model modelA = new ModelA(); // should be denied
        Model modelB = new ModelB(); // should be neutral

        // Verify that a model of the denied type yields FilterReply.DENY
        FilterReply replyA = filter.decide(modelA);
        assertEquals("ModelA should be denied", FilterReply.DENY, replyA);

        // Verify that a model of a different type yields FilterReply.NEUTRAL
        FilterReply replyB = filter.decide(modelB);
        assertEquals("ModelB should be neutral", FilterReply.NEUTRAL, replyB);
    }
}
