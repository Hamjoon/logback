package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class SiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a SiftModel containing exactly one nested AppenderModel
        SiftModel siftModel = new SiftModel();
        AppenderModel appenderModel = new AppenderModel();
        // In the current Logback API the method is addChild, not addModel
        siftModel.addChild(appenderModel);

        // mock the ModelInterpretationContext to return a SiftingAppenderBase on peekObject()
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        SiftingAppenderBase siftingAppender = mock(SiftingAppenderBase.class);
        when(mic.peekObject()).thenReturn(siftingAppender);
        when(siftingAppender.getDiscriminatorKey()).thenReturn("myKey");

        // the handler under test – the constructor now expects a Context
        Context dummyContext = mock(Context.class);
        SiftModelHandler handler = new SiftModelHandler(dummyContext);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, siftModel);

        // ----- assert --------------------------------------------------------
        // verify that setAppenderFactory was called exactly once
        verify(siftingAppender, times(1)).setAppenderFactory(any());

        // capture the argument passed to setAppenderFactory
        ArgumentCaptor<AppenderFactory> captor = ArgumentCaptor.forClass(AppenderFactory.class);
        verify(siftingAppender).setAppenderFactory(captor.capture());
        Object factoryArg = captor.getValue();

        // the argument must be an instance of AppenderFactoryUsingSiftModel
        assertThat(factoryArg, instanceOf(AppenderFactoryUsingSiftModel.class));
        AppenderFactoryUsingSiftModel factory = (AppenderFactoryUsingSiftModel) factoryArg;

        // ----- verify internal state via reflection (no public getters) -----
        Field micField = AppenderFactoryUsingSiftModel.class
                .getDeclaredField("modelInterpretationContext");
        micField.setAccessible(true);
        assertSame(mic, micField.get(factory));

        Field siftModelField = AppenderFactoryUsingSiftModel.class
                .getDeclaredField("siftModel");
        siftModelField.setAccessible(true);
        assertSame(siftModel, siftModelField.get(factory));

        Field keyField = AppenderFactoryUsingSiftModel.class
                .getDeclaredField("discriminatorKey");
        keyField.setAccessible(true);
        assertEquals("myKey", keyField.get(factory));
    }
}
