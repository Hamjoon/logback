package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ChainedModelFilter#allowAll()}.
 */
public class ChainedModelFilter_allowAll_5_STest {

    @Test
    public void testAllowAll() {
        // Arrange: create a dummy model instance
        Model dummyModel = Mockito.mock(Model.class);

        // Act: obtain the filter that should allow everything.
        // allowAll() is an instance method, so we need an instance first.
        ChainedModelFilter filter = new ChainedModelFilter().allowAll();

        // Assert: the filter is not null
        assertNotNull("allowAll() must not return null", filter);

        // Assert: the filter always returns NEUTRAL (i.e., allow) regardless of the model
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("allowAll() filter should return NEUTRAL for any model",
                FilterReply.NEUTRAL, reply);
    }
}
