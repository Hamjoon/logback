package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link GenericXMLConfigurator#getModelInterpretationContext()}.
 */
public class GenericXMLConfigurator_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() throws Exception {
        // Arrange: create a configurator with a minimal, valid context.
        ContextBase context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        configurator.setContext(context);

        // Act: obtain the ModelInterpretationContext (as an Object to avoid direct dependency).
        Object mic = configurator.getModelInterpretationContext();

        // Assert: the returned object and its model are non‑null and of the expected type.
        assertNotNull("ModelInterpretationContext should not be null", mic);

        // Use reflection to retrieve the model from the context.
        java.lang.reflect.Method getModelMethod = mic.getClass().getMethod("getModel");
        Object model = getModelMethod.invoke(mic);

        assertNotNull("Model inside ModelInterpretationContext should not be null", model);
        assertThat("Model should be an instance of Model", model, Matchers.instanceOf(Model.class));
    }
}
