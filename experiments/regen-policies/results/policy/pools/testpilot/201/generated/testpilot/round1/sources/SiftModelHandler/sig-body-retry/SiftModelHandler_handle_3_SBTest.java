package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link SiftModelHandler#handle(ModelInterpretationContext, Model)} method.
 * The test verifies the successful path where exactly one nested {@code <appender>}
 * element is present. It checks that the model is marked as skipped, that the
 * {@code SiftingAppenderBase} receives an {@code AppenderFactoryUsingSiftModel}
 * instance via {@code setAppenderFactory}, and that no error is recorded.
 */
public class SiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- arrange ---------------------------------------------------------

        // a minimal Context required by ModelInterpretationContext
        Context context = new ContextBase();

        // the interpretation context – we push a mock SiftingAppenderBase onto its stack
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        @SuppressWarnings("unchecked")
        SiftingAppenderBase<Object> mockAppender = mock(SiftingAppenderBase.class);
        mic.pushObject(mockAppender);

        // a real SiftModel containing exactly one nested <appender> element
        SiftModel siftModel = new SiftModel();
        AppenderModel nestedAppender = mock(AppenderModel.class);
        // the model hierarchy used by SiftModelHandler to count nested appenders
        siftModel.addChild(nestedAppender);

        // spy the handler so we can verify that no protected error method is called
        SiftModelHandler handler = Mockito.spy(new SiftModelHandler(context));

        // ----- act -------------------------------------------------------------

        handler.handle(mic, siftModel);

        // ----- assert ----------------------------------------------------------

        // the model must have been marked as skipped
        assertTrue("SiftModel should be marked as skipped", siftModel.isSkipped());

        // the SiftingAppenderBase must have received a factory
        verify(mockAppender, times(1)).setAppenderFactory(any());

        // no error should have been added – addError is protected in ModelHandlerBase,
        // we verify that the protected method was never invoked
        verify(handler, never()).addError(anyString());
    }
}
