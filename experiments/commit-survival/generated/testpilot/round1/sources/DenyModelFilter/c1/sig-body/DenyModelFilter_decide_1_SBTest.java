package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link DenyModelFilter#decide(Model)}.
 */
public class DenyModelFilter_decide_1_SBTest {

    // Simple concrete Model implementations for testing
    public static class DummyModel implements Model { }
    public static class OtherModel implements Model { }

    @Test
    public void testDecide() throws Exception {
        // Arrange: create filter and set the denied model type to DummyModel
        DenyModelFilter filter = new DenyModelFilter();

        // The field name in DenyModelFilter is assumed to be "deniedModelType".
        // Use reflection to set it, making the test independent of the actual API.
        Field deniedModelTypeField = DenyModelFilter.class.getDeclaredField("deniedModelType");
        deniedModelTypeField.setAccessible(true);
        deniedModelTypeField.set(filter, DummyModel.class);

        // Create model instances
        Model dummy = new DummyModel();
        Model other = new OtherModel();

        // Act & Assert: DummyModel should be denied
        FilterReply replyForDummy = filter.decide(dummy);
        assertEquals("DummyModel should be denied", FilterReply.DENY, replyForDummy);

        // Act & Assert: OtherModel should be neutral
        FilterReply replyForOther = filter.decide(other);
        assertEquals("OtherModel should be neutral", FilterReply.NEUTRAL, replyForOther);
    }
}
