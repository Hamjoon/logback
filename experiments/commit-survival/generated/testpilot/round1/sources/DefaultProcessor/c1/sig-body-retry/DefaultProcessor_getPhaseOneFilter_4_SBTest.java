package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultProcessor#getPhaseOneFilter()}.
 */
public class DefaultProcessor_getPhaseOneFilter_4_SBTest {

    @Test
    public void testGetPhaseOneFilter() throws Exception {
        // Mock the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor under test using the mocked dependencies
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // By default the filter should be null (no phase‑one filter has been set)
        assertNull("Phase‑one filter should be null before any assignment", processor.getPhaseOneFilter());

        // Prepare a mock filter instance
        ChainedModelFilter mockFilter = Mockito.mock(ChainedModelFilter.class);

        // Use reflection to inject the mock into the private field 'phaseOneFilter'
        Field phaseOneFilterField = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        phaseOneFilterField.setAccessible(true);
        phaseOneFilterField.set(processor, mockFilter);

        // Verify that the getter returns the exact instance we injected
        assertSame("Getter should return the injected filter instance", mockFilter, processor.getPhaseOneFilter());
    }
}
