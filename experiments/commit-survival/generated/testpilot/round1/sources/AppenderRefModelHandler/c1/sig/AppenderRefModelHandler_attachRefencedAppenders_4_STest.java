package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_STest {

    @Test
    public void testAttachRefencedAppenders() {
        // -----------------------------------------------------------------
        // 1. Successful attachment of a referenced appender
        // -----------------------------------------------------------------
        // Mocks
        ModelInterpretationContext micSuccess = mock(ModelInterpretationContext.class);
        Context contextSuccess = mock(Context.class);
        AppenderRefModel appenderRefModelSuccess = mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> attachableSuccess = mock(AppenderAttachable.class);
        @SuppressWarnings("unchecked")
        Appender<Appender<?>> appender = mock(Appender.class);

        // Stubbing
        when(micSuccess.getContext()).thenReturn(contextSuccess);
        when(appenderRefModelSuccess.getRef()).thenReturn("myAppender");
        when(contextSuccess.getObject("myAppender")).thenReturn(appender);

        // Exercise
        AppenderRefModelHandler.attachRefencedAppenders(micSuccess,
                appenderRefModelSuccess,
                attachableSuccess);

        // Verify that the appender was added to the attachable
        verify(attachableSuccess, times(1)).addAppender(appender);
        // No error should be reported
        verify(micSuccess, never()).addError(anyString());

        // -----------------------------------------------------------------
        // 2. Failure to locate the referenced appender – an error should be logged
        // -----------------------------------------------------------------
        ModelInterpretationContext micFailure = mock(ModelInterpretationContext.class);
        Context contextFailure = mock(Context.class);
        AppenderRefModel appenderRefModelFailure = mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> attachableFailure = mock(AppenderAttachable.class);

        when(micFailure.getContext()).thenReturn(contextFailure);
        when(appenderRefModelFailure.getRef()).thenReturn("missingAppender");
        // Simulate missing appender
        when(contextFailure.getObject("missingAppender")).thenReturn(null);

        // Exercise
        AppenderRefModelHandler.attachRefencedAppenders(micFailure,
                appenderRefModelFailure,
                attachableFailure);

        // Verify that no appender was added
        verify(attachableFailure, never()).addAppender(any(Appender.class));
        // Verify that an appropriate error was reported
        verify(micFailure, times(1)).addError(contains(JoranConstants.UNDEFINED_APPENDER_REF));

        // -----------------------------------------------------------------
        // 3. Verify ordering: error (if any) should be reported after attempted lookup
        // -----------------------------------------------------------------
        InOrder inOrder = inOrder(contextFailure, micFailure);
        inOrder.verify(contextFailure).getObject("missingAppender");
        inOrder.verify(micFailure).addError(contains(JoranConstants.UNDEFINED_APPENDER_REF));
    }
}
