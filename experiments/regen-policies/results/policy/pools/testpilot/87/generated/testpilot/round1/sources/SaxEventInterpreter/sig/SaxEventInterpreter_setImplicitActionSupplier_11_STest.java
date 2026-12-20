package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.InterpretationContext;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    /**
     * Verify that {@link SaxEventInterpreter#setImplicitActionSupplier(java.util.function.Supplier)}
     * supplies the Action that is used for an element for which no explicit Action has been
     * registered. The test creates a custom Action, installs it via a Supplier, feeds a start
     * and an end event for an unknown element and then checks that the Action's {@code begin}
     * and {@code end} callbacks were invoked.
     */
    @Test
    public void testSetImplicitActionSupplier() {
        // ----- arrange ---------------------------------------------------------
        // a minimal Logback context
        Context context = new ContextBase();

        // the interpreter under test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // a custom Action that records whether its callbacks were invoked
        class TestAction extends Action {
            boolean beginCalled = false;
            boolean endCalled = false;

            @Override
            public void begin(InterpretationContext ic, String name, org.xml.sax.Attributes attributes) {
                beginCalled = true;
            }

            @Override
            public void end(InterpretationContext ic) {
                endCalled = true;
            }
        }
        TestAction testAction = new TestAction();

        // Supplier that always returns the same TestAction instance
        Supplier<Action> supplier = () -> testAction;

        // install the supplier
        interpreter.setImplicitActionSupplier(supplier);

        // mock SAX objects required by the events
        org.xml.sax.Attributes mockAttributes = Mockito.mock(org.xml.sax.Attributes.class);
        org.xml.sax.Locator mockLocator = Mockito.mock(org.xml.sax.Locator.class);

        // an element name that has no explicit Action registered
        String unknownElement = "mysteryElement";

        // start and end events for the unknown element
        StartEvent startEvent = new StartEvent(unknownElement, mockAttributes, mockLocator);
        EndEvent endEvent = new EndEvent(unknownElement);

        // ----- act -------------------------------------------------------------
        // feed the events to the interpreter
        interpreter.interpret(startEvent);
        interpreter.interpret(endEvent);

        // ----- assert ----------------------------------------------------------
        // the custom Action supplied by the Supplier must have been used
        assertTrue("Action.begin() should have been called for the unknown element", testAction.beginCalled);
        assertTrue("Action.end() should have been called for the unknown element", testAction.endCalled);
    }
}
