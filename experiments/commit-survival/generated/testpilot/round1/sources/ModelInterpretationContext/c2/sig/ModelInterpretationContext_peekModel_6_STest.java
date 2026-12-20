package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_peekModel_6_STest {

    @Test
    public void testPeekModel() {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with all required
        // collaborators mocked (or a simple concrete instance where appropriate)
        // -----------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> appenderAttachable = Mockito.mock(AppenderAttachable.class);
        BeanDescriptionCache beanCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry nestedComponentRegistry = new DefaultNestedComponentRegistry();

        ModelInterpretationContext mic = new ModelInterpretationContext(
                context,
                propertyContainer,
                appenderAttachable,
                beanCache,
                nestedComponentRegistry
        );

        // -----------------------------------------------------------------
        // Act & Assert – peek on an empty stack should return null
        // -----------------------------------------------------------------
        assertNull("peekModel() should return null when no model has been pushed", mic.peekModel());

        // -----------------------------------------------------------------
        // Act – push a dummy model and then peek
        // -----------------------------------------------------------------
        Model dummyModel = Mockito.mock(Model.class);
        mic.pushModel(dummyModel);

        // -----------------------------------------------------------------
        // Assert – peekModel() returns the same instance without removing it
        // -----------------------------------------------------------------
        Model peeked = mic.peekModel();
        assertSame("peekModel() should return the model that was most recently pushed", dummyModel, peeked);

        // -----------------------------------------------------------------
        // Additional sanity check – the stack must still contain the model
        // -----------------------------------------------------------------
        Model popped = mic.popModel();
        assertSame("popModel() should return the same model that was peeked", dummyModel, popped);

        // -----------------------------------------------------------------
        // Finally, after removal the stack is empty again
        // -----------------------------------------------------------------
        assertNull("peekModel() should return null after the model has been popped", mic.peekModel());
    }
}
