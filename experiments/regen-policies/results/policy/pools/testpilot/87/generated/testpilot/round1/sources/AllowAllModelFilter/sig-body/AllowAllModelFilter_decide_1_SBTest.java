package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AllowAllModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the decide method
        FilterReply result = filter.decide(mockModel);

        // Assert: the filter should always return ACCEPT
        assertEquals("AllowAllModelFilter should always ACCEPT", FilterReply.ACCEPT, result);
    }
}
