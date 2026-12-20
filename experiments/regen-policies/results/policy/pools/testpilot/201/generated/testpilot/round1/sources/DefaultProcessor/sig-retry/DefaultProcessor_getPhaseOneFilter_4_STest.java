package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefaultProcessor_getPhaseOneFilter_4_STest {

    @Test
    public void testGetPhaseOneFilter() throws Exception {
        // Arrange – create mocks for the constructor arguments required by DefaultProcessor
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Instantiate DefaultProcessor with the mocked dependencies
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Act – obtain the phase‑one filter
        Object filter = processor.getPhaseOneFilter();

        // Assert – the filter must be non‑null
        assertNotNull("Phase‑one filter should not be null", filter);

        // Verify that the filter has a decide(Model) method
        Method decideMethod = filter.getClass().getMethod("decide", Model.class);
        assertNotNull("Filter must have a decide(Model) method", decideMethod);

        // Use a mock Model – the actual content is irrelevant for the default behaviour
        Model mockModel = Mockito.mock(Model.class);

        // Invoke decide and verify the reply
        Object replyObj = decideMethod.invoke(filter, mockModel);
        assertTrue("decide should return a FilterReply", replyObj instanceof FilterReply);
        FilterReply reply = (FilterReply) replyObj;
        assertEquals("Default phase‑one filter should return NEUTRAL",
                     FilterReply.NEUTRAL, reply);
    }
}
