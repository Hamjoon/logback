package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_getPhaseOneFilter_4_STest {

    @Test
    public void testGetPhaseOneFilter() {
        // arrange – create a DefaultProcessor with mocked Context and ModelInterpretationContext
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(contextMock, micMock);

        // act – obtain the phase‑one filter
        ChainedModelFilter filter = processor.getPhaseOneFilter();

        // assert – the filter must be non‑null and of the expected type
        assertNotNull("Phase‑one filter should not be null", filter);
        assertTrue("Phase‑one filter should be a ChainedModelFilter",
                filter instanceof ChainedModelFilter);

        // create model instances that the filter is expected to handle
        NamedComponentModel namedComponentModel = new NamedComponentModel();
        // a generic model (simulating a factory‑method model) – we use a mock because
        // ModelHandlerFactoryMethod is abstract and not a direct subclass of Model
        Model genericModel = Mockito.mock(Model.class);

        // The default phase‑one filter should *allow* ordinary models
        FilterReply replyForNamed = filter.decide(namedComponentModel);
        assertEquals("NamedComponentModel should be accepted (NEUTRAL) by phase‑one filter",
                FilterReply.NEUTRAL, replyForNamed);

        // …but it should *reject* other models (factory‑method models are processed in phase two)
        FilterReply replyForGeneric = filter.decide(genericModel);
        assertEquals("Generic Model (representing a factory‑method) should be denied by phase‑one filter",
                FilterReply.DENY, replyForGeneric);
    }
}
