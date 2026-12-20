package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AllowAllModelFilter#decide(Model)}.
 */
public class AllowAllModelFilter_decide_1_STest {

    @Test
    public void testDecide() {
        // Arrange: create the filter and a mock Model instance
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        FilterReply result = filter.decide(mockModel);

        // Assert: the filter should allow all models, i.e., return NEUTRAL
        assertEquals(FilterReply.NEUTRAL, result);
    }
}
