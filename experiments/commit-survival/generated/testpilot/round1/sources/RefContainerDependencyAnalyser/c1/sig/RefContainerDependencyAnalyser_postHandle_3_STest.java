package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code postHandle} method of {@link RefContainerDependencyAnalyser}.
 *
 * The test verifies that when a generic {@link Model} (i.e. one that is not a
 * {@code RefContainer}) is supplied, the analyser does not interact with the
 * {@link ModelInterpretationContext}. This is the expected behaviour for models
 * that do not participate in reference‑container dependency analysis.
 */
public class RefContainerDependencyAnalyser_postHandle_3_STest {

    @Test
    public void testPostHandle() {
        // Arrange: create mocks for the context and a generic model
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser();
        try {
            analyser.postHandle(mic, genericModel);
        } catch (Exception e) {
            fail("postHandle threw an unexpected exception: " + e);
        }

        // Assert: the analyser must not have called any method on the context
        // (i.e. no dependency registration should happen for a non‑RefContainer model)
        Mockito.verifyZeroInteractions(mic);
    }
}
