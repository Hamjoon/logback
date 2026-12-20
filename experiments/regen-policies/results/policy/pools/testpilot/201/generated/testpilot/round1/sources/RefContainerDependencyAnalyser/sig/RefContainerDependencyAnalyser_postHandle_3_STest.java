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

public class RefContainerDependencyAnalyser_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // ---- Scenario 1: model has a non‑null "ref" attribute ----
        Model modelWithRef = Mockito.mock(Model.class);
        Mockito.when(modelWithRef.getModelClass()).thenReturn(RefContainer.class);
        Mockito.when(modelWithRef.getAttributeValue("ref")).thenReturn("targetContainer");
        Mockito.when(modelWithRef.getModelName()).thenReturn("sourceContainer");

        // Act
        analyser.postHandle(mic, modelWithRef);

        // Assert
        Mockito.verify(mic).addDependency("sourceContainer", "targetContainer");

        // Reset mock to verify the second scenario independently
        Mockito.reset(mic);

        // ---- Scenario 2: model has a null "ref" attribute (no dependency should be added) ----
        Model modelWithoutRef = Mockito.mock(Model.class);
        Mockito.when(modelWithoutRef.getModelClass()).thenReturn(RefContainer.class);
        Mockito.when(modelWithoutRef.getAttributeValue("ref")).thenReturn(null);
        Mockito.when(modelWithoutRef.getModelName()).thenReturn("anotherContainer");

        // Act
        analyser.postHandle(mic, modelWithoutRef);

        // Assert: no interaction with mic (i.e., no dependency registration)
        Mockito.verifyZeroInteractions(mic);
    }
}
