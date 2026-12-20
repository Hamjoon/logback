package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultProcessor#getPhaseTwoFilter()}.
 */
public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() {
        // Arrange – create the minimal collaborators required by the DefaultProcessor ctor
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);

        // Act – instantiate the processor and retrieve the phase‑two filter
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockCache, mockFactory);
        Object filterFirstCall = processor.getPhaseTwoFilter();
        Object filterSecondCall = processor.getPhaseTwoFilter();

        // Assert – the filter should be non‑null, of the expected inner type, and the same instance on repeated calls
        assertNotNull("Phase‑two filter must not be null", filterFirstCall);
        assertTrue("Returned object should be an instance of DefaultProcessor.ChainedModelFilter",
                filterFirstCall instanceof DefaultProcessor.ChainedModelFilter);
        assertSame("Subsequent calls must return the same filter instance",
                filterFirstCall, filterSecondCall);
    }
}
