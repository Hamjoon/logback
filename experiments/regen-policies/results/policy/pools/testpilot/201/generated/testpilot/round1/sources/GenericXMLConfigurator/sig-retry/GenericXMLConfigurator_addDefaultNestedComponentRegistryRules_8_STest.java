package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link GenericXMLConfigurator#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}.
 */
public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_STest {

    /**
     * Subclass that makes the protected method {@code addDefaultNestedComponentRegistryRules}
     * visible for the test and provides a no‑op implementation of the abstract
     * {@link GenericXMLConfigurator#setImplicitRuleSupplier(SaxEventInterpreter)} method.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op – the test does not need any implicit rule handling.
        }

        @Override
        public void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange – a mock registry that records calls to addComponentRule(...)
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);
        TestableConfigurator configurator = new TestableConfigurator();

        // Act – invoke the method under test
        configurator.addDefaultNestedComponentRegistryRules(mockRegistry);

        // Assert – capture the arguments passed to addComponentRule and verify expected component names
        ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Class<? extends Model>> classCaptor = ArgumentCaptor.forClass((Class) Class.class);

        // The configurator should have called addComponentRule at least once
        Mockito.verify(mockRegistry, Mockito.atLeastOnce())
                .addComponentRule(nameCaptor.capture(), classCaptor.capture());

        List<String> registeredNames = nameCaptor.getAllValues();

        // The default registry must contain rules for the standard appender elements
        final String APPENDER = "appender";
        final String APPENDER_REF = "appender-ref";

        assertTrue("Registry should contain rule for " + APPENDER,
                registeredNames.contains(APPENDER));
        assertTrue("Registry should contain rule for " + APPENDER_REF,
                registeredNames.contains(APPENDER_REF));
    }
}
