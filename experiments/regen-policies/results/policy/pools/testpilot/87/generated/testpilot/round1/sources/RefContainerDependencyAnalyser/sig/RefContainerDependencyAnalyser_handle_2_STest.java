package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainer;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RefContainerDependencyAnalyser_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the ModelInterpretationContext – we only need to verify that it
        // receives a dependency registration.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Create a mock Model that also implements RefContainer.  The analyser
        // checks for the RefContainer type and extracts the referenced name.
        Model model = Mockito.mock(
                Model.class,
                Mockito.withSettings().extraInterfaces(RefContainer.class));

        // Stub the RefContainer#getRef() method to return a known identifier.
        RefContainer refContainer = (RefContainer) model;
        Mockito.when(refContainer.getRef()).thenReturn("myRef");

        // The analyser under test.
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Act ----------------------------------------------------------------
        analyser.handle(mic, model);

        // Assert -------------------------------------------------------------
        // Verify that the analyser asked the context to record the dependency.
        Mockito.verify(mic).addModelDependency("myRef");

        // No other interactions should have taken place.
        Mockito.verifyNoMoreInteractions(mic);
    }
}
