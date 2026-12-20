package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // -------------------------------------------------
        // Arrange
        // -------------------------------------------------
        // mock the interpretation context that the analyser works with
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // the analyser needs a Logback Context – we can safely mock it
        Context logbackContext = mock(Context.class);
        // create the analyser with the required constructor argument
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(logbackContext);

        // -------------------------------------------------
        // Scenario 1 – the model is an AppenderRefModel
        // -------------------------------------------------
        AppenderRefModel appenderRef = mock(AppenderRefModel.class);
        when(appenderRef.getRef()).thenReturn("myAppender");

        // act
        analyser.handle(mic, appenderRef);

        // assert – the analyser must register the reference with the context
        // (the real method in ModelInterpretationContext is called addAppenderReference)
        verify(mic, times(1)).addAppenderReference("myAppender");

        // reset the mock so that the next scenario starts with a clean slate
        reset(mic);

        // -------------------------------------------------
        // Scenario 2 – the model is NOT an AppenderRefModel
        // -------------------------------------------------
        Model otherModel = mock(Model.class);

        // act
        analyser.handle(mic, otherModel);

        // assert – no interaction with the interpretation context should have happened
        verifyNoInteractions(mic);
    }
}
