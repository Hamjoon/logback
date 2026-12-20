package ch.qos.logback.core.joran;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertNotNull;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of {@link JoranConfiguratorBase}.
 * The method should configure the supplied {@link SaxEventInterpreter} with an implicit
 * action supplier that creates {@link ImplicitModelAction} instances.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_SBTest {

    @Test
    public void testSetImplicitRuleSupplier() {
        // Arrange: a configurator that exposes the protected method and a mock interpreter
        TestableJoranConfiguratorBase configurator = new TestableJoranConfiguratorBase();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        // Act: invoke the method under test
        configurator.callSetImplicitRuleSupplier(interpreter);

        // Assert: verify that the interpreter received a supplier and that the supplier
        // creates an ImplicitModelAction instance.
        ArgumentCaptor<Supplier> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        Mockito.verify(interpreter).setImplicitActionSupplier(supplierCaptor.capture());

        Supplier<?> supplier = supplierCaptor.getValue();
        assertNotNull("The implicit action supplier must not be null", supplier);

        Object createdAction = supplier.get();
        assertThat("The supplier must create an ImplicitModelAction",
                createdAction, instanceOf(ImplicitModelAction.class));
    }

    /**
     * Subclass that makes the protected {@code setImplicitRuleSupplier} method accessible
     * for testing.
     */
    private static class TestableJoranConfiguratorBase extends JoranConfiguratorBase {
        void callSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // The method under test is protected in the superclass.
            setImplicitRuleSupplier(interpreter);
        }
    }
}
