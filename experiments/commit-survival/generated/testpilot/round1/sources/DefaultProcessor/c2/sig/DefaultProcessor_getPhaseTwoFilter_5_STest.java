package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
    public void testGetPhaseTwoFilter() {
        // Arrange – create a processor with a (mocked) context
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // Act – obtain the phase‑two filter
        DefaultProcessor.ChainedModelFilter filter = processor.getPhaseTwoFilter();
        assertNotNull("Phase‑two filter must not be null", filter);

        // Prepare model instances
        Model namedComponent = new NamedComponentModel();
        Model factoryMethod   = new ModelHandlerFactoryMethod();

        // Assert – filter decision for a NamedComponentModel should be NEUTRAL (i.e. allowed)
        FilterReply replyForNamed = filter.decide(namedComponent);
        assertEquals("NamedComponentModel should be allowed (NEUTRAL)",
                FilterReply.NEUTRAL, replyForNamed);

        // Assert – filter decision for a ModelHandlerFactoryMethod should be DENY (i.e. filtered out)
        FilterReply replyForFactory = filter.decide(factoryMethod);
        assertEquals("ModelHandlerFactoryMethod should be denied (DENY)",
                FilterReply.DENY, replyForFactory);
    }
}
