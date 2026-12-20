package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test that {@link DenyModelFilter} always returns {@link FilterReply#DENY}
 * regardless of the supplied model.
 */
public class DenyModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter with a target model class and a mock model
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        FilterReply result = filter.decide(mockModel);

        // Assert: the filter should always deny the model
        assertEquals(FilterReply.DENY, result);
    }
}
