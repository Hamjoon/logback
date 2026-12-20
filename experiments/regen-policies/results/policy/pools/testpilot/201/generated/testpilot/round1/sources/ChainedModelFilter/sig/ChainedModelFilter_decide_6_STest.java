package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChainedModelFilter_decide_6_STest {

    @Test
    public void testDecide() {
        // Arrange: create a ChainedModelFilter with no child filters
        ChainedModelFilter chainedModelFilter = new ChainedModelFilter();

        // Use a simple mock Model (no behavior needed for this test)
        Model mockModel = org.mockito.Mockito.mock(Model.class);

        // Act: invoke decide on the empty chain
        FilterReply result = chainedModelFilter.decide(mockModel);

        // Assert: with no filters the default reply should be NEUTRAL
        assertEquals("When no filters are configured, decide() should return NEUTRAL",
                FilterReply.NEUTRAL, result);
    }
}
