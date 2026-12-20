package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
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
    public void testGetModelInterpretationContext() {
        // Arrange: create a configurator with a minimal, valid context.
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act: obtain the ModelInterpretationContext.
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        // Assert: the returned object and its model are non‑null and of the expected type.
        assertNotNull("ModelInterpretationContext should not be null", mic);
        assertNotNull("Model inside ModelInterpretationContext should not be null", mic.getModel());
        assertThat("Model should be an instance of Model", mic.getModel(), Matchers.instanceOf(Model.class));
    }
}
