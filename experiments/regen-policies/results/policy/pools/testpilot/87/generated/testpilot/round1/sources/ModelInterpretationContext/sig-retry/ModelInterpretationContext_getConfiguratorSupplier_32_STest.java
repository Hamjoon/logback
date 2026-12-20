package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests for {@link ModelInterpretationContext#getConfiguratorSupplier()}.
 */
public class ModelInterpretationContext_getConfiguratorSupplier_32_STest {

    @Test
    public void testGetConfiguratorSupplier() {
        // Arrange – create a mock Context (the only required constructor argument)
        Context mockContext = Mockito.mock(Context.class);

        // Act – instantiate the class under test using the available constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Retrieve the supplier
        Supplier<? extends GenericXMLConfigurator> supplier = mic.getConfiguratorSupplier();

        // Assert – supplier is not null and produces a correctly configured configurator
        assertNotNull("Supplier should not be null", supplier);

        GenericXMLConfigurator configurator = supplier.get();
        assertNotNull("Configurator supplied by the supplier should not be null", configurator);

        // The configurator must be an instance of GenericXMLConfigurator (or a subclass)
        assertThat(configurator, Matchers.instanceOf(GenericXMLConfigurator.class));

        // The configurator's context must be the same context that was passed to the MIC
        assertSame(
                "Configurator's context must be the same as the one supplied to ModelInterpretationContext",
                mockContext,
                configurator.getContext()
        );
    }
}
