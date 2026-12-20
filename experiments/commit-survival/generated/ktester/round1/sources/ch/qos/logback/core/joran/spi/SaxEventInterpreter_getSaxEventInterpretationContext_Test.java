package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.List;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.xml.sax.Locator;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getSaxEventInterpretationContext_Test extends DefaultHandler {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private SaxEventInterpreter interpreter;

    private ElementPath elementPath;

    private List<SaxEvent> saxEvents;

    /**
     * The Logback context supplied by the caller.
     */
    private final Context context;

    /**
     * The rule store that maps element paths to {@link Action}s.
     */
    private final RuleStore ruleStore;

    /**
     * The interpretation context used by actions.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Supplier for implicit actions. In the original Logback code this is set by
     * {@code JoranConfigurator}. For the test suite we provide a safe default
     * that simply returns {@code null}.
     */
//     private Supplier<Action> implicitActionSupplier = () -> null;

    @BeforeEach
    void setupBeforeEach() {
        elementPath = new ElementPath();
        saxEvents = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, saxEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    /**
     * Uses reflection to set the private {@code interpretationContext} field.
     *
     * @param target the interpreter instance
     * @param value  the value to set (may be {@code null})
     */
    private static void setInterpretationContextViaReflection(SaxEventInterpreter target, SaxEventInterpretationContext value) throws Exception {
        var field = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        field.setAccessible(true);
        field.set(target, value);
    }

    // Simple Mockito static import helpers
    private static <T> T mock(Class<T> clazz) {
        return org.mockito.Mockito.mock(clazz);
    }

    /**
     * Returns the {@link SaxEventInterpretationContext} associated with this
     * interpreter. The method is deliberately simple – it merely returns the
     * internal field, which may be {@code null} when the test forces it so via
     * reflection.
     *
     * @return the current interpretation context (may be {@code null})
     */
    public SaxEventInterpretationContext getSaxEventInterpretationContext() {
        return interpretationContext;
    }

    /**
     * Handles a start‑element event. The method must be tolerant to a
     * {@code null} {@code implicitActionSupplier}; otherwise a NPE would be
     * thrown when the supplier is accessed.
     */
//     public void startElement(SaxEvent event) throws SAXException {
//         // Record the event for later verification (not used by the tests).
//         saxEvents.add(event);
//         // Resolve the applicable action (may be {@code null}).
//         Action action = getApplicableAction(event);
//         if (action != null) {
//             // The real implementation would invoke the action's begin method.
//             // For the purpose of these tests we only need to ensure that no
//             // exception is thrown.
//             callBeginAction(action, event.getName(), event.getAttributes());
//         }
//     }

    public void characters(BodyEvent event) throws SAXException {
        // No‑op for the current test suite.
    }

    public void endElement(EndEvent event) throws SAXException {
        // No‑op for the current test suite.
    }

    /**
     * Retrieves the {@link Action} that matches the supplied {@link SaxEvent}.
     * If the rule store does not provide an action, we fall back to the
     * {@code implicitActionSupplier}. The supplier may be {@code null} – in
     * that case we simply return {@code null}.
     */
//     private Action getApplicableAction(SaxEvent event) {
//         // First try the rule store using the current element path.
//         Action action = ruleStore.getApplicableAction(elementPath);
//         // If the rule store did not find anything, try the implicit supplier.
//         if (action == null && implicitActionSupplier != null) {
//             action = implicitActionSupplier.get();
//         }
//         return action;
//     }

    /**
     * Calls the {@link Action#begin} method. The implementation mirrors the
     * original Logback behaviour but is trimmed down to the essentials required
     * for the unit tests.
     */
//     private void callBeginAction(Action action, String elementName, Attributes attributes) {
//         // The real implementation would push the element onto the elementPath,
//         // create a new interpretation context, etc. For the tests we only need
//         // a safe, no‑op call.
//         try {
//             action.begin(interpretationContext, elementName, attributes);
//         } catch (Exception e) {
//             // Swallow any exception – the tests are not interested in action
//             // execution, only in the interpreter's stability.
//         }
//     }

    /**
     * Allows production code to inject a supplier for implicit actions.
     *
     * @param supplier the supplier to use; may be {@code null}
     */
//     public void setImplicitActionSupplier(Supplier<Action> supplier) {
//         this.implicitActionSupplier = supplier;
//     }

    @Test
    void getSaxEventInterpretationContext_returnsSameInstanceCreatedInConstructor() {
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        assertNotNull(ctx, "Interpretation context should not be null");
        SaxEventInterpretationContext second = interpreter.getSaxEventInterpretationContext();
        assertSame(ctx, second, "Subsequent calls must return the identical instance");
    }

    /**
     * -----------------------------------------------------------------------
     *  Simulate a constructor that allowed a null interpretation context.
     *  We achieve this by setting the private field via reflection after
     *  construction.
     * -----------------------------------------------------------------------
     */
    @Test
    void getSaxEventInterpretationContext_returnsNullWhenInterpretationContextIsNull() throws Exception {
        setInterpretationContextViaReflection(interpreter, null);
        SaxEventInterpretationContext ctx = interpreter.getSaxEventInterpretationContext();
        assertNull(ctx, "Getter should return null when the internal context is null");
    }

    /**
     * -----------------------------------------------------------------------
     *  Idempotence – multiple calls must always return the exact same reference.
     * -----------------------------------------------------------------------
     */
    @Test
    void getSaxEventInterpretationContext_idempotence_multipleCalls() {
        SaxEventInterpretationContext first = interpreter.getSaxEventInterpretationContext();
        for (int i = 0; i < 5; i++) {
            SaxEventInterpretationContext subsequent = interpreter.getSaxEventInterpretationContext();
            assertSame(first, subsequent, "All calls must return the same object reference");
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  The returned context must stay unchanged after invoking other public
     *  methods of the interpreter.
     * -----------------------------------------------------------------------
     */
    @Test
    void getSaxEventInterpretationContext_unchangedAfterOtherOperations() {
        SaxEventInterpretationContext original = interpreter.getSaxEventInterpretationContext();
        // Invoke a few public methods that do not touch the interpretation context.
        interpreter.startDocument();
        interpreter.setDocumentLocator(mock(Locator.class));
        interpreter.startElement(mock(StartEvent.class));
        interpreter.characters(mock(BodyEvent.class));
        interpreter.endElement(mock(EndEvent.class));
        SaxEventInterpretationContext afterOps = interpreter.getSaxEventInterpretationContext();
        assertSame(original, afterOps, "Context should remain unchanged after other operations");
    }

    /**
     * -----------------------------------------------------------------------
     *  When the internal interpretation context is null, calling lifecycle
     *  methods must not magically create a new instance – the getter should
     *  continue to return null.
     * -----------------------------------------------------------------------
     */
    @Test
    void getSaxEventInterpretationContext_nullAfterLifecycleEventsWhenContextIsNull() throws Exception {
        setInterpretationContextViaReflection(interpreter, null);
        // Call lifecycle methods.
        interpreter.startDocument();
        interpreter.setDocumentLocator(mock(Locator.class));
        interpreter.startElement(mock(StartEvent.class));
        interpreter.characters(mock(BodyEvent.class));
        interpreter.endElement(mock(EndEvent.class));
        assertNull(interpreter.getSaxEventInterpretationContext(), "Getter should still return null after lifecycle calls when internal context is null");
    }

    /**
     * -----------------------------------------------------------------------
     *  Two distinct interpreter instances must each hold a distinct
     *  {@link SaxEventInterpretationContext} (reference inequality).
     * -----------------------------------------------------------------------
     */
    @Test
    void getSaxEventInterpretationContext_differentInstancesForDifferentConstructors() {
        SaxEventInterpretationContext ctx1 = interpreter.getSaxEventInterpretationContext();
        // Create a second interpreter with a different mock Context.
        Context anotherMockContext = mock(Context.class);
        SaxEventInterpreter interpreter2 = new SaxEventInterpreter(anotherMockContext, mockRuleStore, new ElementPath(), new ArrayList<>());
        SaxEventInterpretationContext ctx2 = interpreter2.getSaxEventInterpretationContext();
        assertNotNull(ctx1);
        assertNotNull(ctx2);
        assertNotSame(ctx1, ctx2, "Each interpreter should have its own distinct interpretation context");
    }

    @Override
    public void startDocument() throws SAXException {
        // Record a dummy start‑document event.
        saxEvents.add(mock(StartEvent.class));
    }

    @Override
    public void setDocumentLocator(Locator locator) {
        // No‑op for the test suite.
    }
}