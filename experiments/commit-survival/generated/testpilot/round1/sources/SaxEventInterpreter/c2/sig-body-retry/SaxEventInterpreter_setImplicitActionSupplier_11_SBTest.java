package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.spi.Context;          // <-- added import
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_SBTest {

    @Test
    public void testSetImplicitActionSupplier() throws Exception {
        // Arrange: create a SaxEventInterpreter (the constructor requires a Context, we can pass null)
        SaxEventInterpreter interpreter = new SaxEventInterpreter((Context) null);

        // Create a supplier that returns a new NOPAction each time
        Supplier<Action> supplier = NOPAction::new;

        // Act: set the supplier on the interpreter
        interpreter.setImplicitActionSupplier(supplier);

        // Use reflection to retrieve the private field 'implicitActionSupplier'
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> retrievedSupplier = (Supplier<Action>) field.get(interpreter);

        // Assert: the retrieved supplier is the same instance we set
        assertSame(
                "The implicitActionSupplier field should contain the supplier that was set",
                supplier,
                retrievedSupplier
        );

        // Additionally, verify that the supplier actually creates an Action of the expected type
        Action action = retrievedSupplier.get();
        assertNotNull("Supplier should produce a non‑null Action", action);
        assertTrue("Supplier should produce a NOPAction", action instanceof NOPAction);
    }
}
