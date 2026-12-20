package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.AppenderRefDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderRefDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 */
public class AppenderRefDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- happy path ----------------------------------------------------
        // Mock the interpretation context and the AppenderRefModel
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        // The model should return the name of the appender it references
        Mockito.when(appenderRefModel.getRef()).thenReturn("FILE");

        // Create the analyser and invoke the method under test
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser();
        analyser.handle(mic, appenderRefModel);

        // Verify that the analyser asked the context to register the dependency
        Mockito.verify(mic, Mockito.times(1)).addAppenderRefDependency("FILE");

        // ----- error path ----------------------------------------------------
        // When the supplied model is NOT an AppenderRefModel, a ModelHandlerException
        // is expected.
        Model otherModel = Mockito.mock(Model.class);
        try {
            analyser.handle(mic, otherModel);
            fail("Expected ModelHandlerException because the model is not an AppenderRefModel");
        } catch (ModelHandlerException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("AppenderRefModel"));
        }
    }
}
