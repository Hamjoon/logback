package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_initialElementPath_Test {

    /**
     * Mocked {@link Context} required by {@link GenericXMLConfigurator}.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete instance of the abstract configurator used in the tests.
     */
    private TestConfigurator configurator;

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link GenericXMLConfigurator}. All abstract methods are implemented as no‑ops
     * because they are irrelevant for the {@code initialElementPath()} tests.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for testing purposes
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for testing purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides a protected setter; we can use the public API.
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the configurator does not hold external resources.
        configurator = null;
    }

    @Test
    @DisplayName("initialElementPath() should return a non‑null ElementPath")
    void returnsNonNullElementPath() {
        // When
        ElementPath path = configurator.initialElementPath();
        // Then
        assertNotNull(path, "initialElementPath() must not return null");
    }

    @Test
    @DisplayName("initialElementPath() should create a new ElementPath on each call")
    void returnsNewInstanceEachCall() {
        // When
        ElementPath firstCall = configurator.initialElementPath();
        ElementPath secondCall = configurator.initialElementPath();
        // Then
        assertNotNull(firstCall, "First call returned null");
        assertNotNull(secondCall, "Second call returned null");
        // The two instances must be distinct objects.
        assertNotSame(firstCall, secondCall, "Each invocation of initialElementPath() should produce a fresh ElementPath instance");
    }
}
