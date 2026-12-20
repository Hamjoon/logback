package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.spi.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create mocks for the interpretation context and the model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // The analyser looks for a "ref" attribute on the model.
        // Stub the model to return a specific container name when that attribute is queried.
        when(model.getAttributeValue("ref")).thenReturn("myContainer");

        // Create the analyser under test
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Act: invoke the handle method
        analyser.handle(mic, model);

        // Assert: the analyser should have asked the context to register a dependency on the container name.
        verify(mic, times(1)).addDependency("myContainer");
        // No other interactions should have been performed on the context.
        verifyNoMoreInteractions(mic);
    }
}
