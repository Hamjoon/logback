package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DenyModelFilter#decide(Model)}.
 */
public class DenyModelFilter_decide_1_SBTest {

    // Simple concrete Model subclasses for testing
    public static class DummyModel extends Model { }
    public static class OtherModel extends Model { }

    @Test
    public void testDecide() {
        // Arrange: create filter that denies DummyModel instances
        DenyModelFilter filter = new DenyModelFilter(DummyModel.class);

        // Act & Assert: DummyModel should be denied
        FilterReply replyForDummy = filter.decide(new DummyModel());
        assertEquals("DummyModel should be denied", FilterReply.DENY, replyForDummy);

        // Act & Assert: OtherModel should be neutral
        FilterReply replyForOther = filter.decide(new OtherModel());
        assertEquals("OtherModel should be neutral", FilterReply.NEUTRAL, replyForOther);
    }
}
