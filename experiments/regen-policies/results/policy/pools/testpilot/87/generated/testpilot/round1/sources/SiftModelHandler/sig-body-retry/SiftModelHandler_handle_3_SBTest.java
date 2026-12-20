package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange -------------------------------------------------------
        // handler under test (constructor now requires a Context)
        Context context = Mockito.mock(Context.class);
        SiftModelHandler handler = new SiftModelHandler(context);

        // a <sift> model containing exactly one nested <appender>
        SiftModel siftModel = new SiftModel();
        AppenderModel appenderModel = new AppenderModel();
        // the correct way to add a nested appender to a SiftModel
        siftModel.addAppenderModel(appenderModel);

        // mock interpretation context that will return a SiftingAppenderBase
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        @SuppressWarnings("rawtypes")
        SiftingAppenderBase sa = Mockito.mock(SiftingAppenderBase.class);
        Mockito.when(mic.peekObject()).thenReturn(sa);
        Mockito.when(sa.getDiscriminatorKey()).thenReturn("testKey");

        // ----- act -----------------------------------------------------------
        handler.handle(mic, siftModel);

        // ----- assert --------------------------------------------------------
        // verify that the SiftingAppenderBase received an AppenderFactoryUsingSiftModel
        Mockito.verify(sa, Mockito.times(1)).setAppenderFactory(
                Mockito.argThat(factory ->
                        factory != null &&
                        factory.getClass().getSimpleName().equals("AppenderFactoryUsingSiftModel")
                )
        );
    }
}
