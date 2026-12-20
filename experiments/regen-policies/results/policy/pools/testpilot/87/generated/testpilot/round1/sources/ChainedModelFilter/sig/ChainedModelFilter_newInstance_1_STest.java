package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#newInstance()}.
 */
public class ChainedModelFilter_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Obtain a new instance via the static factory method
        ChainedModelFilter filter = ChainedModelFilter.newInstance();

        // Basic sanity checks
        assertNotNull("newInstance() should not return null", filter);
        assertTrue("Returned object should be an instance of ChainedModelFilter",
                filter instanceof ChainedModelFilter);

        // Verify that the freshly created filter behaves neutrally for an arbitrary Model
        Model mockModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(mockModel);
        assertThat("A newly created ChainedModelFilter should return NEUTRAL for any Model",
                reply, Matchers.is(FilterReply.NEUTRAL));

        // Ensure that subsequent calls produce distinct instances (no singleton behavior)
        ChainedModelFilter anotherFilter = ChainedModelFilter.newInstance();
        assertNotSame("Each call to newInstance() should produce a distinct object",
                filter, anotherFilter);
    }
}
