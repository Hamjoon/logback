package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_Test {

    @Mock
    private DefaultNestedComponentRegistry registry;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock to avoid interaction leakage between tests
        reset(registry);
    }

    @Test
    void shouldAddAllExpectedRegistryRules() {
        // WHEN
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // THEN – verify each expected call (order matters)
        InOrder inOrder = inOrder(registry);
        inOrder.verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
        // No other interactions should have happened
        verifyNoMoreInteractions(registry);
    }

    /**
     * Passing a null registry must result in a NullPointerException before any interaction.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - null registry")
    void shouldThrowNPEWhenRegistryIsNull() {
        assertThrows(NullPointerException.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null));
        // Verify that no interaction with the mock happened (the mock is never used)
        verifyNoInteractions(registry);
    }

    /**
     * The second {@code add} call throws a RuntimeException – the method must propagate it and stop.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - exception on second add")
    void shouldPropagateExceptionOnSecondAdd() {
        // First call succeeds, second call throws
        doNothing().doThrow(new RuntimeException("add failed")).when(registry).add(any(), anyString(), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry));
        assertEquals("add failed", thrown.getMessage());
        // Verify exactly two invocations: first and failing second
        InOrder inOrder = inOrder(registry);
        inOrder.verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verifyNoMoreInteractions(registry);
    }

    /**
     * The first {@code add} call throws – the method must propagate immediately.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - exception on first add")
    void shouldPropagateExceptionOnFirstAdd() {
        doThrow(new RuntimeException("first add failed")).when(registry).add(any(), anyString(), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry));
        assertEquals("first add failed", thrown.getMessage());
        // Only the first call should have been attempted
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verifyNoMoreInteractions(registry);
    }

    /**
     * The seventh (last) {@code add} call throws – the method must propagate after six successful calls.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - exception on last add")
    void shouldPropagateExceptionOnLastAdd() {
        // Six successful calls, then an exception on the seventh
        doNothing().doNothing().doNothing().doNothing().doNothing().doNothing().doThrow(new RuntimeException("last add failed")).when(registry).add(any(), anyString(), any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry));
        assertEquals("last add failed", thrown.getMessage());
        // Verify the first six calls happened in order
        InOrder inOrder = inOrder(registry);
        inOrder.verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        // The seventh call throws, so we just verify it was attempted
        inOrder.verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
        verifyNoMoreInteractions(registry);
    }

    /**
     * If the registry throws an {@link Error}, it must propagate unchanged.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - registry throws Error")
    void shouldPropagateErrorFromRegistry() {
        doThrow(new AssertionError("critical failure")).when(registry).add(any(), anyString(), any());
        AssertionError thrown = assertThrows(AssertionError.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry));
        assertEquals("critical failure", thrown.getMessage());
        // Only the first attempted call should have happened
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verifyNoMoreInteractions(registry);
    }

    /**
     * Even if the registry already contains mappings, the method must still invoke {@code add} seven times.
     */
    @Test
    @DisplayName("addDefaultNestedComponentRegistryRules - idempotent re‑registration")
    void shouldInvokeAddExactlySevenTimesRegardlessOfPriorState() {
        // The mock does not keep state; we only verify the number and content of calls.
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // Verify each expected mapping was added at least once (order not important here)
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
        // Exactly seven invocations in total
        verify(registry, times(7)).add(any(), anyString(), any());
        verifyNoMoreInteractions(registry);
    }
}
