package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getConfiguratorSupplier_Test {

    @Mock
    Context // Mockito will initialise this mock
    mockContext;

    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("getConfiguratorSupplier() returns null when not set")
    void returnsNullWhenNotSet() {
        // Given: a newly created ModelInterpretationContext (set up in @BeforeEach)
        // When
        Supplier<? extends GenericXMLConfigurator> result = mic.getConfiguratorSupplier();
        // Then
        assertNull(result, "Configurator supplier should be null before it is set");
    }

    @Test
    @DisplayName("getConfiguratorSupplier() returns the supplier that was set")
    void returnsSupplierWhenSet() {
        // Given
        Supplier<GenericXMLConfigurator> supplier = () -> {
            // The supplier can return a mock configurator; the actual instance is irrelevant for this test
            return org.mockito.Mockito.mock(GenericXMLConfigurator.class);
        };
        mic.setConfiguratorSupplier(supplier);
        // When
        Supplier<? extends GenericXMLConfigurator> retrieved = mic.getConfiguratorSupplier();
        // Then
        assertNotNull(retrieved, "Configurator supplier should not be null after being set");
        assertSame(supplier, retrieved, "The retrieved supplier must be the same instance that was set");
    }

    @Test
    @DisplayName("getConfiguratorSupplier() returns the supplier even if it supplies null")
    void returnsSupplierEvenIfSuppliesNull() {
        // Given: a supplier that deliberately returns null
        Supplier<GenericXMLConfigurator> nullReturningSupplier = () -> null;
        mic.setConfiguratorSupplier(nullReturningSupplier);
        // When
        Supplier<? extends GenericXMLConfigurator> retrieved = mic.getConfiguratorSupplier();
        // Then
        assertNotNull(retrieved, "The supplier itself must be returned even if it yields null");
        assertSame(nullReturningSupplier, retrieved, "The retrieved supplier should be the exact instance that was set");
        // Additional sanity check: invoking the supplier really returns null
        assertNull(retrieved.get(), "Invoking the stored supplier should return null as defined");
    }
}
