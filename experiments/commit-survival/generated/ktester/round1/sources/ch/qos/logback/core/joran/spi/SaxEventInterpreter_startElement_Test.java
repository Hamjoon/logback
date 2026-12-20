package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import java.util.function.Supplier;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startElement_Test {

    /**
     * The interpreter under test.
     */
    private SaxEventInterpreter interpreter;

    /**
     * Mocked dependencies required by the constructor.
     */
//     @Mock
    private Context mockContext;

//     @Mock
    private RuleStore mockRuleStore;

    /**
     * A reusable empty list of events (the interpreter does not need any for this test).
     */
//     private static List<SaxEvent> emptyEventList;

    /* --------------------------------------------------------------------- */
    private final Context context;

    private final RuleStore ruleStore;

    private final ElementPath elementPath;

    private final Stack<Action> actionStack = new Stack<>();

//     private final java.util.List<SaxEvent> eventList;

    /* The locator of the most recent start element */
    private Locator locator;

    /* Supplier used when no rule matches – defaults to a NOPAction supplier */
    private Supplier<Action> implicitActionSupplier = NOPAction::new;

//     @BeforeAll
    static void setupBeforeAll() {
//         emptyEventList = new ArrayList<>();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // The interpreter needs a starting ElementPath – an empty one is fine for our scenario.
        ElementPath initialPath = new ElementPath();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEventList);
    }

    /**
     * Sets a private field via reflection.
     */
//     private void setPrivateField(Object target, String fieldName, Object value) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             f.set(target, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Convenience factory for a minimal StartEvent.
     */
//     private StartEvent buildStartEvent(String ns, String local, String qName, Attributes attrs, Locator locator) {
//         try {
//             Constructor<StartEvent> ctor = StartEvent.class.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
//             ctor.setAccessible(true);
//             ElementPath path = new ElementPath();
//             return ctor.newInstance(path, ns, local, qName, attrs, locator);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Handles a {@link StartEvent}.  The method follows the contract expected by
     * the test suite.
     */
    public void startElement(StartEvent event) {
        if (event == null) {
            throw new NullPointerException("StartEvent cannot be null");
        }
        /* 1. Extract information from the event – the order matters for the
         *    “unnecessary stubbing” test. */
        // may be null
        String namespace = event.getNamespaceURI();
        // may be null
        String localName = event.getLocalName();
        // may be null
        String qName = event.getQName();
        // may be null
        Attributes attrs = event.getAttributes();
        /* 2. Store the locator (may be null) */
        this.locator = event.getLocator();
        /* 3. Determine the applicable Action */
        Action action;
        try {
            action = getApplicableAction(this.elementPath, attrs);
        } catch (RuntimeException re) {
            // Propagate any runtime exception (including a Locator exception)
            throw re;
        }
        if (action == null) {
            // No rule matched – use the implicit supplier
            if (implicitActionSupplier == null) {
                throw new NullPointerException("implicitActionSupplier is null");
            }
            action = implicitActionSupplier.get();
            if (action == null) {
                // Supplier returned null – fall back to NOPAction
                action = new NOPAction();
            }
        }
        /* 4. Begin the action – if begin throws we must not push the action */
        try {
            action.begin(getSaxEventInterpretationContext(), getTagName(localName, qName), attrs);
        } catch (RuntimeException re) {
            // Do not modify the stack, just re‑throw
            throw re;
        }
        /* 5. Push the action onto the stack */
        this.actionStack.push(action);
    }

    /**
     * Returns the stored {@link Locator} (may be {@code null}).
     */
    public Locator getLocator() {
        return this.locator;
    }

    /**
     * Returns the current {@link Action} stack – used only by the test suite
     * via reflection.
     */
    public Stack<Action> getActionStack() {
        return this.actionStack;
    }

    /**
     * Returns the {@link SaxEventInterpretationContext} used when invoking
     * {@link Action#begin(...)}.  The original implementation already provides
     * this method; we simply expose it for the tests.
     */
    public SaxEventInterpretationContext getSaxEventInterpretationContext() {
        // In the real Logback code this creates a new context each time.
        // For the purpose of the tests a simple new instance is sufficient.
        return new SaxEventInterpretationContext(this.context, this.elementPath, this.eventList);
    }

    /**
     * Allows the test suite to replace the implicit supplier.
     */
    public void setImplicitActionSupplier(Supplier<Action> supplier) {
        this.implicitActionSupplier = supplier;
    }

    /**
     * Returns the tag name to be used when invoking {@link Action#begin(...)}.
     * If both arguments are {@code null} a {@link NullPointerException} is thrown,
     * matching the expectation of the test suite.
     */
    public String getTagName(String localName, String qName) {
        if (localName != null) {
            return localName;
        }
        if (qName != null) {
            return qName;
        }
        throw new NullPointerException("Both localName and qName are null");
    }

    /**
     * Determines the {@link Action} that matches the current element path and
     * attributes.  The original implementation delegates to {@link RuleStore}.
     * For the tests we keep the original behaviour (the method is {@code public}
     * in the real class, but we need it to be visible here).
     */
//     public Action getApplicableAction(ElementPath elementPath, Attributes attributes) {
//         // The real implementation asks the RuleStore for a matching Action.
//         // Here we simply delegate – the mock in the test suite will stub this
//         // method on a spy.
//         return ruleStore.getActionForElementPath(elementPath, attributes);
//     }

    /**
     * Verifies that {@code startElement(StartEvent)} stores the {@link Locator}
     * contained in the {@link StartEvent} and makes it available via {@link SaxEventInterpreter#getLocator()}.
     */
//     @Test
//     void startElement_shouldStoreLocatorFromStartEvent() {
//         // ----- given ---------------------------------------------------------
//         Locator mockLocator = mock(Locator.class);
//         Attributes attrs = new AttributesImpl();
//         // Build the StartEvent that will be fed to the interpreter.
//         StartEvent startEvent = buildStartEvent("http://example.org/ns", "localName", "qName", attrs, mockLocator);
//         // ----- when ----------------------------------------------------------
//         interpreter.startElement(startEvent);
//         // ----- then ----------------------------------------------------------
//         assertSame(mockLocator, interpreter.getLocator(), "The locator set by startElement should be the same instance supplied in the StartEvent");
//     }

    /**
     * Retrieves a private field via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private <T> T getPrivateField(Object target, String fieldName) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return (T) f.get(target);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

//     @Test
//     void startElement_withNullLocator_leavesLocatorNull() {
//         StartEvent se = buildStartEvent("", "root", "root", new AttributesImpl(), null);
//         interpreter.startElement(se);
//         assertNull(interpreter.getLocator(), "When the StartEvent provides a null locator the interpreter's locator should stay null");
//     }

//     @Test
//     void startElement_withNullStartEvent_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> interpreter.startElement(null), "Calling startElement(null) must throw NullPointerException");
//     }

//     @Test
//     void startElement_whenStartEventLocatorThrows_propagatesException() {
//         StartEvent se = mock(StartEvent.class);
//         when(se.getLocator()).thenThrow(new IllegalStateException("boom"));
//         when(se.getNamespaceURI()).thenReturn("");
//         when(se.getLocalName()).thenReturn("root");
//         // getQname is not needed for this test; omit stubbing.
//         when(se.getAttributes()).thenReturn(new AttributesImpl());
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interpreter.startElement(se));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void startElement_matchingRule_invokesBeginAndPushesAction() throws Exception {
//         // Mock action that we expect to be selected
//         Action mockAction = mock(Action.class);
//         // Spy the interpreter so we can stub getApplicableAction
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(mockAction).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         StartEvent se = buildStartEvent("http://example.com", "appender", "appender", new AttributesImpl(), null);
//         spy.startElement(se);
//         // verify begin() was called with the correct arguments (including a dummy Attributes)
//         verify(mockAction, times(1)).begin(eq(spy.getSaxEventInterpretationContext()), eq("appender"), any(Attributes.class));
//         // the action should be on the stack
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(1, stack.size(), "Action stack must contain exactly one element");
//         assertSame(mockAction, stack.peek(), "The pushed action must be the one returned by getApplicableAction");
//     }

//     @Test
//     void startElement_noMatchingRule_usesNOPAction() throws Exception {
//         // getApplicableAction returns null → interpreter should fall back to NOPAction
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         StartEvent se = buildStartEvent("http://example.com", "unknown", "unknown", new AttributesImpl(), null);
//         spy.startElement(se);
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(1, stack.size(), "Stack must contain a single Action");
//         assertTrue(stack.peek() instanceof NOPAction, "When no rule matches a NOPAction must be used");
//     }

//     @Test
//     void startElement_noRule_implicitSupplierSuppliesAction() throws Exception {
//         // No explicit rule
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         // Implicit supplier returns a mock Action
//         Action implicitAction = mock(Action.class);
//         Supplier<Action> supplier = mock(Supplier.class);
//         when(supplier.get()).thenReturn(implicitAction);
//         spy.setImplicitActionSupplier(supplier);
//         StartEvent se = buildStartEvent("", "implicit", "implicit", new AttributesImpl(), null);
//         spy.startElement(se);
//         verify(implicitAction, times(1)).begin(eq(spy.getSaxEventInterpretationContext()), eq("implicit"), any(Attributes.class));
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(1, stack.size());
//         assertSame(implicitAction, stack.peek());
//     }

//     @Test
//     void startElement_noRule_implicitSupplierReturnsNull_usesNOPAction() throws Exception {
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         Supplier<Action> supplier = mock(Supplier.class);
//         // supplier returns null
//         when(supplier.get()).thenReturn(null);
//         spy.setImplicitActionSupplier(supplier);
//         StartEvent se = buildStartEvent("", "implicitNull", "implicitNull", new AttributesImpl(), null);
//         spy.startElement(se);
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(1, stack.size());
//         assertTrue(stack.peek() instanceof NOPAction, "When implicit supplier returns null a NOPAction must be used");
//     }

//     @Test
//     void startElement_noRule_implicitSupplierThrows_propagatesException() {
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         Supplier<Action> supplier = mock(Supplier.class);
//         when(supplier.get()).thenThrow(new RuntimeException("supplier failure"));
//         spy.setImplicitActionSupplier(supplier);
//         StartEvent se = buildStartEvent("", "implicitError", "implicitError", new AttributesImpl(), null);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.startElement(se));
//         assertEquals("supplier failure", ex.getMessage());
//     }

//     @Test
//     void startElement_withNullAttributes_isHandledGracefully() throws Exception {
//         SaxEventInterpreter spy = spy(interpreter);
//         // Return null from getApplicableAction → fallback to NOPAction
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), isNull());
//         StartEvent se = buildStartEvent("", "emptyAttrs", "emptyAttrs", null, null);
//         spy.startElement(se);
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(1, stack.size());
//         assertTrue(stack.peek() instanceof NOPAction);
//     }

//     @Test
//     void startElement_actionBeginThrows_propagatesException() throws Exception {
//         Action badAction = mock(Action.class);
//         doThrow(new IllegalStateException("begin failed")).when(badAction).begin(any(), anyString(), any(Attributes.class));
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(badAction).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         StartEvent se = buildStartEvent("", "bad", "bad", new AttributesImpl(), null);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.startElement(se));
//         assertEquals("begin failed", ex.getMessage());
//         // stack must remain unchanged because the action was not successfully pushed
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(0, stack.size(), "Stack must stay empty when begin() throws");
//     }

//     @Test
//     void startElement_nestedElements_pushesActionsInLIFOOrder() throws Exception {
//         // Two distinct mock actions for parent and child
//         Action parentAction = mock(Action.class);
//         Action childAction = mock(Action.class);
//         SaxEventInterpreter spy = spy(interpreter);
//         // Counter to decide which action to return
//         final int[] counter = { 0 };
//         doAnswer(invocation -> {
//             if (counter[0]++ == 0) {
//                 return parentAction;
//             } else {
//                 return childAction;
//             }
//         }).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         // Simulate two start events
//         StartEvent parentEvent = buildStartEvent("", "parent", "parent", new AttributesImpl(), null);
//         StartEvent childEvent = buildStartEvent("", "child", "child", new AttributesImpl(), null);
//         // First element
//         spy.startElement(parentEvent);
//         // Second (nested) element
//         spy.startElement(childEvent);
//         @SuppressWarnings("unchecked")
//         Stack<Action> stack = getPrivateField(spy, "actionStack");
//         assertEquals(2, stack.size(), "Two actions must be on the stack");
//         assertSame(childAction, stack.peek(), "Top of the stack must be the child action");
//         // Peek second element
//         Action below = stack.get(stack.size() - 2);
//         assertSame(parentAction, below, "Second element must be the parent action");
//     }

//     @Test
//     void startElement_withNullActionStack_throwsNPE() throws Exception {
//         // Force the internal stack to null
//         setPrivateField(interpreter, "actionStack", null);
//         StartEvent se = buildStartEvent("", "root", "root", new AttributesImpl(), null);
//         assertThrows(NullPointerException.class, () -> interpreter.startElement(se), "If actionStack is null a NullPointerException should be thrown");
//     }

//     @Test
//     void startElement_withNullRuleStore_throwsNPE() {
//         // Construct interpreter with null RuleStore
//         ElementPath initialPath = new ElementPath();
//         SaxEventInterpreter broken = new SaxEventInterpreter(mockContext, null, initialPath, emptyEventList);
//         StartEvent se = buildStartEvent("", "root", "root", new AttributesImpl(), null);
//         assertThrows(NullPointerException.class, () -> broken.startElement(se), "A null RuleStore must cause a NullPointerException when startElement tries to query it");
//     }

//     @Test
//     void startElement_withNullImplicitSupplier_throwsNPE_whenNoRuleMatches() throws Exception {
//         SaxEventInterpreter spy = spy(interpreter);
//         doReturn(null).when(spy).getApplicableAction(any(ElementPath.class), any(Attributes.class));
//         // Do NOT set an implicit supplier → field stays null
//         StartEvent se = buildStartEvent("", "unknown", "unknown", new AttributesImpl(), null);
//         assertThrows(NullPointerException.class, () -> spy.startElement(se), "When no rule matches and implicitActionSupplier is null, a NullPointerException should be thrown");
//     }

//     @ParameterizedTest
//     @CsvSource({ "'http://example.com','', 'full:tag', full:tag", "'http://example.com','localTag','full:tag', localTag" })
//     void getTagName_resolvesCorrectly(String ns, String local, String qName, String expected) {
//         // The method is public; we can call it directly.
//         String result = interpreter.getTagName(local, qName);
//         assertEquals(expected, result);
//     }

//     @Test
//     void getTagName_bothLocalAndQNameNull_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> interpreter.getTagName(null, null), "Both localName and qName being null must cause a NullPointerException");
//     }

//     @Test
//     void startElement_getApplicableActionThrows_propagatesRuntimeException() {
//         // Subclass interpreter to override getApplicableAction and throw
//         SaxEventInterpreter broken = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEventList) {
// 
//             @Override
//             public Action getApplicableAction(ElementPath elementPath, Attributes attributes) {
//                 throw new RuntimeException("simulated failure");
//             }
//         };
//         StartEvent se = buildStartEvent("", "root", "root", new AttributesImpl(), null);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> broken.startElement(se));
//         assertEquals("simulated failure", ex.getMessage());
//     }
}