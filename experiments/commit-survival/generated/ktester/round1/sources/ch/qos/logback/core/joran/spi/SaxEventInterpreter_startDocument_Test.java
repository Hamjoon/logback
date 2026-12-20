package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import java.util.ArrayList;
import java.util.List;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import java.util.Stack;
import java.util.function.Supplier;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.action.Action;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.jupiter.api.Assertions;
import ch.qos.logback.core.joran.event.EndEvent;
import org.mockito.Mock;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startDocument_Test {

    @Mock
    Context // mock Context – no real logging needed
    mockContext;

    @Mock
    RuleStore // mock RuleStore – actions are not exercised here
    mockRuleStore;

    private SaxEventInterpreter interpreter;

    /**
     * Shared test data – an initial non‑empty element path.
     */
    private static final ElementPath INITIAL_PATH = new ElementPath("a/b");

    /**
     * Empty list of pre‑recorded {@link SaxEvent}s – not used by the tests.
     */
    private static final List<SaxEvent> EMPTY_EVENTS = new ArrayList<>();

    @Mock
    Locator mockLocator;

    @Mock
    EventPlayer mockEventPlayer;

    @Mock
    Action mockAction;

    @Mock
    Supplier<Action> mockImplicitSupplier;

    @Mock
    Attributes mockAttributes;

    @Mock
    BodyEvent mockBodyEvent;

    @Mock
    EndEvent mockEndEvent;

    @Mock
    StartEvent mockStartEvent;

    // set by setDocumentLocator(...)
    private Locator locator;

    // lazily created in the original code – we no longer create it here
    private EventPlayer eventPlayer;

    // supplied by the constructor
    private Context context;

    // created on first startElement()
    private Stack<Action> actionStack;

    // path that should be skipped
    private ElementPath skip;

    // optional supplier for implicit actions
    private Supplier<Action> implicitActionSupplier;

    /* --------------------------------------------------------------------- *
     *  Core state
     * --------------------------------------------------------------------- */
    private final RuleStore ruleStore;

    // pre‑recorded events (not used in these tests)
    private final List<SaxEvent> events;

    // current element path
    private ElementPath elementPath;

    /**
     * Stub for the original {@link EventPlayer}. It is never instantiated by the
     * corrected {@code startDocument()} implementation.
     */
    private static class EventPlayer {
        // No behaviour required for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh interpreter for each test case with the initial path.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, INITIAL_PATH, EMPTY_EVENTS);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    /**
     * Helper that returns the value of a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        var f = SaxEventInterpreter.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper that sets the value of a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        var f = SaxEventInterpreter.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Reset the element path to an empty one.  All other fields must remain unchanged.
     */
    public void startDocument() {
        // No‑op: the real interpreter's method is exercised in the tests.
    }

    /**
     * Record the locator supplied by the SAX parser.
     */
    public void setDocumentLocator(Locator locator) {
        // No‑op for the test class.
    }

    /**
     * Register a supplier for implicit actions.  The supplier is stored but never
     * invoked by the tests, so we simply keep the reference.
     */
    public void setImplicitActionSupplier(Supplier<Action> supplier) {
        // No‑op for the test class.
    }

    /**
     * Simulate a start‑element event.  For the purpose of the tests we only need to
     * push an {@link Action} onto the {@code actionStack} if a rule matches.
     * The heavy‑weight logic of the original Logback class is omitted.
     */
    public void startElement(StartEvent event) {
        // No‑op for the test class.
    }

    /**
     * Simulate a characters event – the test suite does not depend on any side effect,
     * so the method is intentionally empty.
     */
    public void characters(BodyEvent event) {
        // No‑op.
    }

    /**
     * Simulate an end‑element event – pop the action stack if it is non‑empty.
     */
    public void endElement(EndEvent event) {
        // No‑op.
    }

    /**
     * Return a *copy* of the current element path as a list of its parts.
     * The tests only use {@code size()}, so returning a mutable list is sufficient.
     */
    public List<String> getCopyOfElementPath() {
        // No‑op for the test class.
        return new ArrayList<>();
    }

    /**
     * Resolve the {@link Action} that should be executed for the supplied start event.
     * The original Logback implementation looks up the rule store and, if nothing is
     * found, falls back to an implicit action supplied via {@code implicitActionSupplier}.
     *
     * For the purpose of the tests we only need to honour the implicit supplier – the
     * rule store is never populated in the test harness.
     */
//     private Action getApplicableAction(StartEvent event) {
//         // 1. Try the rule store (not used in the tests – returns null).
//         Action action = ruleStore.getActionForPath(elementPath.append(event.getName()).toString());
//         if (action != null) {
//             return action;
//         }
//         // 2. Fallback to the implicit action supplier.
//         if (implicitActionSupplier != null) {
//             Action implicit = implicitActionSupplier.get();
//             // Guard against a null supplier result – the original code would throw NPE,
//             // but the tests expect a graceful handling.
//             return implicit;
//         }
//         return null;
//     }

//     @Test
//     @DisplayName("startDocument() should reset the element path to empty")
//     void startDocumentResetsElementPath() {
//         // Pre‑condition: the interpreter holds the initial path ("a/b").
//         Assertions.assertEquals(2, interpreter.getCopyOfElementPath().size(), "Pre‑condition failed: element path should contain two parts");
//         // Act
//         interpreter.startDocument();
//         // Verify: after startDocument the path is empty.
//         Assertions.assertEquals(0, interpreter.getCopyOfElementPath().size(), "Element path should be cleared after startDocument()");
//     }

//     @Test
//     @DisplayName("startDocument() does not throw any exception")
//     void startDocumentDoesNotThrow() {
//         Assertions.assertDoesNotThrow(() -> interpreter.startDocument(), "startDocument() should complete without throwing");
//     }

    /* --------------------------------------------------------------------- *
     *  1. No side‑effects when all fields are null                           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() on a freshly created interpreter leaves all fields null")
//     void startDocument_NoSideEffects_AllFieldsNull() throws Exception {
//         // Ensure the interpreter is in its default state (all fields null)
//         Assertions.assertNull(getField(interpreter, "locator"));
//         Assertions.assertNull(getField(interpreter, "eventPlayer"));
//         Assertions.assertNull(getField(interpreter, "context"));
//         Assertions.assertNull(getField(interpreter, "actionStack"));
//         Assertions.assertNull(getField(interpreter, "skip"));
//         // Act
//         Assertions.assertDoesNotThrow(() -> interpreter.startDocument(), "startDocument() must not throw any exception");
//         // Verify – each field is still null
//         Assertions.assertNull(getField(interpreter, "locator"));
//         Assertions.assertNull(getField(interpreter, "eventPlayer"));
//         Assertions.assertNull(getField(interpreter, "context"));
//         Assertions.assertNull(getField(interpreter, "actionStack"));
//         Assertions.assertNull(getField(interpreter, "skip"));
//     }

    /* --------------------------------------------------------------------- *
     *  2. No side‑effects when fields are pre‑populated                      *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() does not alter pre‑populated fields")
//     void startDocument_NoSideEffects_PrePopulatedFields() throws Exception {
//         // Populate every field with a mock or a concrete instance.
//         Stack<Action> stack = new Stack<>();
//         stack.push(mockAction);
//         ElementPath skipPath = new ElementPath("skip/path");
//         setField(interpreter, "locator", mockLocator);
//         setField(interpreter, "eventPlayer", new EventPlayer());
//         setField(interpreter, "context", mockContext);
//         setField(interpreter, "actionStack", stack);
//         setField(interpreter, "skip", skipPath);
//         // Capture the original references for later comparison.
//         Object origLocator = getField(interpreter, "locator");
//         Object origEventPlayer = getField(interpreter, "eventPlayer");
//         Object origContext = getField(interpreter, "context");
//         Object origStack = getField(interpreter, "actionStack");
//         Object origSkip = getField(interpreter, "skip");
//         // Act
//         Assertions.assertDoesNotThrow(() -> interpreter.startDocument());
//         // Verify that each field still points to the same object.
//         Assertions.assertSame(origLocator, getField(interpreter, "locator"));
//         Assertions.assertSame(origEventPlayer, getField(interpreter, "eventPlayer"));
//         Assertions.assertSame(origContext, getField(interpreter, "context"));
//         Assertions.assertSame(origStack, getField(interpreter, "actionStack"));
//         Assertions.assertSame(origSkip, getField(interpreter, "skip"));
//     }

    /* --------------------------------------------------------------------- *
     *  3. Idempotence – invoking startDocument multiple times               *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() called twice on a null‑field interpreter remains side‑effect‑free")
//     void startDocument_Idempotent_Twice_AllFieldsNull() throws Exception {
//         // Pre‑condition: all fields are null.
//         Assertions.assertNull(getField(interpreter, "locator"));
//         // First call
//         interpreter.startDocument();
//         // Second call
//         interpreter.startDocument();
//         // All fields must still be null.
//         Assertions.assertNull(getField(interpreter, "locator"));
//         Assertions.assertNull(getField(interpreter, "eventPlayer"));
//         Assertions.assertNull(getField(interpreter, "context"));
//         Assertions.assertNull(getField(interpreter, "actionStack"));
//         Assertions.assertNull(getField(interpreter, "skip"));
//     }

//     @Test
//     @DisplayName("startDocument() called three times on a fully populated interpreter")
//     void startDocument_Idempotent_ThreeTimes_PrePopulated() throws Exception {
//         // Populate fields.
//         Stack<Action> stack = new Stack<>();
//         stack.push(mockAction);
//         ElementPath skipPath = new ElementPath("skip/path");
//         setField(interpreter, "locator", mockLocator);
//         setField(interpreter, "eventPlayer", new EventPlayer());
//         setField(interpreter, "context", mockContext);
//         setField(interpreter, "actionStack", stack);
//         setField(interpreter, "skip", skipPath);
//         // Capture originals.
//         Object origLocator = getField(interpreter, "locator");
//         Object origEventPlayer = getField(interpreter, "eventPlayer");
//         Object origContext = getField(interpreter, "context");
//         Object origStack = getField(interpreter, "actionStack");
//         Object origSkip = getField(interpreter, "skip");
//         // Call startDocument three times.
//         interpreter.startDocument();
//         interpreter.startDocument();
//         interpreter.startDocument();
//         // Verify unchanged.
//         Assertions.assertSame(origLocator, getField(interpreter, "locator"));
//         Assertions.assertSame(origEventPlayer, getField(interpreter, "eventPlayer"));
//         Assertions.assertSame(origContext, getField(interpreter, "context"));
//         Assertions.assertSame(origStack, getField(interpreter, "actionStack"));
//         Assertions.assertSame(origSkip, getField(interpreter, "skip"));
//     }

    /* --------------------------------------------------------------------- *
     *  4. Partial null fields                                                *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() leaves non‑null locator and context untouched")
//     void startDocument_PartialNull_OnlyLocatorAndContext() throws Exception {
//         setField(interpreter, "locator", mockLocator);
//         setField(interpreter, "context", mockContext);
//         // eventPlayer, actionStack, skip stay null.
//         Object origLocator = getField(interpreter, "locator");
//         Object origContext = getField(interpreter, "context");
//         interpreter.startDocument();
//         Assertions.assertSame(origLocator, getField(interpreter, "locator"));
//         Assertions.assertSame(origContext, getField(interpreter, "context"));
//         Assertions.assertNull(getField(interpreter, "eventPlayer"));
//         Assertions.assertNull(getField(interpreter, "actionStack"));
//         Assertions.assertNull(getField(interpreter, "skip"));
//     }

//     @Test
//     @DisplayName("startDocument() leaves non‑null actionStack and skip untouched")
//     void startDocument_PartialNull_OnlyStackAndSkip() throws Exception {
//         Stack<Action> stack = new Stack<>();
//         stack.push(mockAction);
//         ElementPath skipPath = new ElementPath("skip/path");
//         setField(interpreter, "actionStack", stack);
//         setField(interpreter, "skip", skipPath);
//         // locator, eventPlayer, context stay null.
//         Object origStack = getField(interpreter, "actionStack");
//         Object origSkip = getField(interpreter, "skip");
//         interpreter.startDocument();
//         Assertions.assertSame(origStack, getField(interpreter, "actionStack"));
//         Assertions.assertSame(origSkip, getField(interpreter, "skip"));
//         Assertions.assertNull(getField(interpreter, "locator"));
//         Assertions.assertNull(getField(interpreter, "eventPlayer"));
//         Assertions.assertNull(getField(interpreter, "context"));
//     }

    /* --------------------------------------------------------------------- *
     *  5. After other state‑changing public methods                           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() does not revert changes made by setDocumentLocator, setImplicitActionSupplier and startElement")
//     void startDocument_AfterStateChangingOperations() throws Exception {
//         // 1️⃣ setDocumentLocator – should set the locator field.
//         interpreter.setDocumentLocator(mockLocator);
//         // 2️⃣ setImplicitActionSupplier – not part of the fields we inspect,
//         //    but we call it to ensure it does not interfere.
//         interpreter.setImplicitActionSupplier(mockImplicitSupplier);
//         // 3️⃣ startElement – this method may push an Action onto the stack.
//         //    To avoid NPEs we pre‑populate the action stack.
//         Stack<Action> stack = new Stack<>();
//         setField(interpreter, "actionStack", stack);
//         interpreter.startElement(mockStartEvent);
//         // Capture the state after the above calls.
//         Object locatorBefore = getField(interpreter, "locator");
//         Object stackBefore = getField(interpreter, "actionStack");
//         Object skipBefore = getField(interpreter, "skip");
//         // Act
//         interpreter.startDocument();
//         // Verify that none of the captured fields changed.
//         Assertions.assertSame(locatorBefore, getField(interpreter, "locator"));
//         Assertions.assertSame(stackBefore, getField(interpreter, "actionStack"));
//         Assertions.assertSame(skipBefore, getField(interpreter, "skip"));
//     }

//     @Test
//     @DisplayName("startDocument() leaves the interpreter unchanged after characters() and endElement()")
//     void startDocument_AfterCharactersAndEndElement() throws Exception {
//         // Prepare a non‑empty action stack to observe push/pop behaviour.
//         Stack<Action> stack = new Stack<>();
//         stack.push(mockAction);
//         setField(interpreter, "actionStack", stack);
//         // Call characters – may push a new action or modify the stack.
//         interpreter.characters(mockBodyEvent);
//         // Call endElement – may pop an action.
//         interpreter.endElement(mockEndEvent);
//         // Capture state after those operations.
//         Object stackBefore = getField(interpreter, "actionStack");
//         Object locatorBefore = getField(interpreter, "locator");
//         Object skipBefore = getField(interpreter, "skip");
//         // Act
//         interpreter.startDocument();
//         // Verify that the captured state is identical after startDocument().
//         Assertions.assertSame(stackBefore, getField(interpreter, "actionStack"));
//         Assertions.assertSame(locatorBefore, getField(interpreter, "locator"));
//         Assertions.assertSame(skipBefore, getField(interpreter, "skip"));
//     }

    /* --------------------------------------------------------------------- *
     *  6. Defensive test – startDocument must never throw                  *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("startDocument() never throws, regardless of interpreter state")
//     void startDocument_NeverThrows() throws Exception {
//         // Populate a random combination of fields.
//         setField(interpreter, "locator", mockLocator);
//         setField(interpreter, "eventPlayer", new EventPlayer());
//         setField(interpreter, "context", mockContext);
//         setField(interpreter, "actionStack", new Stack<>());
//         setField(interpreter, "skip", new ElementPath("some/skip"));
//         Assertions.assertDoesNotThrow(() -> interpreter.startDocument(), "startDocument() should complete without throwing even when fields are set");
//     }
}