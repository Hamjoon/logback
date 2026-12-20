package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getTopModel()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When no model has been pushed, {@code getTopModel()} returns {@code null}.</li>
 *   <li>After pushing a model, {@code getTopModel()} returns the most‑recently pushed model.</li>
 *   <li>When multiple models are pushed, {@code getTopModel()} reflects the top of the stack.</li>
 *   <li>After popping a model, {@code getTopModel()} returns the previous model.</li>
 * </ul>
 */
public class ModelInterpretationContext_getTopModel_3_STest {

    @Test
    public void testGetTopModel() {
        // Arrange: create a ModelInterpretationContext with a mocked configurator
        JoranConfiguratorBase configurator = Mockito.mock(JoranConfiguratorBase.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(configurator);

        // Initially the top model should be null
        assertNull("Top model should be null before any push", mic.getTopModel());

        // Act & Assert: push first model and verify
        Model firstModel = Mockito.mock(Model.class);
        mic.pushModel(firstModel);
        assertSame("Top model should be the first model after first push", firstModel, mic.getTopModel());

        // Act & Assert: push second model and verify it becomes the top
        Model secondModel = Mockito.mock(Model.class);
        mic.pushModel(secondModel);
        assertSame("Top model should be the second model after second push", secondModel, mic.getTopModel());

        // Act & Assert: pop the second model and verify the first model is back on top
        mic.popModel();
        assertSame("Top model should revert to the first model after pop", firstModel, mic.getTopModel());

        // Clean up: pop the remaining model and ensure top is null again
        mic.popModel();
        assertNull("Top model should be null after all models are popped", mic.getTopModel());
    }
}
