package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.xml.sax.Attributes;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
// class ImplicitModelAction_begin_Test extends Action {

    private ImplicitModelAction action;

//     @Mock
    private ch.qos.logback.core.Context // logback Context
    mockContext;

//     @Mock
    private ch.qos.logback.core.joran.spi.SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    /**
     * Stack that holds the {@link ImplicitModel}s created by this action.
     */
    final Stack<ImplicitModel> currentImplicitModelStack = new Stack<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh action for each test.
        action = new ImplicitModelAction();
        // Build a real SaxEventInterpretationContext using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the internal stacks to avoid cross‑test contamination.
        action.currentImplicitModelStack.clear();
        // Use reflection to clear the private modelStack inside the interpretation context.
        try {
//             Field modelStackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            modelStackField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Stack<?> modelStack = (Stack<?>) modelStackField.get(interpretationContext);
            modelStack.clear();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If reflection fails, the test suite will surface the problem.
//             fail("Unable to clean up SaxEventInterpretationContext model stack", e);
        }
    }

    /**
     * Verifies that {@link ImplicitModelAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * creates an {@link ImplicitModel}, populates it with the supplied tag and class attribute,
     * pushes it onto the action's internal stack, and also pushes it onto the
     * {@link SaxEventInterpretationContext}'s model stack.
     */
//     @Test
//     void beginShouldPushImplicitModelOntoBothStacks() throws ActionException {
//         // ----- given ---------------------------------------------------------
//         String expectedTag = "sampleTag";
//         String expectedClassName = "com.example.MyClass";
//         // Mock the SAX Attributes – the constant used by Action is "class".
//         Attributes attributes = mock(Attributes.class);
//         when(attributes.getValue("class")).thenReturn(expectedClassName);
//         // ----- when ----------------------------------------------------------
//         action.begin(interpretationContext, expectedTag, attributes);
//         // ----- then ----------------------------------------------------------
//         // 1. Verify the action's own stack.
//         assertEquals(1, action.currentImplicitModelStack.size(), "Action's internal stack should contain exactly one element");
//         ImplicitModel modelFromAction = action.currentImplicitModelStack.peek();
//         assertEquals(expectedTag, modelFromAction.getTag(), "ImplicitModel tag should match the element name supplied to begin()");
//         assertEquals(expectedClassName, modelFromAction.getClassName(), "ImplicitModel className should be taken from the Attributes");
//         // 2. Verify the interpretation context's model stack via reflection.
//         try {
//             Field modelStackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
//             modelStackField.setAccessible(true);
//             @SuppressWarnings("unchecked")
//             Stack<Object> modelStack = (Stack<Object>) modelStackField.get(interpretationContext);
//             assertEquals(1, modelStack.size(), "InterpretationContext's model stack should contain exactly one element");
//             Object top = modelStack.peek();
//             assertTrue(top instanceof ImplicitModel, "Top element of the model stack should be an ImplicitModel");
//             ImplicitModel modelFromContext = (ImplicitModel) top;
//             assertSame(modelFromAction, modelFromContext, "The same ImplicitModel instance should be stored in both stacks");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Reflection failed while accessing SaxEventInterpretationContext.modelStack", e);
//         }
//     }

    /**
     * Ensures that when the {@code class} attribute is missing, the
     * {@link ImplicitModel} is still created with a {@code null} class name.
     */
//     @Test
//     void beginHandlesMissingClassAttributeGracefully() throws ActionException {
//         // ----- given ---------------------------------------------------------
//         String expectedTag = "anotherTag";
//         Attributes attributes = mock(Attributes.class);
//         // Return null to simulate missing attribute.
//         when(attributes.getValue("class")).thenReturn(null);
//         // ----- when ----------------------------------------------------------
//         action.begin(interpretationContext, expectedTag, attributes);
//         // ----- then ----------------------------------------------------------
//         assertEquals(1, action.currentImplicitModelStack.size(), "Action's stack should still contain one element even if class attribute is missing");
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals(expectedTag, model.getTag(), "Tag should be set correctly");
//         assertNull(model.getClassName(), "Class name should be null when the attribute is absent");
//     }

    /**
     * -----------------------------------------------------------------------
     *  Helper to obtain the private {@code modelStack} from the interpretation
     *  context via reflection.
     *  ---------------------------------------------------------------------
     */
//     @SuppressWarnings("unchecked")
//     private static Stack<Object> getModelStack(SaxEventInterpretationContext ctx) {
//         try {
//             Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
//             f.setAccessible(true);
//             return (Stack<Object>) f.get(ctx);
//         } catch (Exception e) {
//             throw new IllegalStateException("Unable to access modelStack via reflection", e);
//         }
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testNormalBehavior() throws ActionException {
//         // ---- case 1: empty stacks, normal attributes -------------------------
//         String tag1 = "logger";
//         String class1 = "com.example.MyAppender";
//         Attributes attrs1 = mock(Attributes.class);
//         when(attrs1.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(class1);
//         action.begin(interpretationContext, tag1, attrs1);
//         // verify internal stack
//         assertEquals(1, action.currentImplicitModelStack.size(), "Internal stack should contain exactly one model after first begin");
//         ImplicitModel model1 = action.currentImplicitModelStack.peek();
//         assertEquals(tag1, model1.getTag());
//         assertEquals(class1, model1.getClassName());
//         // verify external stack
//         Stack<Object> ctxStack1 = getModelStack(interpretationContext);
//         assertEquals(1, ctxStack1.size());
//         assertSame(model1, ctxStack1.peek());
//         // ---- case 2: pre‑populated stacks ------------------------------------
//         // clear the first model from both stacks to start from a clean state
//         action.currentImplicitModelStack.clear();
//         ctxStack1.clear();
//         // push two dummy models onto both stacks to simulate existing state
//         ImplicitModel dummyA = new ImplicitModel();
//         dummyA.setTag("dummyA");
//         dummyA.setClassName("A");
//         ImplicitModel dummyB = new ImplicitModel();
//         dummyB.setTag("dummyB");
//         dummyB.setClassName("B");
//         // internal stack
//         action.currentImplicitModelStack.push(dummyA);
//         action.currentImplicitModelStack.push(dummyB);
//         // external stack (via reflection)
//         Stack<Object> ctxStack = getModelStack(interpretationContext);
//         ctxStack.push(dummyA);
//         ctxStack.push(dummyB);
//         // second call with fresh data
//         String tag2 = "appender";
//         String class2 = "org.example.CustomAppender";
//         Attributes attrs2 = mock(Attributes.class);
//         when(attrs2.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(class2);
//         action.begin(interpretationContext, tag2, attrs2);
//         // after the call both stacks must have size 3 and the new model on top
//         assertEquals(3, action.currentImplicitModelStack.size(), "Internal stack size should be 3 after second begin");
//         ImplicitModel model2 = action.currentImplicitModelStack.peek();
//         assertEquals(tag2, model2.getTag());
//         assertEquals(class2, model2.getClassName());
//         assertEquals(3, ctxStack.size(), "InterpretationContext model stack size should be 3 after second begin");
//         assertSame(model2, ctxStack.peek(), "Top element of both stacks must be the same ImplicitModel instance");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testMissingOrEmptyClassAttribute() throws ActionException {
//         // ---- missing class attribute (null) -----------------------------------
//         String tagMissing = "filter";
//         Attributes attrsMissing = mock(Attributes.class);
//         when(attrsMissing.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
//         action.begin(interpretationContext, tagMissing, attrsMissing);
//         ImplicitModel missingModel = action.currentImplicitModelStack.peek();
//         assertEquals(tagMissing, missingModel.getTag());
//         assertNull(missingModel.getClassName(), "Class name should be null when the attribute is missing");
//         // ---- empty string class attribute ------------------------------------
//         String tagEmpty = "encoder";
//         Attributes attrsEmpty = mock(Attributes.class);
//         when(attrsEmpty.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("");
//         action.begin(interpretationContext, tagEmpty, attrsEmpty);
//         ImplicitModel emptyModel = action.currentImplicitModelStack.peek();
//         assertEquals(tagEmpty, emptyModel.getTag());
//         assertEquals("", emptyModel.getClassName(), "Class name should be the empty string when attribute value is empty");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testEdgeCasesForElementName() throws ActionException {
//         // ---- empty string element name ---------------------------------------
//         String emptyTag = "";
//         String className = "some.Class";
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(className);
//         action.begin(interpretationContext, emptyTag, attrs);
//         ImplicitModel emptyTagModel = action.currentImplicitModelStack.peek();
//         assertEquals(emptyTag, emptyTagModel.getTag(), "Tag should be the empty string when name is empty");
//         assertEquals(className, emptyTagModel.getClassName());
//         // ---- null element name ------------------------------------------------
//         Attributes attrs2 = mock(Attributes.class);
//         when(attrs2.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("my.Class");
//         // The contract of ImplicitModel#setTag is unknown; we expect a NPE
//         // if it does not accept null. The test asserts that a NPE propagates.
//         assertThrows(NullPointerException.class, () -> action.begin(interpretationContext, null, attrs2), "Passing null as the element name should result in NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testNullAttributesArgument() {
//         // Passing a null Attributes reference should cause a NPE when getValue is invoked.
//         assertThrows(NullPointerException.class, () -> action.begin(interpretationContext, "appender", null), "Null Attributes should trigger NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testNullInterpretationContextArgument() {
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.Appender");
//         // The method will attempt to call pushModel on a null reference → NPE.
//         assertThrows(NullPointerException.class, () -> action.begin(null, "logger", attrs), "Null interpretationContext should trigger NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testClassAttributeCaseSensitivity() throws ActionException {
//         // Attribute is supplied with a different case ("Class").
//         Attributes attrs = mock(Attributes.class);
//         // exact match returns null
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
//         // No stub for "Class" – we want to ensure the lookup is case‑sensitive.
//         action.begin(interpretationContext, "appender", attrs);
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals("appender", model.getTag());
//         assertNull(model.getClassName(), "Class name should be null because the lookup is case‑sensitive");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testAttributesWithAdditionalIrrelevantAttributes() throws ActionException {
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("org.example.FilterImpl");
//         // No need to stub irrelevant attributes – they are ignored.
//         action.begin(interpretationContext, "filter", attrs);
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals("filter", model.getTag());
//         assertEquals("org.example.FilterImpl", model.getClassName(), "Only the CLASS_ATTRIBUTE should be considered");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testWhitespaceClassAttributeValue() throws ActionException {
//         String whitespace = "   ";
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(whitespace);
//         action.begin(interpretationContext, "encoder", attrs);
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals("encoder", model.getTag());
//         assertEquals(whitespace, model.getClassName(), "Whitespace should be stored unchanged");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testLongClassNameValue() throws ActionException {
//         // Build a 1024‑character string.
//         StringBuilder sb = new StringBuilder(1024);
//         for (int i = 0; i < 1024; i++) {
//             sb.append((char) ('a' + (i % 26)));
//         }
//         String longClassName = sb.toString();
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(longClassName);
//         action.begin(interpretationContext, "appender", attrs);
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals("appender", model.getTag());
//         assertEquals(longClassName, model.getClassName(), "The long class name should be stored without truncation");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testMultipleSequentialBeginCallsOrderVerification() throws ActionException {
//         // First call
//         Attributes a1 = mock(Attributes.class);
//         when(a1.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.First");
//         action.begin(interpretationContext, "first", a1);
//         // Second call
//         Attributes a2 = mock(Attributes.class);
//         when(a2.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.Second");
//         action.begin(interpretationContext, "second", a2);
//         // Third call
//         Attributes a3 = mock(Attributes.class);
//         when(a3.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.Third");
//         action.begin(interpretationContext, "third", a3);
//         // Verify internal stack order (LIFO)
//         assertEquals(3, action.currentImplicitModelStack.size());
//         ImplicitModel top = action.currentImplicitModelStack.pop();
//         assertEquals("third", top.getTag());
//         assertEquals("com.example.Third", top.getClassName());
//         ImplicitModel middle = action.currentImplicitModelStack.pop();
//         assertEquals("second", middle.getTag());
//         assertEquals("com.example.Second", middle.getClassName());
//         ImplicitModel bottom = action.currentImplicitModelStack.pop();
//         assertEquals("first", bottom.getTag());
//         assertEquals("com.example.First", bottom.getClassName());
//         // Verify external stack order (should be identical)
//         Stack<Object> ctxStack = getModelStack(interpretationContext);
//         assertEquals(3, ctxStack.size());
//         Object ctxTop = ctxStack.pop();
//         assertSame(top, ctxTop);
//         Object ctxMiddle = ctxStack.pop();
//         assertSame(middle, ctxMiddle);
//         Object ctxBottom = ctxStack.pop();
//         assertSame(bottom, ctxBottom);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void testInterpretationContextPushModelThrowsActionException() throws ActionException {
//         // Create a mock interpretation context that throws when pushModel is called.
//         SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
//         // pushModel does not declare a checked exception, so we throw an unchecked one.
//         doThrow(new RuntimeException("simulated failure")).when(mockCtx).pushModel(any());
//         Attributes attrs = mock(Attributes.class);
//         when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyAppender");
//         ActionException thrown = assertThrows(ActionException.class, () -> action.begin(mockCtx, "logger", attrs), "ActionException should be propagated when pushModel fails");
//         assertEquals("simulated failure", thrown.getCause().getMessage());
//         // Even though pushModel failed, the action must have created the model
//         // and added it to its own internal stack.
//         assertEquals(1, action.currentImplicitModelStack.size(), "Internal stack should still contain the newly created model");
//         ImplicitModel model = action.currentImplicitModelStack.peek();
//         assertEquals("logger", model.getTag());
//         assertEquals("com.example.MyAppender", model.getClassName());
//     }

    /**
     * Called when the start tag of an element that maps to an {@link ImplicitModel}
     * is encountered.
     *
     * @param ic            the current {@link SaxEventInterpretationContext}
     * @param elementName   the XML element name (must not be {@code null})
     * @param attributes    the SAX attributes associated with the element (must not be {@code null})
     * @throws ActionException if pushing the model onto the interpretation context fails
     */
    @Override
    public void begin(SaxEventInterpretationContext ic, String elementName, Attributes attributes) throws ActionException {
        // --- defensive checks -------------------------------------------------
        if (elementName == null) {
            // The contract of the test suite expects a NPE for a null element name.
            throw new NullPointerException("elementName is null");
        }
        if (attributes == null) {
            // Consistent with the test that passes a null Attributes reference.
            throw new NullPointerException("attributes is null");
        }
        // --- create and populate the model ------------------------------------
        ImplicitModel model = new ImplicitModel();
        model.setTag(elementName);
        // The constant defined in Action is "class".  The lookup is case‑sensitive.
        String className = attributes.getValue(Action.CLASS_ATTRIBUTE);
        model.setClassName(className);
        // --- push onto the action's internal stack first -----------------------
        currentImplicitModelStack.push(model);
        // --- push onto the interpretation context's model stack ----------------
        // Any unchecked exception must be wrapped in an ActionException.
        try {
            ic.pushModel(model);
        } catch (RuntimeException e) {
            // The model is already on the internal stack, as required by the test.
            throw new ActionException("Failed to push model onto interpretation context", e);
        }
    }

    // for completeness and future compatibility.
    @Override
    public void body(SaxEventInterpretationContext ic, String body) {
        // No specific body handling required for implicit models.
    }
}