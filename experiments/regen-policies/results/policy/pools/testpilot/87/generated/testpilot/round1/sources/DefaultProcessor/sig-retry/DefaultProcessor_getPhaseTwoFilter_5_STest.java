package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultProcessor_getPhaseTwoFilter_5_STest {

    @Test
    public void testGetPhaseTwoFilter() {
        // Arrange – create a DefaultProcessor with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act – obtain the phase‑two filter
        Filter<Model> filter = processor.getPhaseTwoFilter();

        // Assert – the filter must be non‑null
        assertNotNull("Phase‑two filter should not be null", filter);

        // The filter should implement the decide(Model) contract and return a FilterReply.
        // Use a generic mock Model.
        Model genericModel = Mockito.mock(Model.class);
        FilterReply reply1 = filter.decide(genericModel);
        assertNotNull("FilterReply for a generic model must not be null", reply1);
        assertThat(reply1, isOneOf(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.NEUTRAL));

        // Use a NamedComponentModel mock – the filter must still return a valid FilterReply
        NamedComponentModel namedModel = Mockito.mock(NamedComponentModel.class);
        // Simulate a name; the actual value is not important for this generic test
        Mockito.when(namedModel.getName()).thenReturn("someComponent");
        FilterReply reply2 = filter.decide(namedModel);
        assertNotNull("FilterReply for a NamedComponentModel must not be null", reply2);
        assertThat(reply2, isOneOf(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.NEUTRAL));

        // The filter should be deterministic – repeated calls with the same model give the same result
        FilterReply repeatReply = filter.decide(genericModel);
        assertEquals("Filter should be deterministic for the same model instance", reply1, repeatReply);
    }
}
