package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    @Test
    public void testSetImplicitActionSupplier() throws Exception {
        // Arrange: create interpreter with the required constructor arguments
        ContextBase context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> saxEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                elementPath,
                saxEventList
        );

        Supplier<Action> supplier = () -> new NOPAction();

        // Act: set the implicit action supplier
        interpreter.setImplicitActionSupplier(supplier);

        // Assert: the private field 'implicitActionSupplier' now holds the same supplier instance
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        Object fieldValue = field.get(interpreter);
        assertSame(
                "The implicitActionSupplier field should reference the supplied instance",
                supplier,
                fieldValue
        );
    }
}
