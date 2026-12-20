package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests the protected {@code addDefaultNestedComponentRegistryRules} method of
 * {@link GenericXMLConfigurator}. The default implementation does nothing,
 * therefore the supplied {@link DefaultNestedComponentRegistry} should receive
 * no interactions.
 */
public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_SBTest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry to capture any interaction
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Use an anonymous subclass to be able to instantiate the abstract class.
        // The only abstract method we have to implement is setImplicitRuleSupplier(...).
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // No‑op implementation – the test does not need any behaviour here.
            }
        };

        // Act: invoke the protected method (accessible because the test class is in the same package)
        configurator.addDefaultNestedComponentRegistryRules(mockRegistry);

        // Assert: the mock registry should have received no method calls
        verifyNoMoreInteractions(mockRegistry);
    }
}
