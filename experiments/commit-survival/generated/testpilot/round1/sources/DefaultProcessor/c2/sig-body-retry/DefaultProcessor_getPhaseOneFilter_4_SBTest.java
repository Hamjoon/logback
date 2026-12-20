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
        // Arrange: create a DefaultProcessor instance with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Create a mock ChainedModelFilter
        ChainedModelFilter mockFilter = Mockito.mock(ChainedModelFilter.class);

        // Use reflection to inject the mock into the private field 'phaseOneFilter'
        Field phaseOneFilterField = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        phaseOneFilterField.setAccessible(true);
        phaseOneFilterField.set(processor, mockFilter);

        // Act: retrieve the filter via the public getter
        ChainedModelFilter returnedFilter = processor.getPhaseOneFilter();

        // Assert: the returned filter is the same instance we injected
        assertSame("The getter should return the exact instance stored in the field",
                mockFilter, returnedFilter);
    }
}
