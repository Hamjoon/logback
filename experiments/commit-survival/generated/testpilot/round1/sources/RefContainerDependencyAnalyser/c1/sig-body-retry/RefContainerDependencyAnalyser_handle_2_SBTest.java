package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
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
 *   <li>The {@code ModelInterpretationContext} class resides in the
 *       {@code ch.qos.logback.core.model.processor} package, not in
 *       {@code ch.qos.logback.core.model}.</li>
 *   <li>{@code RefContainerDependencyAnalyser} does not have a no‑arg constructor; it
 *       requires a {@link Context} and a {@code Class<?>} describing the model type.</li>
 * </ul>
 * This version supplies the correct imports and constructs the analyser with suitable
 * mock arguments, then verifies that {@code pushModel} is invoked exactly once.
 */
public class RefContainerDependencyAnalyser_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);

        // RefContainerDependencyAnalyser expects a Context and the model class it will handle.
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(context, Model.class);

        // Act
        analyser.handle(mic, model);

        // Assert
        Mockito.verify(mic, Mockito.times(1)).pushModel(model);
        Mockito.verifyNoMoreInteractions(mic);
    }
}
