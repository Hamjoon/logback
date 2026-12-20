package ch.qos.logback.core.model.processor;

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
        // obtain two instances via the static factory method
        ChainedModelFilter filter1 = ChainedModelFilter.newInstance();
        ChainedModelFilter filter2 = ChainedModelFilter.newInstance();

        // basic sanity checks
        assertNotNull("newInstance() must not return null", filter1);
        assertNotNull("newInstance() must not return null on second call", filter2);
        assertNotSame("Each call to newInstance() should return a distinct object", filter1, filter2);
        assertEquals("Returned object must be of type ChainedModelFilter",
                ChainedModelFilter.class, filter1.getClass());

        // verify default behaviour – an empty chain should return NEUTRAL for any model
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = filter1.decide(dummyModel);
        assertNotNull("decide() must not return null", reply);
        assertThat("Default ChainedModelFilter should return NEUTRAL", reply,
                Matchers.is(FilterReply.NEUTRAL));
    }
}
