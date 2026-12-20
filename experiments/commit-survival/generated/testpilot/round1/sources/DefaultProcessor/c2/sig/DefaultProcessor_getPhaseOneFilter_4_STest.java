package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultProcessor#getPhaseOneFilter()}.
 */
public class DefaultProcessor_getPhaseOneFilter_4_STest {

    @Test
    public void testGetPhaseOneFilter() {
        // Arrange – create a processor with the minimal required collaborators.
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(Mockito.mock(Context.class));
        processor.setBeanDescriptionCache(Mockito.mock(BeanDescriptionCache.class));

        // Act – obtain the phase‑one filter.
        Object filterObj = processor.getPhaseOneFilter();

        // Assert – the filter must be non‑null and of the expected type.
        assertNotNull("Phase‑one filter should not be null", filterObj);
        assertTrue("Phase‑one filter should be a ChainedModelFilter",
                filterObj instanceof ChainedModelFilter);

        ChainedModelFilter filter = (ChainedModelFilter) filterObj;

        // The filter should be callable and return a valid FilterReply for any Model.
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = filter.decide(dummyModel);
        assertNotNull("FilterReply should not be null", reply);
        assertThat("FilterReply should be one of the enum constants",
                reply, isOneOf(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.NEUTRAL));
    }
}
