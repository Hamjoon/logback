package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class DenyModelFilter_decide_1_SBTest {

    // Simple concrete Model subclasses for testing
    static class MyModel extends Model {
        // No additional behaviour needed for this test
    }

    static class OtherModel extends Model {
        // No additional behaviour needed for this test
    }

    @Test
    public void testDecide() {
        // Arrange: create the filter with the denied model type via constructor
        DenyModelFilter filter = new DenyModelFilter(MyModel.class);

        // Act & Assert: model of the denied type should be denied
        Model deniedInstance = new MyModel();
        assertEquals("Model of denied type must be DENY",
                FilterReply.DENY, filter.decide(deniedInstance));

        // Act & Assert: model of a different type should be neutral
        Model neutralInstance = new OtherModel();
        assertEquals("Model of other type must be NEUTRAL",
                FilterReply.NEUTRAL, filter.decide(neutralInstance));
    }
}
