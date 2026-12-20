package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ChainedModelFilter_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Obtain a new instance via the static factory method
        ChainedModelFilter filter = ChainedModelFilter.newInstance();

        // Basic sanity checks
        assertNotNull("newInstance() should not return null", filter);
        assertEquals("Returned object should be of type ChainedModelFilter",
                ChainedModelFilter.class, filter.getClass());

        // Create a mock Model – the filter should be able to handle any Model instance
        Model mockModel = Mockito.mock(Model.class);

        // Invoke the filter's decide method and verify the default reply
        FilterReply reply = filter.decide(mockModel);
        assertNotNull("decide() should not return null", reply);
        // By contract, a freshly created ChainedModelFilter returns NEUTRAL for any model
        assertThat("Default reply should be NEUTRAL", reply, Matchers.is(FilterReply.NEUTRAL));
    }
}
