package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the {@code getPhaseTwoFilter()} method of {@link DefaultProcessor}.
 * The phase‑two filter is expected to:
 * <ul>
 *   <li>allow (i.e. return {@link FilterReply#NEUTRAL}) {@link NamedComponentModel} instances, and</li>
 *   <li>reject (i.e. return {@link FilterReply#DENY}) {@link ModelHandlerFactoryMethod} instances.</li>
 * </ul>
 */
public class DefaultProcessor_getPhaseTwoFilter_5_STest {

    @Test
    public void testGetPhaseTwoFilter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a processor with mocked dependencies
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // -----------------------------------------------------------------
        // Act – obtain the phase‑two filter
        // -----------------------------------------------------------------
        Object filter = processor.getPhaseTwoFilter();
        assertNotNull("Phase‑two filter must not be null", filter);

        // -----------------------------------------------------------------
        // Prepare model instances
        // -----------------------------------------------------------------
        Model namedComponent = new NamedComponentModel();                     // concrete
        Model factoryMethod   = Mockito.mock(ModelHandlerFactoryMethod.class); // abstract → mock

        // -----------------------------------------------------------------
        // Use reflection to invoke the decide(Model) method (the concrete type
        // of the filter is an inner class that is not publicly visible)
        // -----------------------------------------------------------------
        Method decide = filter.getClass().getMethod("decide", Model.class);

        // Assert – filter decision for a NamedComponentModel should be NEUTRAL
        FilterReply replyForNamed = (FilterReply) decide.invoke(filter, namedComponent);
        assertEquals("NamedComponentModel should be allowed (NEUTRAL)",
                FilterReply.NEUTRAL, replyForNamed);

        // Assert – filter decision for a ModelHandlerFactoryMethod should be DENY
        FilterReply replyForFactory = (FilterReply) decide.invoke(filter, factoryMethod);
        assertEquals("ModelHandlerFactoryMethod should be denied (DENY)",
                FilterReply.DENY, replyForFactory);
    }
}
