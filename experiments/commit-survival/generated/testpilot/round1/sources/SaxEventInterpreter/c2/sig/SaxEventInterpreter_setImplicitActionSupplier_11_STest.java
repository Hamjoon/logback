package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    @Test
    public void testSetImplicitActionSupplier() {
        // ----- arrange -------------------------------------------------------
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = Mockito.mock(Supplier.class);
        Action implicitAction = Mockito.mock(Action.class);
        Mockito.when(supplier.get()).thenReturn(implicitAction);

        interpreter.setImplicitActionSupplier(supplier);

        // ----- act -----------------------------------------------------------
        // an element name that is not known to the interpreter, forcing it to use the implicit action
        StartEvent unknownStart = new StartEvent("unknownElement", null, null);
        interpreter.add(unknownStart);

        // ----- assert ---------------------------------------------------------
        // the supplier must have been consulted exactly once
        Mockito.verify(supplier, Mockito.times(1)).get();

        // the interpreter should have injected the current Context into the created Action
        Mockito.verify(implicitAction, Mockito.times(1)).setContext(context);
    }
}
