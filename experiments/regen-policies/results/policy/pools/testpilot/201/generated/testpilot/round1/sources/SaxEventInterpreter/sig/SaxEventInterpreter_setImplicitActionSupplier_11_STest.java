package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    // Simple Action implementation that records whether begin/end were invoked.
    private static class RecordingAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;

        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            beginCalled = true;
        }

        @Override
        public void end(InterpretationContext ic) {
            endCalled = true;
        }
    }

    @Test
    public void testSetImplicitActionSupplier() {
        // ----- set‑up context and interpreter -----
        Context context = new ContextBase();
        ContextAwareImpl ca = new ContextAwareImpl() {
        };
        ca.setContext(context);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ca);
        interpreter.setContext(context);

        // ----- prepare a supplier that captures the created Action -----
        AtomicReference<RecordingAction> captured = new AtomicReference<>();
        Supplier<Action> supplier = () -> {
            RecordingAction ra = new RecordingAction();
            captured.set(ra);
            return ra;
        };
        interpreter.setImplicitActionSupplier(supplier);

        // ----- feed events for an element that has no explicit action -----
        // Use a mock Attributes instance (its content is irrelevant for this test)
        Attributes mockAttributes = org.mockito.Mockito.mock(Attributes.class);
        StartEvent start = new StartEvent("unknown-element", mockAttributes);
        EndEvent end = new EndEvent("unknown-element");

        interpreter.addEvent(start);
        interpreter.addEvent(end);
        interpreter.interpret(); // process the events

        // ----- verify that the supplier was used and the action was invoked -----
        RecordingAction action = captured.get();
        assertNotNull("Implicit action supplier should have been invoked", action);
        assertTrue("Action.begin should have been called", action.beginCalled);
        assertTrue("Action.end should have been called", action.endCalled);
    }
}
