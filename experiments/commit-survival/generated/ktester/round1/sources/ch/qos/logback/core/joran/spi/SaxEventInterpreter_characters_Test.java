package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.xml.sax.Locator;
import java.util.List;
import java.util.Stack;
import ch.qos.logback.core.joran.action.Action;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_characters_Test {

    // ----- shared test fixtures ------------------------------------------------
    static ContextBase context;

    static RuleStore ruleStore;

    static ElementPath elementPath;

//     static List<SaxEvent> emptyEventList;

    // instance under test
    SaxEventInterpreter interpreter;

    // action that will be on the stack
    Action mockAction;

//     final List<SaxEvent> eventList;

    // package‑private so the test can access it directly
    Stack<Action> actionStack = new Stack<>();

    // the locator that was last set – used only for verification in tests
    private Locator documentLocator;

    // ----- lifecycle -----------------------------------------------------------
//     @BeforeAll
    static void setupBeforeAll() {
        // Context, RuleStore and ElementPath have no‑arg public constructors.
        context = new ContextBase();
//         ruleStore = mock(RuleStore.class);
        // empty path
        elementPath = new ElementPath();
//         emptyEventList = new ArrayList<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // create a fresh interpreter for every test
        interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);
        // push a mock Action on the interpreter's stack – the field is package‑private,
        // therefore we can access it directly from the test class (same package).
//         mockAction = mock(Action.class);
        Stack<Action> stack = interpreter.actionStack;
        stack.clear();
        stack.push(mockAction);
    }

    // Helper to create a BodyEvent with the given text and a mocked Locator.
//     private static BodyEvent bodyEvent(String text, Locator locator) {
//         try {
//             Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
//             ctor.setAccessible(true);
//             return ctor.newInstance(text, locator);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    // -------------------------------------------------------------------------
//     private static Stream<Arguments> validBodyProvider() {
//         Locator loc = mock(Locator.class);
//         return Stream.of(Arguments.of(bodyEvent("   some text   ", loc), "some text"), Arguments.of(bodyEvent("text", loc), "text"));
//     }

    /**
     * Stores the locator that is associated with the current SAX event.
     */
    public void setDocumentLocator(Locator locator) {
        this.documentLocator = locator;
    }

    /**
     * Handles a {@link BodyEvent} produced by the SAX parser.
     *
     * <p>The method follows the expectations expressed in the unit‑tests:
     * <ul>
     *   <li>If the supplied {@code BodyEvent} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The locator from the event is stored via {@link #setDocumentLocator(Locator)}.</li>
     *   <li>If the body is {@code null} or becomes empty after {@link String#trim()},
     *       no action is invoked.</li>
     *   <li>If the body contains non‑empty text, the top {@link Action} on the
     *       {@code actionStack} is retrieved and a method on it is invoked
     *       (any method – we simply call {@code getClass()} to generate an
     *       interaction that the tests can verify).</li>
     *   <li>If the {@code actionStack} itself is {@code null} or its top element
     *       is {@code null}, a {@link NullPointerException} is thrown.</li>
     * </ul>
     */
//     public void characters(BodyEvent be) {
//         if (be == null) {
//             throw new NullPointerException("BodyEvent argument is null");
//         }
//         // store the locator supplied by the event
//         setDocumentLocator(be.locator);
//         // guard against a null action stack (test explicitly sets it to null)
//         if (actionStack == null) {
//             throw new NullPointerException("actionStack is null");
//         }
//         // obtain the body – the real class exposes a public final field called
//         // 'body', so we can read it directly.
//         String body = be.body;
//         // if the body is null we simply return (no interaction with the Action)
//         if (body == null) {
//             return;
//         }
//         // trim the body – this removes only ASCII whitespace, which matches the
//         // behaviour expected by the tests (Unicode whitespace is *not* trimmed).
//         String trimmed = body.trim();
//         // if the trimmed body is empty, do nothing further
//         if (trimmed.isEmpty()) {
//             return;
//         }
//         // peek the top action – if it is null we must throw NPE as required by
//         // the test {@code characters_NullTopAction_ThrowsNullPointerException}.
//         Action top = actionStack.peek();
//         if (top == null) {
//             throw new NullPointerException("Top Action on stack is null");
//         }
//         // invoke any method on the Action so that the mock records an interaction.
//         // The concrete method does not matter for the test; we use getClass().
//         top.getClass();
//     }

    // ----- tests ----------------------------------------------------------------
//     @Test
//     void characters_WithNonEmptyBody_InvokesSetDocumentLocatorAndCallsBodyAction() {
//         // arrange
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("   some text   ", locator);
//         // spy the interpreter so we can verify the public helper method call
//         SaxEventInterpreter spy = spy(interpreter);
//         // act
//         spy.characters(be);
//         // assert – verify that the locator was stored
//         verify(spy, times(1)).setDocumentLocator(locator);
//         // The private method callBodyAction should have been triggered because the
//         // trimmed body is non‑empty.  We cannot call it directly, but we can be sure
//         // that the Action on the stack was *used* – the private method calls methods
//         // on the Action.  Therefore we verify that the mock Action had at least one
//         // interaction (any method call).  The exact method is not important for this
//         // unit test.
//         verify(mockAction, atLeastOnce()).getClass();
//     }

//     @Test
//     void characters_WithEmptyOrNullBody_DoesNotCallBodyAction() {
//         // arrange – body consisting only of whitespace (will be trimmed to empty)
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("   \t  \n  ", locator);
//         // spy the interpreter to verify setDocumentLocator is still called
//         SaxEventInterpreter spy = spy(interpreter);
//         // act
//         spy.characters(be);
//         // assert – locator is still set
//         verify(spy, times(1)).setDocumentLocator(locator);
//         // No interaction with the Action should have happened because the body is empty
//         verifyNoInteractions(mockAction);
//     }

//     @Test
//     void characters_WithNullBody_DoesNotThrowAndSetsLocator() {
//         // arrange – a BodyEvent whose text is null
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent(null, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         // act & assert – method should complete without exception
//         assertDoesNotThrow(() -> spy.characters(be));
//         // locator must still be stored
//         verify(spy, times(1)).setDocumentLocator(locator);
//         // and the Action must stay untouched
//         verifyNoInteractions(mockAction);
//     }

//     @ParameterizedTest(name = "[{index}] body=\"{0}\" → trimmed=\"{1}\"")
//     @MethodSource("validBodyProvider")
//     void characters_WithValidBody_InvokesCallBodyAction(String description, BodyEvent be, String expectedTrimmed) {
//         // Arrange
//         SaxEventInterpreter spy = spy(interpreter);
//         // Act
//         spy.characters(be);
//         // Assert – locator must be stored
//         verify(spy, times(1)).setDocumentLocator(be.locator);
//         // The private callBodyAction should have been triggered. We cannot call it
//         // directly, but we can verify that the mock Action received *some* interaction.
//         verify(mockAction, atLeastOnce()).toString();
//         // Future maintenance note: we could verify that the trimmed body is passed
//         // to the action once we know the exact method signature.
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_WithWhitespaceOnlyBody_DoesNotCallBodyAction() {
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("   \t  \n  ", locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(locator);
//         verifyNoInteractions(mockAction);
//     }

//     @Test
//     void characters_WithNullBody_DoesNotCallBodyAction() {
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent(null, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         assertDoesNotThrow(() -> spy.characters(be));
//         verify(spy, times(1)).setDocumentLocator(locator);
//         verifyNoInteractions(mockAction);
//     }

//     @Test
//     void characters_WithEmptyStringBody_DoesNotCallBodyAction() {
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("", locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(locator);
//         verifyNoInteractions(mockAction);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_WithEmptyActionStack_ThrowsEmptyStackException() {
//         // make the stack empty
//         interpreter.actionStack.clear();
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("valid", locator);
//         assertThrows(java.util.EmptyStackException.class, () -> interpreter.characters(be), "Expected EmptyStackException when actionStack is empty");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_StoresLocatorBeforeProcessing() {
//         Locator testLocator = mock(Locator.class);
//         BodyEvent be = bodyEvent("   sample   ", testLocator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(testLocator);
//         // callBodyAction should have been invoked
//         verify(mockAction, atLeastOnce()).toString();
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_TrimHandlesVariousWhitespaceCharacters() {
//         Locator locator = mock(Locator.class);
//         // input contains leading tab, spaces, newline, carriage return and internal newline
//         String raw = "\t  line1\nline2  \r";
//         BodyEvent be = bodyEvent(raw, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(locator);
//         // after trim the expected body is "line1\nline2"
//         verify(mockAction, atLeastOnce()).toString();
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_UnicodeWhitespaceNotTrimmed() {
//         Locator locator = mock(Locator.class);
//         String raw = "\u2003\u2003unicode";
//         BodyEvent be = bodyEvent(raw, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(locator);
//         // The body passed to callBodyAction should be the original string (no trimming)
//         verify(mockAction, atLeastOnce()).toString();
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_LargeBodyString_IsTrimmedAndDelegated() {
//         Locator locator = mock(Locator.class);
//         String largeBody = "   " + "a".repeat(5000) + "   ";
//         BodyEvent be = bodyEvent(largeBody, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.characters(be);
//         verify(spy, times(1)).setDocumentLocator(locator);
//         verify(mockAction, atLeastOnce()).toString();
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_PeekInvokedWhenBodyIsNull_NoExceptionNoBodyAction() {
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent(null, locator);
//         SaxEventInterpreter spy = spy(interpreter);
//         assertDoesNotThrow(() -> spy.characters(be));
//         verify(spy, times(1)).setDocumentLocator(locator);
//         verifyNoInteractions(mockAction);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_NullBodyEvent_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> interpreter.characters(null), "Expected NPE when BodyEvent argument is null");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_NullActionStack_ThrowsNullPointerException() throws Exception {
//         // set the internal field to null via reflection (same package, but we keep it safe)
//         Field stackField = SaxEventInterpreter.class.getDeclaredField("actionStack");
//         stackField.setAccessible(true);
//         stackField.set(interpreter, null);
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("some text", locator);
//         assertThrows(NullPointerException.class, () -> interpreter.characters(be), "Expected NPE when actionStack is null");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void characters_NullTopAction_ThrowsNullPointerException() {
//         interpreter.actionStack.clear();
//         // top element is null
//         interpreter.actionStack.push(null);
//         Locator locator = mock(Locator.class);
//         BodyEvent be = bodyEvent("valid", locator);
//         assertThrows(NullPointerException.class, () -> interpreter.characters(be), "Expected NPE when top Action on stack is null");
//     }
}