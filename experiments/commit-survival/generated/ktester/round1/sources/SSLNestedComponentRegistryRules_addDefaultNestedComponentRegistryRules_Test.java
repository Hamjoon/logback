package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_Test {

    @Mock
    private DefaultNestedComponentRegistry registry;

    @Mock
    private DefaultNestedComponentRegistry mockRegistry;

    /**
     * Simple POJO representing a (parent, childName, child) triple.
     */
    private static final class Mapping {

        final Class<?> parent;

        final String childName;

        final Class<?> child;

        Mapping(Class<?> parent, String childName, Class<?> child) {
            this.parent = parent;
            this.childName = childName;
            this.child = child;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Mapping))
                return false;
            Mapping that = (Mapping) o;
            return Objects.equals(parent, that.parent) && Objects.equals(childName, that.childName) && Objects.equals(child, that.child);
        }

        @Override
        public int hashCode() {
            return Objects.hash(parent, childName, child);
        }

        @Override
        public String toString() {
            return "Mapping{" + "parent=" + parent.getSimpleName() + ", childName='" + childName + '\'' + ", child=" + child.getSimpleName() + '}';
        }
    }

    /**
     * In‑memory implementation of {@link DefaultNestedComponentRegistry}
     * that simply records each call to {@code add(...)}.
     */
    private static class TestDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {

        final List<Mapping> recorded = new ArrayList<>();

        @Override
        public void add(Class<?> parent, String childName, Class<?> child) {
            recorded.add(new Mapping(parent, childName, child));
        }
        // The real class may contain other methods – they are not needed for this test.
    }

    /**
     * Registry whose {@code add} method always throws {@link UnsupportedOperationException}.
     */
    private static class ImmutableDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {

        @Override
        public void add(Class<?> parent, String childName, Class<?> child) {
            throw new UnsupportedOperationException("Registry is immutable");
        }
    }

    /**
     * Registry whose {@code add} method always throws a generic {@link RuntimeException}.
     */
    private static class FaultyDefaultNestedComponentRegistry extends DefaultNestedComponentRegistry {

        @Override
        public void add(Class<?> parent, String childName, Class<?> child) {
            throw new RuntimeException("Deliberate failure");
        }
    }

    /**
     * Container for a single parameterised test case.
     */
    private static final class ExceptionScenario {

        final DefaultNestedComponentRegistry registry;

        final Class<? extends Throwable> expectedException;

        final String description;

        ExceptionScenario(DefaultNestedComponentRegistry registry, Class<? extends Throwable> expectedException, String description) {
            this.registry = registry;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the test has exercised all expected interactions
        verifyNoMoreInteractions(mockRegistry);
    }

    /**
     * Supplies registry implementations that are expected to cause the focal method
     * to throw a specific exception.
     */
    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(new ExceptionScenario(null, NullPointerException.class, "Calling with a null registry should throw NPE"), new ExceptionScenario(new ImmutableDefaultNestedComponentRegistry(), UnsupportedOperationException.class, "Immutable registry should propagate UnsupportedOperationException"), new ExceptionScenario(new FaultyDefaultNestedComponentRegistry(), RuntimeException.class, "Faulty registry should propagate RuntimeException"));
    }

    @Test
    void shouldAddAllExpectedRegistryRules() {
        // When
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // Then
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    @Test
    void shouldAddAllExpectedRegistryRules_usingMock() {
        // When
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(mockRegistry);
        // Then – verify each exact call on the mock
        verify(mockRegistry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verify(mockRegistry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verify(mockRegistry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        verify(mockRegistry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        verify(mockRegistry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        verify(mockRegistry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        verify(mockRegistry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
    }

    @Test
    void shouldRegisterAllMappings_usingConcreteRegistry() {
        // Given a simple in‑memory registry that records the triples
        TestDefaultNestedComponentRegistry registry = new TestDefaultNestedComponentRegistry();
        // When the focal method is executed
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // Then the recorded mappings must match the expected list (order is not important)
        List<Mapping> expected = List.of(new Mapping(SSLComponent.class, "ssl", SSLConfiguration.class), new Mapping(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class), new Mapping(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class), new Mapping(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class), new Mapping(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class), new Mapping(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class), new Mapping(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class));
        assertEquals(expected.size(), registry.recorded.size(), "The number of registered triples should be exactly seven");
        // Compare content irrespective of order
        assertTrue(registry.recorded.containsAll(expected), "All expected triples must be present in the registry");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarios")
    void shouldPropagateExceptions(ExceptionScenario scenario) {
        // When / Then
        if (scenario.registry == null) {
            assertThrows(scenario.expectedException, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(null));
        } else {
            assertThrows(scenario.expectedException, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(scenario.registry));
        }
    }
}
