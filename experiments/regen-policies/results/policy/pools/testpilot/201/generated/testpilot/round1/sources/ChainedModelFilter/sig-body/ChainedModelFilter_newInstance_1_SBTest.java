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
public class ChainedModelFilter_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Obtain a new instance via the static factory method.
        ChainedModelFilter filter = ChainedModelFilter.newInstance();

        // The factory must never return {@code null}.
        assertNotNull("newInstance() returned null", filter);

        // The returned object must be of the expected type.
        assertTrue("newInstance() did not return a ChainedModelFilter",
                filter instanceof ChainedModelFilter);

        // Verify the default behaviour of a freshly created filter.
        // Most Logback filters default to NEUTRAL when no configuration is present.
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(dummyModel);
        assertEquals("A newly created ChainedModelFilter should return NEUTRAL by default",
                FilterReply.NEUTRAL, reply);
    }
}
