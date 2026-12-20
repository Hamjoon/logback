package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_SBTest {

    @Test
    public void testSetImplicitActionSupplier() throws Exception {
        // Arrange: create a SaxEventInterpreter with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockInterpretationContext = Mockito.mock(InterpretationContext.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockInterpretationContext);

        // Verify the initial state of the private field (should be null)
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        assertNull("implicitActionSupplier should be null before setting", supplierField.get(interpreter));

        // Act: set a custom Supplier that returns a NOPAction
        Supplier<Action> customSupplier = () -> new NOPAction();
        interpreter.setImplicitActionSupplier(customSupplier);

        // Assert: the private field now holds the supplied instance
        Object fieldValue = supplierField.get(interpreter);
        assertNotNull("implicitActionSupplier should not be null after setting", fieldValue);
        assertSame("The stored supplier should be the one we set", customSupplier, fieldValue);
    }
}

/**
 * Minimal stub of the {@code InterpretationContext} class required for the test compilation.
 * The real Logback implementation is not needed for this unit test; a simple placeholder
 * suffices because the test only uses it as a mock.
 */
class InterpretationContext {
    // No implementation needed for the purposes of this test.
}
