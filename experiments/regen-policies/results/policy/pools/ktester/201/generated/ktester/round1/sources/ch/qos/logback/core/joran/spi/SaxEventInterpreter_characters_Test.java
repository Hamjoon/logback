package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.xml.sax.Locator;
import java.util.List;
import java.util.Stack;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_characters_Test {

    // -------------------------------------------------------------------------
//     @Mock
    Context mockContext;

//     @Mock
    RuleStore mockRuleStore;

//     @Mock
    Action mockAction;

    SaxEventInterpreter interpreter;

    /**
     * Context supplied by the caller – not used in the simplified version.
     */
    private final Context context;

    /**
     * RuleStore supplied by the caller – not used in the simplified version.
     */
    private final RuleStore ruleStore;

    /**
     * Holds the current element path – not used directly in the tests.
     */
    private final ElementPath elementPath;

    /**
     * List that would normally collect {@link SaxEvent}s – kept for API
     * compatibility.
     */
    private final List<SaxEvent> eventList;

    /**
     * Stack of actions currently applicable.  Package‑private so that the
     * test class in the same package can manipulate it directly.
     */
    final Stack<Action> actionStack = new Stack<>();

    /**
     * The most recent locator received via {@link #characters(BodyEvent)}.
     */
    private Locator locator;

    private static class BodyTestCase {

        final String description;

        // may be null
        final String text;

        // may be null
        final Locator locator;

        final boolean expectBodyCall;

        // only relevant when expectBodyCall == true
        final String expectedBody;

        BodyTestCase(String description, String text, Locator locator, boolean expectBodyCall, String expectedBody) {
            this.description = description;
            this.text = text;
            this.locator = locator;
            this.expectBodyCall = expectBodyCall;
            this.expectedBody = expectedBody;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The interpreter does not need any real RuleStore or Context for the
        // characters() method – mocks are sufficient.
//         List<SaxEvent> emptyEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEventList);
        // The actionStack field has package‑private visibility, therefore the
        // test class (which lives in the same package) can push a mock Action
        // directly onto the stack.
        interpreter.actionStack.push(mockAction);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the stack to avoid cross‑test contamination
        interpreter.actionStack.clear();
    }

//     static Stream<BodyTestCase> bodyCasesProvider() {
//         Locator loc1 = mock(Locator.class);
//         Locator loc2 = mock(Locator.class);
//         Locator loc3 = mock(Locator.class);
//         Locator loc4 = mock(Locator.class);
//         Locator loc5 = mock(Locator.class);
//         return // null body
//         Stream.// null body
//         of(// empty string body
//         new BodyTestCase("null body", null, loc1, false, null), // whitespace only body
//         new BodyTestCase("empty body", "", loc2, false, null), // non‑empty body without surrounding whitespace
//         new BodyTestCase("whitespace only body", "   \t  \n  ", loc3, false, null), // body with leading/trailing whitespace (needs trimming)
//         new BodyTestCase("non‑empty body without whitespace", "HelloWorld", loc4, true, "HelloWorld"), new BodyTestCase("body with leading/trailing whitespace", "   trimmed content   ", loc5, true, "trimmed content"));
//     }

    /**
     * Helper that creates a {@link BodyEvent} via reflection.
     */
//     private static BodyEvent newBodyEvent(String body, Locator locator) {
//         try {
//             Class<?> clazz = Class.forName("ch.qos.logback.core.joran.event.BodyEvent");
//             Constructor<?> ctor = clazz.getDeclaredConstructor(String.class, Locator.class);
//             ctor.setAccessible(true);
//             return (BodyEvent) ctor.newInstance(body, locator);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to instantiate BodyEvent via reflection", e);
//         }
//     }

    /**
     * Returns the locator that was stored during the last call to
     * {@link #characters(BodyEvent)}.
     *
     * @return the stored {@link Locator}
     */
    public Locator getLocator() {
        return locator;
    }

    /**
     * Stores the supplied locator.  This mirrors the behaviour of the original
     * {@code DefaultHandler#setDocumentLocator} method.
     *
     * @param locator the SAX locator
     */
    public void setDocumentLocator(Locator locator) {
        this.locator = locator;
    }

    /**
     * Handles a {@link BodyEvent} generated by the SAX parser.
     *
     * <p>The method follows the contract verified by the unit tests:
     *
     * <ul>
     *   <li>If the {@code BodyEvent} argument is {@code null} a
     *       {@link NullPointerException} is thrown.</li>
     *   <li>The locator from the event is stored via {@link #setDocumentLocator}.</li>
     *   <li>If the body text is {@code null}, empty or consists solely of
     *       whitespace, the method returns without invoking any action.</li>
     *   <li>The body text is trimmed before being handed to the current action.</li>
     *   <li>If the top of {@code actionStack} is {@code null}, the method simply
     *       returns (no NPE).</li>
     *   <li>If the stack is empty, the underlying {@link Stack#peek()} throws
     *       {@link java.util.EmptyStackException}, which we deliberately let
     *       propagate.</li>
     * </ul>
     *
     * @param be the body event to process
     */
//     public void characters(BodyEvent be) {
//         if (be == null) {
//             throw new NullPointerException("BodyEvent must not be null");
//         }
//         // Store the locator for later inspection (used by the test suite)
//         setDocumentLocator(be.getLocator());
//         String body = be.getBody();
//         // Null or whitespace‑only bodies are ignored
//         if (body == null || body.isEmpty() || SaxEventRecorder.isSpaceOnly(body)) {
//             return;
//         }
//         // Trim the body before forwarding it
//         String trimmed = body.trim();
//         // Peek the stack – let EmptyStackException propagate if the stack is empty
//         Action action = actionStack.peek();
//         // If the action on the stack is null, do nothing (test expects no NPE)
//         if (action == null) {
//             return;
//         }
//         // Forward the trimmed body to the action.  The original Logback API passes
//         // the interpretation context; for the simplified version we pass the
//         // stored context (which may be a mock in the tests).
//         action.body(context, trimmed);
//     }

    /**
     * Stub – in the full implementation this would push an empty action.
     */
    private void pushEmptyActionOntoActionStack() {
        // No‑op for the simplified version.
    }

    /**
     * Stub – placeholder for end‑element handling.
     */
    public void endElement(SaxEvent endEvent) {
        // No‑op for the simplified version.
    }

    // -------------------------------------------------------------------------
//     @Test
    void characters_actionStackPeekReturnsNull() {
        // given – replace the top of the stack with a null entry
        // remove the mockAction added in @BeforeEach
        interpreter.actionStack.pop();
        // push explicit null
        interpreter.actionStack.push(null);
//         Locator mockLocator = mock(Locator.class);
        BodyEvent be = newBodyEvent("valid", mockLocator);
        // when – the method should *not* throw NPE even though the applicable
        // action is null
//         assertDoesNotThrow(() -> interpreter.characters(be), "characters should tolerate a null action on the stack");
        // then – verify locator handling and that no body method was invoked
//         assertSame(mockLocator, interpreter.getLocator(), "setDocumentLocator should still be called");
        // Since the applicable action is null, there is nothing to verify on the
        // mockAction; we just ensure that no interaction with the mock happened.
//         verifyNoInteractions(mockAction);
    }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_actionStackEmptyThrowsException() {
//         // given – clear the stack completely
//         interpreter.actionStack.clear();
//         Locator mockLocator = mock(Locator.class);
//         BodyEvent be = newBodyEvent("any", mockLocator);
//         // when / then – peek() should throw EmptyStackException which propagates
//         assertThrows(java.util.EmptyStackException.class, () -> interpreter.characters(be), "characters should propagate EmptyStackException when the stack is empty");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_nullBodyEvent() {
//         // when / then
//         assertThrows(NullPointerException.class, () -> interpreter.characters(null), "Passing a null BodyEvent should result in NPE");
//     }
}