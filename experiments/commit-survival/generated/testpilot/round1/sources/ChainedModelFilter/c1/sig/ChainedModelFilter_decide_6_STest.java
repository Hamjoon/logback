package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#decide(Model)}.
 *
 * The contract of {@code ChainedModelFilter} (as defined by Logback) is that,
 * when no child filters are present, the {@code decide} method must return
 * {@link FilterReply#NEUTRAL}. This test verifies that behaviour.
 */
public class ChainedModelFilter_decide_6_STest {

    @Test
    public void testDecide() {
        // Arrange: create a fresh filter chain with no child filters
        ChainedModelFilter chainedFilter = new ChainedModelFilter();

        // Use a mock Model – its internal state is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        FilterReply result = chainedFilter.decide(mockModel);

        // Assert: with an empty chain the reply must be NEUTRAL
        assertEquals("When no filters are added, decide() should return NEUTRAL",
                     FilterReply.NEUTRAL, result);
    }
}
