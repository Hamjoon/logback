package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getConfiguratorHint()}.
 */
public class ModelInterpretationContext_getConfiguratorHint_15_STest {

    @Test
    public void testGetConfiguratorHint() {
        // Arrange: create mocks for the required constructor arguments
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);
        JoranConfiguratorBase mockConfigurator = Mockito.mock(JoranConfiguratorBase.class);

        // Create the context under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockModel, mockContext, mockConfigurator);

        // Verify the default state (no hint set yet)
        assertNull("Configurator hint should be null before being set", mic.getConfiguratorHint());

        // Act: set a hint and retrieve it
        Object expectedHint = new Object();
        mic.setConfiguratorHint(expectedHint);
        Object actualHint = mic.getConfiguratorHint();

        // Assert: the retrieved hint matches the one we set
        assertSame("Configurator hint returned should be the same instance that was set", expectedHint, actualHint);
    }
}
