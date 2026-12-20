package ch.qos.logback.core.joran.spi;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

// @ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_startElement_Test {

//     @Mock
//     Context mockContext;

//     @Mock
    RuleStore mockRuleStore;

//     @Mock
    Locator mockLocator;

    SaxEventInterpreter interpreter;

    protected final String namespaceURI;

    protected final String localName;

    protected final String qName;

    protected final Locator locator;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the interpreter with minimal, non‑null collaborators
        // empty path
        ElementPath initialPath = new ElementPath();
        // no events to play back
//         List<SaxEvent> emptyEventList = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEventList);
        // Ensure the internal action stack is present for the majority of tests
//         interpreter.actionStack = new Stack<>();
    }

    /**
     * Creates a {@link StartEvent} instance via reflection because its constructor
     * is package‑private.
     */
//     private StartEvent buildStartEvent(ElementPath path, String namespaceURI, String localName, String qName, Attributes attributes, Locator locator) throws Exception {
//         Class<?> clazz = Class.forName("ch.qos.logback.core.joran.event.StartEvent");
//         Constructor<?> ctor = clazz.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
//         ctor.setAccessible(true);
//         return (StartEvent) ctor.newInstance(path, namespaceURI, localName, qName, attributes, locator);
//     }

//     private static Stream<Arguments> emptyTagNameProvider() {
//         return Stream.of(Arguments.of("Both localName and qName are null", null, null), Arguments.of("Both localName and qName are empty strings", "", ""));
//     }

    public String getNamespaceURI() {
        return namespaceURI;
    }

    public String getLocalName() {
        return localName;
    }

    public String getQName() {
        return qName;
    }

    public Locator getLocator() {
        return locator;
    }

    /**
     * Verify that {@code startElement(StartEvent)} stores the locator supplied by the
     * {@link StartEvent} and makes it available via {@link SaxEventInterpreter#getLocator()}.
     */
//     @Test
//     void startElement_setsDocumentLocator() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // Build a real StartEvent via reflection because its constructor has
//         // package‑private visibility.
//         // empty attributes
//         Attributes attrs = new AttributesImpl();
//         // empty element path
//         ElementPath eventPath = new ElementPath();
//         Class<?> startEventClass = Class.forName("ch.qos.logback.core.joran.event.StartEvent");
//         Constructor<?> ctor = startEventClass.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
//         ctor.setAccessible(true);
//         Object startEvent = // namespaceURI
//         ctor.// namespaceURI
//         newInstance(// namespaceURI
//         eventPath, // localName
//         "", // qName
//         "testLocal", "testQName", attrs, mockLocator);
//         // ----- WHEN ----------------------------------------------------------
//         interpreter.startElement((StartEvent) startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertSame(mockLocator, interpreter.getLocator(), "The locator from the StartEvent should be stored in the interpreter");
//     }

    /**
     * Verify that a {@code null} locator is handled gracefully.
     */
//     @Test
//     void startElement_withNullLocator_storesNull() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Attributes attrs = new AttributesImpl();
//         ElementPath eventPath = new ElementPath();
//         Class<?> startEventClass = Class.forName("ch.qos.logback.core.joran.event.StartEvent");
//         Constructor<?> ctor = startEventClass.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
//         ctor.setAccessible(true);
//         Object startEvent = ctor.newInstance(eventPath, "", "testLocal", "testQName", attrs, null);
//         // ----- WHEN ----------------------------------------------------------
//         interpreter.startElement((StartEvent) startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertNull(interpreter.getLocator(), "When the StartEvent provides a null locator, the interpreter should store null");
//     }

    /**
     * When a rule matches the element path, the interpreter should obtain the
     * corresponding {@link Action} via {@code getApplicableAction} and push it onto the
     * {@code actionStack}.
     */
//     @Test
//     void testStartElementPushesApplicableAction() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Action mockAction = mock(Action.class);
//         // Spy the interpreter so we can stub getApplicableAction and getTagName
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.actionStack = new Stack<>();
//         // Stub resolution
//         when(spy.getApplicableAction(any(ElementPath.class), any(Attributes.class))).thenReturn(mockAction);
//         when(spy.getTagName(eq("appender"), anyString())).thenReturn("appender");
//         // Build a start event that represents <appender class="..."/>
//         AttributesImpl attrs = new AttributesImpl();
//         attrs.addAttribute("", "class", "class", "CDATA", "ch.qos.logback.core.ConsoleAppender");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "appender", "appender", attrs, mockLocator);
//         // ----- WHEN ----------------------------------------------------------
//         spy.startElement(startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertEquals(1, spy.actionStack.size(), "A matching rule should result in exactly one Action on the stack");
//         assertSame(mockAction, spy.actionStack.peek(), "The Action pushed onto the stack must be the one returned by getApplicableAction");
//         // Verify that the interpreter attempted to start the action
//         verify(spy, times(1)).callBeginAction(eq(mockAction), eq("appender"), eq(attrs));
//     }

    /**
     * If {@code getApplicableAction} returns {@code null}, the interpreter must
     * substitute a {@link NOPAction} and push it onto the stack.
     */
//     @Test
//     void testStartElementUsesNOPActionWhenNoRule() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.actionStack = new Stack<>();
//         // No rule matches – return null
//         when(spy.getApplicableAction(any(ElementPath.class), any(Attributes.class))).thenReturn(null);
//         when(spy.getTagName(eq("unknown"), anyString())).thenReturn("unknown");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "unknown", "unknown", new AttributesImpl(), mockLocator);
//         // ----- WHEN ----------------------------------------------------------
//         spy.startElement(startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertEquals(1, spy.actionStack.size(), "When no rule matches, a single NOPAction must be pushed onto the stack");
//         assertTrue(spy.actionStack.peek() instanceof NOPAction, "The pushed Action should be an instance of NOPAction");
//     }

    /**
     * When the interpreter's {@code skip} field is non‑null and matches the current
     * element path, the element must be ignored and the {@code actionStack} must stay unchanged.
     */
//     @Test
//     void testStartElementHandlesSkipPath() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // Prepare a non‑null skip path that matches the element we are about to process.
//         // For the purpose of this test we set {@code skip} to the *current* copy of the
//         // element path (which is empty before processing). The implementation checks
//         // for equality, therefore the incoming element will be considered a match.
//         interpreter.skip = interpreter.getCopyOfElementPath();
//         interpreter.actionStack = new Stack<>();
//         // baseline size = 1
//         interpreter.actionStack.push(mock(Action.class));
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "skipMe", "skipMe", new AttributesImpl(), mockLocator);
//         // ----- WHEN ----------------------------------------------------------
//         interpreter.startElement(startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertEquals(1, interpreter.actionStack.size(), "When skip matches, no new Action should be pushed onto the stack");
//     }

    /**
     * Verify that a {@code null} {@code Action} stack causes an {@link IllegalStateException}
     * when {@code startElement} tries to push an Action.
     */
//     @Test
//     void testStartElementNullActionStack() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // simulate illegal state
//         interpreter.actionStack = null;
//         // Stub getApplicableAction to return a mock (so we reach the push logic)
//         SaxEventInterpreter spy = spy(interpreter);
//         Action mockAction = mock(Action.class);
//         when(spy.getApplicableAction(any(ElementPath.class), any(Attributes.class))).thenReturn(mockAction);
//         when(spy.getTagName(eq("configuration"), anyString())).thenReturn("configuration");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "configuration", "configuration", new AttributesImpl(), mockLocator);
//         // ----- WHEN / THEN --------------------------------------------------
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> spy.startElement(startEvent), "A null internal actionStack must cause IllegalStateException");
//         assertTrue(ise.getMessage().contains("actionStack"), "Exception message should mention the missing actionStack");
//     }

    /**
     * Verify that a {@code null} {@code RuleStore} causes an {@link IllegalStateException}
     * before any fallback to {@link NOPAction} occurs.
     */
//     @Test
//     void testStartElementNullRuleStore() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // simulate missing rule store using reflection (the field is private)
//         Field rsField = SaxEventInterpreter.class.getDeclaredField("ruleStore");
//         rsField.setAccessible(true);
//         rsField.set(interpreter, null);
//         // Spy to let the real private startElement be executed but we will
//         // cause getApplicableAction to hit the null ruleStore.
//         SaxEventInterpreter spy = spy(interpreter);
//         when(spy.getTagName(eq("appender"), anyString())).thenReturn("appender");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "appender", "appender", new AttributesImpl(), mockLocator);
//         // ----- WHEN / THEN --------------------------------------------------
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> spy.startElement(startEvent), "A null RuleStore must cause IllegalStateException");
//         assertTrue(ise.getMessage().contains("RuleStore"), "Exception message should mention the missing RuleStore");
//     }

    /**
     * Passing a {@code null} {@code StartEvent} must result in a {@link NullPointerException}
     * because the method dereferences the argument immediately.
     */
//     @Test
//     void testStartElementNullEvent() {
//         // ----- WHEN / THEN --------------------------------------------------
//         assertThrows(NullPointerException.class, () -> interpreter.startElement(null), "Calling startElement with null should throw NullPointerException");
//     }

    /**
     * Passing a {@code StartEvent} whose {@code Attributes} are {@code null}
     * must result in a {@link NullPointerException}.
     */
//     @Test
//     void testStartElementNullAttributes() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "appender", "appender", null, mockLocator);
//         // ----- WHEN / THEN --------------------------------------------------
//         assertThrows(NullPointerException.class, () -> interpreter.startElement(startEvent), "A StartEvent with null Attributes should cause NullPointerException");
//     }

    /**
     * Parameterized test for empty or missing tag names.
     * Both {@code localName} and {@code qName} are either {@code null} or empty.
     * The interpreter should reject such input with {@link IllegalArgumentException}.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("emptyTagNameProvider")
//     void testStartElementEmptyTagNames(String description, String localName, String qName) throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", localName, qName, new AttributesImpl(), mockLocator);
//         // Spy to force getTagName to throw the expected exception
//         SaxEventInterpreter spy = spy(interpreter);
//         when(spy.getTagName(eq(localName), eq(qName))).thenThrow(new IllegalArgumentException("Invalid element name"));
//         // ----- WHEN / THEN --------------------------------------------------
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> spy.startElement(startEvent), description);
//         assertTrue(iae.getMessage().contains("Invalid element name"));
//     }

    /**
     * Verify that a namespace URI is ignored for tag‑name resolution and that
     * all attributes are passed unchanged to the resolved {@link Action}.
     */
//     @Test
//     void testStartElementWithNamespaceAndAttributes() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Action mockAction = mock(Action.class);
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.actionStack = new Stack<>();
//         when(spy.getApplicableAction(any(ElementPath.class), any(Attributes.class))).thenReturn(mockAction);
//         when(spy.getTagName(eq("logger"), anyString())).thenReturn("logger");
//         AttributesImpl attrs = new AttributesImpl();
//         attrs.addAttribute("", "level", "level", "CDATA", "DEBUG");
//         attrs.addAttribute("", "name", "name", "CDATA", "myLogger");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "http://example.com/ns", "logger", "ex:logger", attrs, mockLocator);
//         // ----- WHEN ----------------------------------------------------------
//         spy.startElement(startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertEquals(1, spy.actionStack.size(), "One Action must be pushed for the logger element");
//         verify(spy, times(1)).callBeginAction(eq(mockAction), eq("logger"), eq(attrs));
//     }

    /**
     * Ensure that a {@code null} locator does not cause any exception and the interpreter
     * simply retains a {@code null} locator after processing.
     */
//     @Test
//     void testStartElementWhenLocatorIsNull() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.actionStack = new Stack<>();
//         Action mockAction = mock(Action.class);
//         when(spy.getApplicableAction(any(ElementPath.class), any(Attributes.class))).thenReturn(mockAction);
//         when(spy.getTagName(eq("root"), anyString())).thenReturn("root");
//         StartEvent startEvent = buildStartEvent(new ElementPath(), "", "root", "root", new AttributesImpl(), null);
//         // ----- WHEN ----------------------------------------------------------
//         spy.startElement(startEvent);
//         // ----- THEN ----------------------------------------------------------
//         assertNull(spy.getLocator(), "Locator should remain null when the StartEvent provides a null locator");
//         assertEquals(1, spy.actionStack.size(), "Action should still be pushed even when locator is null");
//     }

    /**
     * Process a sequence of three nested start events and verify that the
     * {@code actionStack} reflects the correct hierarchical order.
     */
//     @Test
//     void testStartElementMultipleNestedElements() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         SaxEventInterpreter spy = spy(interpreter);
//         spy.actionStack = new Stack<>();
//         // Prepare three distinct mock actions for the three elements
//         Action configAction = mock(Action.class);
//         Action appenderAction = mock(Action.class);
//         Action encoderAction = mock(Action.class);
//         // Stubbing getApplicableAction to return actions in the order they are called
//         when(spy.getApplicableAction(any(ElementPath.class), any())).thenReturn(configAction, appenderAction, encoderAction);
//         when(spy.getTagName(eq("configuration"), anyString())).thenReturn("configuration");
//         when(spy.getTagName(eq("appender"), anyString())).thenReturn("appender");
//         when(spy.getTagName(eq("encoder"), anyString())).thenReturn("encoder");
//         // Helper to create a start event for a given element name
//         java.util.function.Function<String, StartEvent> creator = name -> {
//             try {
//                 return buildStartEvent(new ElementPath(), "", name, name, new AttributesImpl(), mockLocator);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         };
//         StartEvent cfg = creator.apply("configuration");
//         StartEvent app = creator.apply("appender");
//         StartEvent enc = creator.apply("encoder");
//         // ----- WHEN ----------------------------------------------------------
//         spy.startElement(cfg);
//         spy.startElement(app);
//         spy.startElement(enc);
//         // ----- THEN ----------------------------------------------------------
//         assertEquals(3, spy.actionStack.size(), "Three nested start elements must result in three actions on the stack");
//         // Stack order: top = encoder, then appender, then configuration
//         assertSame(encoderAction, spy.actionStack.peek(), "Top of the stack must be the Action for the deepest element (/configuration/appender/encoder)");
//         spy.actionStack.pop();
//         assertSame(appenderAction, spy.actionStack.peek(), "Second element must correspond to /configuration/appender");
//         spy.actionStack.pop();
//         assertSame(configAction, spy.actionStack.peek(), "Bottom element must correspond to /configuration");
//     }
}