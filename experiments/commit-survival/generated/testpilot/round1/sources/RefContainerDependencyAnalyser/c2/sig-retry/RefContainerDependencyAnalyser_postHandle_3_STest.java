package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link RefContainerDependencyAnalyser#postHandle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that the method can be invoked with a minimal, mocked
 * {@link ModelInterpretationContext} and {@link Model} without throwing an
 * exception and that it interacts with the context only in the expected way
 * (i.e. it asks the {@code ModelInterpretationContext} for its {@link Context}).
 *
 * This is sufficient for a white‑box test when the concrete behaviour of
 * {@code postHandle} depends on the presence of a {@code RefContainer}
 * implementation – which we do not provide here – because the method must
 * safely handle any {@link Model} instance.
 */
public class RefContainerDependencyAnalyser_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create the analyser under test.
        // The constructor requires a Context and a Class<?>; we provide a mock Context
        // and the Model class as the type argument.
        Context mockContext = Mockito.mock(Context.class);
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(mockContext, Model.class);

        // Mock the ModelInterpretationContext – only getContext() is used inside postHandle.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Mock a generic Model – we do not need any specific behaviour for this test.
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test.
        analyser.postHandle(mic, model);

        // Assert: no exception was thrown and the only interaction with mic was getContext().
        Mockito.verify(mic, Mockito.times(1)).getContext();
        // No further interactions should have happened on the mock context.
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
