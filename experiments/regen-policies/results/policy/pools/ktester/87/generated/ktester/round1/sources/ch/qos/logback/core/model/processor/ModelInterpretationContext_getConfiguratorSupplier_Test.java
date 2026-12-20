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
    Context // Mockito will provide a mock Context
    mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void getConfiguratorSupplier_returnsNullWhenNotSet() {
        // By default the configuratorSupplier field is null
        assertNull(mic.getConfiguratorSupplier(), "Configurator supplier should be null if it has not been set");
    }

    @Test
    void getConfiguratorSupplier_returnsSupplierThatWasSet() {
        // Arrange: create a mock Supplier and set it on the MIC
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> supplier = (Supplier<? extends GenericXMLConfigurator>) (Supplier<?>) mock(Supplier.class);
        mic.setConfiguratorSupplier(supplier);
        // Act & Assert: the getter should return the same instance
        assertSame(supplier, mic.getConfiguratorSupplier(), "Getter should return the exact supplier that was set via setConfiguratorSupplier");
    }

    @Test
    void copyConstructor_doesNotCopyConfiguratorSupplier() {
        // Arrange: set a supplier on the original MIC
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> supplier = (Supplier<? extends GenericXMLConfigurator>) (Supplier<?>) mock(Supplier.class);
        mic.setConfiguratorSupplier(supplier);
        // Act: create a copy using the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(mic);
        // Assert: the copy's configuratorSupplier should be null (not duplicated)
        assertNull(copy.getConfiguratorSupplier(), "Copy constructor should not duplicate the configurator supplier; it must be null in the new instance");
    }

    @Test
    void getConfiguratorSupplier_doesNotInvokeSupplierEvenIfItThrows() {
        // Arrange: a Supplier whose get() throws a RuntimeException
        @SuppressWarnings("unchecked")
        Supplier<? extends GenericXMLConfigurator> throwingSupplier = (Supplier<? extends GenericXMLConfigurator>) (Supplier<?>) mock(Supplier.class);
        // Use a lenient stub so that Mockito does not treat this as an unnecessary stubbing
        lenient().when(throwingSupplier.get()).thenThrow(new RuntimeException("Supplier invoked!"));
        mic.setConfiguratorSupplier(throwingSupplier);
        // Act: retrieve the supplier – this must NOT call supplier.get()
        Supplier<? extends GenericXMLConfigurator> result = mic.getConfiguratorSupplier();
        // Assert: the same supplier instance is returned
        assertSame(throwingSupplier, result, "Getter must return the supplier reference without invoking it");
        // Verify that get() was never called during the getter execution
        verify(throwingSupplier, never()).get();
    }
}
