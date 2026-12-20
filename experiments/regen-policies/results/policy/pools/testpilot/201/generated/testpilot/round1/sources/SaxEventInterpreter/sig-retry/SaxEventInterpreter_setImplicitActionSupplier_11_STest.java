package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    /** Simple {@link Action} implementation that records whether {@code begin}/{@code end}
     *  were invoked. */
    private static class RecordingAction extends Action {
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

    @Test
    public void testSetImplicitActionSupplier() {
        // ----- set‑up context and interpreter -----
        Context context = new ContextBase();

        // ContextAwareImpl now requires a Context and an Object (the owner)
        ContextAwareImpl ca = new ContextAwareImpl(context, this);
        ca.setContext(context);

        // SaxEventInterpreter's constructor has changed – we need to supply a RuleStore,
        // an ElementPath and an (initially empty) event list.
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context,
                                                                 ruleStore,
                                                                 elementPath,
                                                                 eventList);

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
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        // The constructors of StartEvent / EndEvent now require the current ElementPath.
        StartEvent start = new StartEvent(elementPath,
                                          "unknown-element",
                                          null,          // namespaceURI
                                          null,          // localName
                                          mockAttributes,
                                          (Locator) null);
        EndEvent end = new EndEvent(elementPath, "unknown-element");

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
