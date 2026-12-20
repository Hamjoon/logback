package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    @Test
    public void testSetImplicitActionSupplier() throws Exception {
        // Arrange: create interpreter and a supplier that returns a NOPAction
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Supplier<Action> supplier = () -> new NOPAction();

        // Act: set the implicit action supplier
        interpreter.setImplicitActionSupplier(supplier);

        // Assert: the private field 'implicitActionSupplier' now holds the same supplier instance
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(interpreter);
        assertSame("The implicitActionSupplier field should reference the supplied instance",
                supplier, fieldValue);
    }
}
