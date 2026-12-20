package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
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
        SiftingAppenderBase<?> mockAppender = mock(SiftingAppenderBase.class);
        mic.pushObject(mockAppender);

        // a mock SiftModel – we only need it to be marked as skipped
        SiftModel mockSiftModel = mock(SiftModel.class);

        // spy the handler so we can stub the protected helper that counts nested appenders
        SiftModelHandler handler = Mockito.spy(new SiftModelHandler());

        // force the count to be exactly one (the happy‑path condition)
        doReturn(1L).when(handler).computeAppenderModelCount(mockSiftModel);

        // ----- act -------------------------------------------------------------

        handler.handle(mic, mockSiftModel);

        // ----- assert ----------------------------------------------------------

        // the model must have been marked as skipped
        verify(mockSiftModel, times(1)).markAsSkipped();

        // the SiftingAppenderBase must have received a factory
        verify(mockAppender, times(1)).setAppenderFactory(any());

        // no error should have been added – addError is protected in ModelHandlerBase,
        // we verify that the protected method was never invoked
        verify(handler, never()).addError(anyString());
    }
}
