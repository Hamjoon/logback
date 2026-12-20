package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class SiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange -------------------------------------------------------
        // a SiftModel containing exactly one nested AppenderModel
        SiftModel siftModel = new SiftModel();
        AppenderModel appenderModel = new AppenderModel();
        // the Model API provides addModel / addChild – both delegate to the same list.
        // use reflection‑free call that exists in the current Logback version.
        siftModel.addModel(appenderModel);

        // mock the ModelInterpretationContext to return a SiftingAppenderBase on peekObject()
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        SiftingAppenderBase siftingAppender = mock(SiftingAppenderBase.class);
        when(mic.peekObject()).thenReturn(siftingAppender);
        when(siftingAppender.getDiscriminatorKey()).thenReturn("myKey");

        // the handler under test
        SiftModelHandler handler = new SiftModelHandler();
        // a dummy Context is required for the base class (addError etc.)
        Context dummyContext = mock(Context.class);
        handler.setContext(dummyContext);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, siftModel);

        // ----- assert --------------------------------------------------------
        // verify that setAppenderFactory was called exactly once
        verify(siftingAppender, times(1)).setAppenderFactory(any());

        // capture the argument passed to setAppenderFactory
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(siftingAppender).setAppenderFactory(captor.capture());
        Object factoryArg = captor.getValue();

        // the argument must be an instance of AppenderFactoryUsingSiftModel
        assertThat(factoryArg, instanceOf(AppenderFactoryUsingSiftModel.class));

        // also verify that the factory was constructed with the same MIC, model and key
        AppenderFactoryUsingSiftModel factory = (AppenderFactoryUsingSiftModel) factoryArg;
        assertSame(mic, factory.getModelInterpretationContext());
        assertSame(siftModel, factory.getSiftModel());
        assertEquals("myKey", factory.getDiscriminatorKey());
    }
}
