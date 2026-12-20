package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();

        // ---- Scenario 1: model is an AppenderRefModel ----
        AppenderRefModel appenderRef = mock(AppenderRefModel.class);
        when(appenderRef.getRef()).thenReturn("myAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        verify(mic, times(1)).addAppenderRef("myAppender");

        // Reset mock for the next scenario
        reset(mic);

        // ---- Scenario 2: model is NOT an AppenderRefModel ----
        Model otherModel = mock(Model.class);

        // Act
        analyser.handle(mic, otherModel);

        // Assert – no interaction with the context should have occurred
        verifyNoInteractions(mic);
    }
}
