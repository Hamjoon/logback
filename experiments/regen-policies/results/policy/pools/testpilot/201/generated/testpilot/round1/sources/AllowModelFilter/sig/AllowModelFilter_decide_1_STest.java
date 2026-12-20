package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 */
public class AllowModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a dummy model instance.
        AllowModelFilter filter = new AllowModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: invoke the method under test.
        FilterReply reply = filter.decide(dummyModel);

        // Assert: the filter should always allow the model (i.e., return ACCEPT).
        assertEquals("AllowModelFilter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }
}
