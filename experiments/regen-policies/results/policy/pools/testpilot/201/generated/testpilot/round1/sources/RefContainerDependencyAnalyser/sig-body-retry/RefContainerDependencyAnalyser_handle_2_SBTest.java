package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class RefContainerDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create mocks for ModelInterpretationContext, Model and Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);
        Context context = mock(Context.class);

        // The analyser requires a Context and a Class<?> argument in its constructor.
        // We pass the mocked Context and the Model class (any class would satisfy the signature).
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);

        // Act: invoke the handle method
        analyser.handle(mic, model);

        // Assert: verify that mic.pushModel was called exactly once with the given model
        verify(mic, times(1)).pushModel(model);
        // No other interactions should have occurred on the mock
        verifyNoMoreInteractions(mic);
    }
}
