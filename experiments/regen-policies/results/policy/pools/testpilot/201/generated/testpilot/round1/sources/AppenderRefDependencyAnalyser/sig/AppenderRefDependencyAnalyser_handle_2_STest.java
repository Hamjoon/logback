package ch.qos.logback.core.model.processor;

// ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser
// public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle_nonAppenderRefModel_noInteraction() throws Exception {
        // Arrange
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class); // not an AppenderRefModel

        // Act
        analyser.handle(mic, model);

        // Assert – the analyser should not interact with the context for unrelated model types
        Mockito.verifyZeroInteractions(mic);
    }
}
