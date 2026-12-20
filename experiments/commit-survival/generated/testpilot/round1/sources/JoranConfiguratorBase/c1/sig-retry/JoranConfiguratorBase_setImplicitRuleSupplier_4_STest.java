package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_setImplicitRuleSupplier_4_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} so that we can
     * invoke the protected {@code setImplicitRuleSupplier} method.
     * No overrides are required for the current Logback version.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // No additional implementation needed.
    }

    @Test
    public void testSetImplicitRuleSupplier() throws Exception {
        // Arrange: create the configurator and a real interpreter instance
        TestConfigurator configurator = new TestConfigurator();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Act: invoke the protected method via the concrete subclass
        configurator.setImplicitRuleSupplier(interpreter);

        // Assert: retrieve the supplier that the configurator set on the interpreter
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitRuleSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<?> supplier = (Supplier<?>) supplierField.get(interpreter);

        assertNotNull("Implicit rule supplier should not be null", supplier);

        // The supplier is expected to produce an ImplicitModelAction instance
        Object supplied = supplier.get();
        assertTrue("Supplier should produce an ImplicitModelAction",
                supplied instanceof ImplicitModelAction);
    }
}
