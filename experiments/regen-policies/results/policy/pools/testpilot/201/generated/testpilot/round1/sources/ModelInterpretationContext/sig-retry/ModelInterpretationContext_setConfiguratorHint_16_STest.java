package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_STest {

    @Test
    public void testSetConfiguratorHint() {
        // Arrange: create a mock Context and the ModelInterpretationContext under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Initially the configurator hint should be null
        assertNull("Configurator hint should be null before any set", mic.getConfiguratorHint());

        // Act & Assert: set a concrete hint and verify it is stored correctly
        // GenericXMLConfigurator is abstract, so we mock it instead of instantiating directly
        GenericXMLConfigurator firstHint = Mockito.mock(GenericXMLConfigurator.class);
        mic.setConfiguratorHint(firstHint);
        assertSame("Configurator hint should be the same instance that was set", firstHint, mic.getConfiguratorHint());

        // Act & Assert: replace the hint with a different object (mocked) and verify replacement
        JoranConfiguratorBase secondHint = Mockito.mock(JoranConfiguratorBase.class);
        mic.setConfiguratorHint(secondHint);
        assertSame("Configurator hint should be updated to the new instance", secondHint, mic.getConfiguratorHint());

        // Act & Assert: clear the hint by setting it to null and verify it becomes null again
        mic.setConfiguratorHint(null);
        assertNull("Configurator hint should be null after being cleared", mic.getConfiguratorHint());
    }
}
