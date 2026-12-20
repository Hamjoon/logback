package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class SiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Arrange – create a real SiftModel with exactly one nested AppenderModel
        // -----------------------------------------------------------------
        SiftModel siftModel = new SiftModel();
        AppenderModel appenderModel = new AppenderModel();
        siftModel.addChild(appenderModel);   // one nested appender → count = 1

        // -----------------------------------------------------------------
        // Arrange – mock the ModelInterpretationContext to return a mock
        //           SiftingAppenderBase when peekObject() is called
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        SiftingAppenderBase<?> mockSiftingAppender = mock(SiftingAppenderBase.class);
        when(mic.peekObject()).thenReturn(mockSiftingAppender);

        // -----------------------------------------------------------------
        // Arrange – spy on the handler so we can verify that no error was
        //           added and that the protected addError(String) method was
        //           never invoked.
        // -----------------------------------------------------------------
        SiftModelHandler handler = spy(new SiftModelHandler());

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        handler.handle(mic, siftModel);

        // -----------------------------------------------------------------
        // Assert – the SiftingAppenderBase should have received a call to
        //          setAppenderFactory with an instance of
        //          AppenderFactoryUsingSiftModel
        // -----------------------------------------------------------------
        ArgumentCaptor<Object> factoryCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockSiftingAppender, times(1)).setAppenderFactory(factoryCaptor.capture());

        Object capturedFactory = factoryCaptor.getValue();
        assertThat(capturedFactory, instanceOf(AppenderFactoryUsingSiftModel.class));

        // -----------------------------------------------------------------
        // Assert – no error should have been recorded via addError(...)
        // -----------------------------------------------------------------
        verify(handler, never()).addError(anyString());
    }
}
