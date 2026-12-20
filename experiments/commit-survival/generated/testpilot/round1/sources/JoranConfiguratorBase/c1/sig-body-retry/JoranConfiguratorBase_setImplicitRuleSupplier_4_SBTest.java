package ch.qos.logback.core.joran;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.util.function.Supplier;

/**
 * Tests the protected {@code setImplicitRuleSupplier} method of
 * {@link JoranConfiguratorBase}. The method should configure the supplied
 * {@link SaxEventInterpreter} with a supplier that creates
 * {@link ImplicitModelAction} instances.
 */
public class JoranConfiguratorBase_setImplicitRuleSupplier_4_SBTest {

    @Test
    public void testSetImplicitRuleSupplier() throws Exception {
        // Create a mock configurator that calls real methods (so the protected method works)
        JoranConfiguratorBase configurator = Mockito.mock(JoranConfiguratorBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock a SaxEventInterpreter and capture the supplier passed to it
        final Supplier<?>[] capturedSupplier = new Supplier<?>[1];
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.doAnswer(invocation -> {
            capturedSupplier[0] = (Supplier<?>) invocation.getArgument(0);
            return null;
        }).when(interpreter).setImplicitActionSupplier(Mockito.any());

        // Invoke the protected method via reflection
        Method method = JoranConfiguratorBase.class
                .getDeclaredMethod("setImplicitRuleSupplier", SaxEventInterpreter.class);
        method.setAccessible(true);
        method.invoke(configurator, interpreter);

        // Verify that a supplier was set
        assertNotNull("Implicit action supplier should have been set", capturedSupplier[0]);

        // Verify that the supplier creates an ImplicitModelAction instance
        Object action = capturedSupplier[0].get();
        assertTrue("Supplier must produce an ImplicitModelAction",
                action instanceof ImplicitModelAction);
    }
}
