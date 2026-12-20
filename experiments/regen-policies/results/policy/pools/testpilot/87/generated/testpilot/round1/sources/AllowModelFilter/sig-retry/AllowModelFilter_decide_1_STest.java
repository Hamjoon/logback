package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AllowModelFilter#decide(Model)}.
 * The filter is expected to *allow* any model, i.e. it should never deny.
 * According to the implementation in Logback, an "allow" filter returns
 * {@link FilterReply#NEUTRAL} (meaning the event is passed on to the next
 * filter or appender without being denied).
 */
public class AllowModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create a mock Model instance and the filter under test.
        // The AllowModelFilter constructor requires the class of the model it
        // should allow. Passing Model.class makes the filter accept any Model.
        Model mockModel = Mockito.mock(Model.class);
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act: invoke the decide method.
        FilterReply reply = filter.decide(mockModel);

        // Assert: the filter should return NEUTRAL (i.e., it does not deny the model).
        assertEquals("AllowModelFilter should return NEUTRAL for any model",
                     FilterReply.NEUTRAL, reply);
    }
}
