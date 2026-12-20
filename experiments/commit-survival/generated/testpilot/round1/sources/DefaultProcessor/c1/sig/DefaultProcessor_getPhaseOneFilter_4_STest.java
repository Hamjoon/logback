package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultProcessor_getPhaseOneFilter_4_STest {

    @Test
    public void testGetPhaseOneFilter() {
        // arrange – create a DefaultProcessor and give it a (mocked) Context
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(Mockito.mock(Context.class));

        // act – obtain the phase‑one filter
        ChainedModelFilter filter = processor.getPhaseOneFilter();

        // assert – the filter must be non‑null and of the expected type
        assertNotNull("Phase‑one filter should not be null", filter);
        assertTrue("Phase‑one filter should be a ChainedModelFilter",
                filter instanceof ChainedModelFilter);

        // create model instances that the filter is expected to handle
        NamedComponentModel namedComponentModel = new NamedComponentModel();
        ModelHandlerFactoryMethod factoryMethodModel = new ModelHandlerFactoryMethod();

        // The default phase‑one filter should *allow* ordinary models
        FilterReply replyForNamed = filter.decide(namedComponentModel);
        assertEquals("NamedComponentModel should be accepted (NEUTRAL) by phase‑one filter",
                FilterReply.NEUTRAL, replyForNamed);

        // …but it should *reject* factory‑method models (they are processed in phase two)
        FilterReply replyForFactory = filter.decide(factoryMethodModel);
        assertEquals("ModelHandlerFactoryMethod should be denied by phase‑one filter",
                FilterReply.DENY, replyForFactory);
    }
}
