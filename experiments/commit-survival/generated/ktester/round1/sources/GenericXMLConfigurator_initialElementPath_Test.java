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
     * Mocked {@link Context} required by {@link ContextAwareBase}.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete instance GenericXMLConfigurator_initialElementPath_Testthe abstract configurator used in the tests.
     */
    private TestConfigurator configurator;

    /**
     * Simple concrete implementation that satisfies the abstract contract.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for this test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides a setContext method (protected). Use reflection
        // to inject the mock context because the method is not public.
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        configurator = null;
    }

    @Test
    void initialElementPath_ShouldReturnNonNullInstance() {
        ElementPath path = configurator.initialElementPath();
        assertNotNull(path, "initialElementPath() must not return null");
        assertEquals(ElementPath.class, path.getClass(), "initialElementPath() must return an instance GenericXMLConfigurator_initialElementPath_TestElementPath");
    }

    @Test
    void initialElementPath_ShouldReturnNewInstanceOnEachCall() {
        ElementPath first = configurator.initialElementPath();
        ElementPath second = configurator.initialElementPath();
        assertNotSame(first, second, "Each call to initialElementPath() should produce a distinct ElementPath instance");
    }

    /**
     * Verify that the newly created ElementPath contains no elements.
     */
    @Test
    void initialElementPath_ShouldReturnEmptyElementPath() {
        ElementPath path = configurator.initialElementPath();
        // ElementPath in Logback provides a size() method; if not, isEmpty() could be used.
        assertEquals(0, path.size(), "A freshly created ElementPath should be empty (size == 0)");
        // Additionally, guard against future API changes by checking isEmpty() if available.
        // Uncomment the following line if ElementPath implements isEmpty():
        // assertTrue(path.isEmpty(), "A freshly created ElementPath should be empty");
    }
}
