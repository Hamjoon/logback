package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultProcessor_getPhaseTwoFilter_5_STest {

    @Test
    public void testGetPhaseTwoFilter() {
        // Arrange – create a DefaultProcessor with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(mockContext.getObject(BeanDescriptionCache.class)).thenReturn(mockCache);

        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(mockContext);

        // Act – obtain the phase‑two filter
        ModelFilter phaseTwoFilter = processor.getPhaseTwoFilter();

        // Assert – the filter must be non‑null
        assertNotNull("Phase‑two filter should not be null", phaseTwoFilter);

        // Prepare a model that represents a factory‑method handler (the type that
        // phase‑two processing is interested in)
        NamedComponentModel factoryModel = Mockito.mock(NamedComponentModel.class);
        Mockito.when(factoryModel.getModelClass()).thenReturn(ModelHandlerFactoryMethod.class);

        // Prepare a generic model that should be ignored by phase‑two processing
        NamedComponentModel genericModel = Mockito.mock(NamedComponentModel.class);
        Mockito.when(genericModel.getModelClass()).thenReturn(Model.class);

        // The filter should allow the factory‑method model (NEUTRAL) …
        FilterReply replyForFactory = phaseTwoFilter.decide(factoryModel);
        assertThat("Factory‑method model should be allowed (NEUTRAL)",
                replyForFactory, is(FilterReply.NEUTRAL));

        // … and deny any other model (DENY)
        FilterReply replyForGeneric = phaseTwoFilter.decide(genericModel);
        assertThat("Non‑factory‑method model should be denied (DENY)",
                replyForGeneric, is(FilterReply.DENY));
    }
}
