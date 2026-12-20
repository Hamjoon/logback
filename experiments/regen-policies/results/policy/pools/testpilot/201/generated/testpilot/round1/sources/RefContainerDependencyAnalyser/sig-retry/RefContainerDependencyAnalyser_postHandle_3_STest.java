package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Fixed test for {@link RefContainerDependencyAnalyser#postHandle(ModelInterpretationContext, Model)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code RefContainer} class does not exist in the current Logback version.</li>
 *   <li>{@code RefContainerDependencyAnalyser} requires a {@code Context} and a container class
 *       in its constructor.</li>
 *   <li>The {@code Model} API used in the test (methods {@code getModelClass},
 *       {@code getAttributeValue} and {@code getModelName}) was not available on the mocked
 *       type.</li>
 * </ul>
 * This version supplies a minimal concrete {@code Model} implementation that matches the
 * current Logback API and constructs the analyser with the required arguments.
 */
public class RefContainerDependencyAnalyser_postHandle_3_STest {

    /**
     * Simple {@link Model} implementation used only for the purpose of this test.
     */
    private static final class SimpleModel extends Model {
        private final String modelName;
        private final String refAttribute;
        private final Class<? extends Model> modelClass;

        SimpleModel(String modelName, String refAttribute, Class<? extends Model> modelClass) {
            this.modelName = modelName;
            this.refAttribute = refAttribute;
            this.modelClass = modelClass;
        }

        @Override
        public Class<? extends Model> getModelClass() {
            return modelClass;
        }

        @Override
        public String getAttributeValue(String name) {
            return "ref".equals(name) ? refAttribute : null;
        }

        @Override
        public String getModelName() {
            return modelName;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // The analyser needs a Context and the container class it should handle.
        Context mockContext = Mockito.mock(Context.class);
        // In the current Logback version the container type is simply {@link Model}.
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(mockContext, Model.class);

        // Mock the interpretation context that receives the dependency registration.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // Scenario 1 – model has a non‑null "ref" attribute
        // -----------------------------------------------------------------
        Model modelWithRef = new SimpleModel(
                "sourceContainer",   // model name
                "targetContainer",   // value of the "ref" attribute
                Model.class);        // the class that matches the analyser's container type

        // Act
        analyser.postHandle(mic, modelWithRef);

        // Assert – a dependency must be recorded.
        Mockito.verify(mic).addDependency("sourceContainer", "targetContainer");

        // Reset the mock so that the second scenario can be verified independently.
        Mockito.reset(mic);

        // -----------------------------------------------------------------
        // Scenario 2 – model has a null "ref" attribute (no dependency)
        // -----------------------------------------------------------------
        Model modelWithoutRef = new SimpleModel(
                "anotherContainer",
                null,                // no "ref" attribute
                Model.class);

        // Act
        analyser.postHandle(mic, modelWithoutRef);

        // Assert – the interpretation context must not receive any interaction.
        Mockito.verifyNoInteractions(mic);
    }
}
