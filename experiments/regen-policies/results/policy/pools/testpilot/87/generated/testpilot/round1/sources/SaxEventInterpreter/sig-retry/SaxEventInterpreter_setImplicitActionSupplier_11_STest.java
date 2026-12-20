package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    /**
     * Verify that {@link SaxEventInterpreter#setImplicitActionSupplier(java.util.function.Supplier)}
     * supplies the {@link Action} that is used for an element for which no explicit Action has been
     * registered. The test creates a custom Action, installs it via a Supplier, feeds a start
     * and an end event for an unknown element and then checks that the Action's {@code begin}
     * and {@code end} callbacks were invoked.
     */
    @Test
    public void testSetImplicitActionSupplier() {
        // ----- arrange ---------------------------------------------------------
        // a minimal Logback context
        Context context = new ContextBase();

        // the interpreter under test – the constructor now requires a RuleStore,
        // an ElementPath and a mutable list of SaxEvents.
        RuleStore ruleStore = new RuleStore();
        ElementPath interpreterPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, interpreterPath, eventList);

        // a custom Action that records whether its callbacks were invoked
        class TestAction extends Action {
            boolean beginCalled = false;
            boolean endCalled = false;

            @Override
            public void begin(SaxEventInterpretationContext ic,
                              String name,
                              Attributes attributes) throws ActionException {
                beginCalled = true;
            }

            @Override
            public void end(SaxEventInterpretationContext ic,
                            String name) throws ActionException {
                endCalled = true;
            }
        }
        TestAction testAction = new TestAction();

        // Supplier that always returns the same TestAction instance
        Supplier<Action> supplier = () -> testAction;

        // install the supplier
        interpreter.setImplicitActionSupplier(supplier);

        // mock SAX objects required by the events
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        // an element name that has no explicit Action registered
        String unknownElement = "mysteryElement";

        // element path used for the events (can be empty)
        ElementPath eventPath = new ElementPath();

        // start and end events for the unknown element
        StartEvent startEvent = new StartEvent(eventPath,
                                               unknownElement,   // element name
                                               "",               // namespace URI
                                               unknownElement,   // local name
                                               mockAttributes,
                                               mockLocator);
        EndEvent endEvent = new EndEvent(eventPath,
                                         unknownElement,   // element name
                                         "",               // namespace URI
                                         unknownElement,   // local name
                                         mockLocator);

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
