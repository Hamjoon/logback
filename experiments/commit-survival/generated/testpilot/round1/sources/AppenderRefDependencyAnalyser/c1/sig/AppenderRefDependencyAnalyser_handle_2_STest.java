package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: create a mock ModelInterpretationContext and a mock AppenderRefModel
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);

        // The AppenderRefModel should return a known ref name when getRef() is called
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");

        // The analyser under test
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();

        // Act: invoke the handle method with the mocked objects
        analyser.handle(mic, appenderRefModel);

        // Assert: verify that the context was asked to register the appender reference
        Mockito.verify(mic, Mockito.times(1)).addAppenderRef("myAppender");
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mic);
    }
}
