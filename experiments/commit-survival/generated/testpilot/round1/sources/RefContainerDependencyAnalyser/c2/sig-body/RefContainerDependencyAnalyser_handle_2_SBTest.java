package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class RefContainerDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: create mocks for ModelInterpretationContext and Model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Create the analyser under test
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Act: invoke the handle method
        analyser.handle(mic, model);

        // Assert: verify that mic.pushModel was called exactly once with the given model
        verify(mic, times(1)).pushModel(model);
        // Ensure no other interactions with the mock
        verifyNoMoreInteractions(mic);
    }
}
