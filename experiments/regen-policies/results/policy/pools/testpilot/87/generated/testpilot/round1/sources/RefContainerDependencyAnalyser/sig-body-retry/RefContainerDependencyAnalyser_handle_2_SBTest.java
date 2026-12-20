package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext; // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link RefContainerDependencyAnalyser#handle(ModelInterpretationContext, Model)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code ModelInterpretationContext} class was imported from the wrong package.</li>
 *   <li>{@code RefContainerDependencyAnalyser} does not have a no‑arg constructor – it requires a {@code Context}
 *       and the {@code Class} of the model it will handle.</li>
 * </ul>
 * This version supplies the required constructor arguments and uses the correct import for
 * {@code ModelInterpretationContext}.
 */
public class RefContainerDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the Context required by the analyser's constructor
        Context context = Mockito.mock(Context.class);
        // The analyser expects the Class object of the model it will process
        Class<Model> modelClass = Model.class;

        // Create the analyser with the proper constructor arguments
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, modelClass);

        // Mock the ModelInterpretationContext and Model that will be passed to handle()
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act ----------------------------------------------------------------
        analyser.handle(mic, model);

        // Assert -------------------------------------------------------------
        // Verify that the analyser pushes the model onto the interpretation context
        Mockito.verify(mic, Mockito.times(1)).pushModel(model);
        // Ensure no other interactions occurred on the mock
        Mockito.verifyNoMoreInteractions(mic);
    }
}
