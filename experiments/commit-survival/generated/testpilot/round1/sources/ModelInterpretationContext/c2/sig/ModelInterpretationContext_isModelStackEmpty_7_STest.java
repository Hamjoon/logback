package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isModelStackEmpty_7_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange – create a ModelInterpretationContext with all collaborators mocked
        Context context = Mockito.mock(Context.class);
        Model rootModel = Mockito.mock(Model.class);
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache beanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry nestedComponentRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        ModelInterpretationContext mic = new ModelInterpretationContext(
                context,
                rootModel,
                propertyContainer,
                beanDescriptionCache,
                nestedComponentRegistry
        );

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Act – push a model onto the stack
        Model childModel = Mockito.mock(Model.class);
        mic.pushModel(childModel);

        // The stack is no longer empty
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Act – pop the model back off
        mic.popModel();

        // The stack should be empty again
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
