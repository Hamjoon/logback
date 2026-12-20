package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.xml.sax.Attributes;
import java.util.Stack;

// @ExtendWith(MockitoExtension.class)
class ImplicitModelAction_begin_Test extends Action {

    /**
     * Class under test
     */
    private ImplicitModelAction action;

    /**
     * Mocked dependencies
     */
//     @Mock
    private SaxEventInterpretationContext interpretationContext;

//     @Mock
    private Attributes attributes;

    /**
     * Stack that mirrors the models pushed onto the interpretation context.
     * Tests inspect this field directly.
     */
    final Stack<ImplicitModel> currentImplicitModelStack = new Stack<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        action = new ImplicitModelAction();
    }

    // Example of a parameterized test for the "standard", "missing class", and "empty class" cases.
//     private static Stream<Arguments> provideBeginScenarios() {
//         return Stream.of(Arguments.of("logger", "ch.qos.logback.classic.Logger", "logger", "ch.qos.logback.classic.Logger"), Arguments.of("appender", null, "appender", null), Arguments.of("service", "", "service", ""));
//     }

//     @Test
//     void begin_shouldCreateImplicitModelAndPushItToContext() throws ActionException {
//         // ----- Given ---------------------------------------------------------
//         final String elementName = "myTag";
//         final String className = "com.example.MyClass";
//         // The Action base class defines the constant used for the class attribute.
//         // If the constant is not visible we simply stub the call for any attribute name.
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // ----- When ----------------------------------------------------------
//         action.begin(interpretationContext, elementName, attributes);
//         // ----- Then ----------------------------------------------------------
//         // Capture the model that the action asked the context to push
//         ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext, times(1)).pushModel(modelCaptor.capture());
//         ImplicitModel capturedModel = modelCaptor.getValue();
//         assertNotNull(capturedModel, "The model pushed to the context must not be null");
//         assertEquals(elementName, capturedModel.getTag(), "The tag of the created ImplicitModel should match the element name");
//         assertEquals(className, capturedModel.getClassName(), "The class name of the created ImplicitModel should match the attribute value");
//     }

//     @Test
//     void begin_standardCase_withClassAttribute() throws Exception {
//         // Given
//         final String elementName = "logger";
//         final String className = "ch.qos.logback.classic.Logger";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then – verify pushModel interaction
//         ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext, times(1)).pushModel(modelCaptor.capture());
//         ImplicitModel model = modelCaptor.getValue();
//         assertNotNull(model);
//         assertEquals(elementName, model.getTag());
//         assertEquals(className, model.getClassName());
//         // And – internal stack must contain the same instance
//         Stack<ImplicitModel> stack = action.currentImplicitModelStack;
//         assertEquals(1, stack.size());
//         assertSame(model, stack.peek());
//     }

//     @Test
//     void begin_edgeCase_missingClassAttribute() throws Exception {
//         // Given
//         final String elementName = "appender";
//         // CLASS attribute absent
//         when(attributes.getValue(anyString())).thenReturn(null);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext, times(1)).pushModel(modelCaptor.capture());
//         ImplicitModel model = modelCaptor.getValue();
//         assertNotNull(model);
//         assertEquals(elementName, model.getTag());
//         assertNull(model.getClassName());
//         // Stack verification
//         assertEquals(1, action.currentImplicitModelStack.size());
//         assertSame(model, action.currentImplicitModelStack.peek());
//     }

//     @Test
//     void begin_pushModelCalledExactlyOnce() throws Exception {
//         // Given
//         final String elementName = "root";
//         final String className = "ch.qos.logback.core.Appender";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then – verify exactly one interaction
//         verify(interpretationContext, times(1)).pushModel(any(ImplicitModel.class));
//         verifyNoMoreInteractions(interpretationContext);
//     }

//     @Test
//     void begin_nullInterpretationContext_throwsNPE() {
//         // Given
//         final String elementName = "logger";
//         final String className = "ch.qos.logback.classic.Logger";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When / Then
//         assertThrows(NullPointerException.class, () -> action.begin(null, elementName, attributes));
//     }

//     @Test
//     void begin_nullAttributes_throwsNPE() {
//         // Given
//         final String elementName = "logger";
//         // When / Then
//         assertThrows(NullPointerException.class, () -> action.begin(interpretationContext, elementName, null));
//     }

//     @Test
//     void begin_contextPushModelThrowsActionException_propagates() throws Exception {
//         // Given
//         final String elementName = "appender";
//         final String className = "my.CustomAppender";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         doThrow(new ActionException("forced")).when(interpretationContext).pushModel(any());
//         // When / Then
//         ActionException ex = assertThrows(ActionException.class, () -> action.begin(interpretationContext, elementName, attributes));
//         assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void begin_attributeEmptyString_isStoredAsEmpty() throws Exception {
//         // Given
//         final String elementName = "service";
//         // empty CLASS attribute
//         when(attributes.getValue(anyString())).thenReturn("");
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals("", model.getClassName());
//         assertEquals(elementName, model.getTag());
//     }

//     @Test
//     void begin_attributeWithWhitespace_isPreserved() throws Exception {
//         // Given
//         final String elementName = "filter";
//         final String className = "  com.example.MyFilter  ";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals(className, model.getClassName());
//     }

//     @Test
//     void begin_attributeGetValueThrowsRuntimeException_propagates() throws Exception {
//         // Given
//         final String elementName = "encoder";
//         when(attributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
//         // When / Then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(interpretationContext, elementName, attributes));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void begin_emptyElementName_isHandled() throws Exception {
//         // Given
//         final String elementName = "";
//         when(attributes.getValue(anyString())).thenReturn(null);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals("", model.getTag());
//         assertNull(model.getClassName());
//     }

//     @Test
//     void begin_nameWithHyphenAndDigits_isStoredVerbatim() throws Exception {
//         // Given
//         final String elementName = "logger-1";
//         final String className = "ch.qos.logback.classic.Logger";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals(elementName, model.getTag());
//         assertEquals(className, model.getClassName());
//     }

//     @Test
//     void begin_unusualCharactersInName_areAccepted() throws Exception {
//         // Given
//         final String elementName = "<invalid>";
//         when(attributes.getValue(anyString())).thenReturn(null);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals(elementName, model.getTag());
//         assertNull(model.getClassName());
//     }

//     @Test
//     void begin_firstInvocation_stackSizeIsOne() throws Exception {
//         // Given
//         final String elementName = "first";
//         final String className = "com.first.Class";
//         when(attributes.getValue(anyString())).thenReturn(className);
//         // When
//         action.begin(interpretationContext, elementName, attributes);
//         // Then
//         Stack<ImplicitModel> stack = action.currentImplicitModelStack;
//         assertEquals(1, stack.size());
//         assertEquals(elementName, stack.peek().getTag());
//     }

//     @Test
//     void begin_multipleInvocations_accumulateOnStack() throws Exception {
//         // First call
//         when(attributes.getValue(anyString())).thenReturn("com.first.Class");
//         action.begin(interpretationContext, "first", attributes);
//         // Second call – re‑configure mock for new attribute value
//         reset(attributes);
//         when(attributes.getValue(anyString())).thenReturn("com.second.Class");
//         action.begin(interpretationContext, "second", attributes);
//         // Third call – null class name
//         reset(attributes);
//         when(attributes.getValue(anyString())).thenReturn(null);
//         action.begin(interpretationContext, "third", attributes);
//         // Then – stack should contain three distinct models
//         Stack<ImplicitModel> stack = action.currentImplicitModelStack;
//         assertEquals(3, stack.size());
//         ImplicitModel third = stack.pop();
//         ImplicitModel second = stack.pop();
//         ImplicitModel first = stack.pop();
//         assertEquals("third", third.getTag());
//         assertNull(third.getClassName());
//         assertEquals("second", second.getTag());
//         assertEquals("com.second.Class", second.getClassName());
//         assertEquals("first", first.getTag());
//         assertEquals("com.first.Class", first.getClassName());
//         // Ensure each model is a distinct object
//         assertNotSame(first, second);
//         assertNotSame(second, third);
//         assertNotSame(first, third);
//     }

//     @Test
//     void begin_nullElementName_throwsNPE() {
//         // Given
//         when(attributes.getValue(anyString())).thenReturn("com.example.Class");
//         // When / Then
//         assertThrows(NullPointerException.class, () -> action.begin(interpretationContext, null, attributes));
//     }

//     @ParameterizedTest(name = "[{index}] name={0}, classAttr={1}")
//     @MethodSource("provideBeginScenarios")
//     void begin_parameterizedScenarios(String name, String classAttr, String expectedTag, String expectedClass) throws Exception {
//         when(attributes.getValue(anyString())).thenReturn(classAttr);
//         action.begin(interpretationContext, name, attributes);
//         ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
//         verify(interpretationContext).pushModel(captor.capture());
//         ImplicitModel model = captor.getValue();
//         assertEquals(expectedTag, model.getTag());
//         assertEquals(expectedClass, model.getClassName());
//         assertEquals(1, action.currentImplicitModelStack.size());
//         assertSame(model, action.currentImplicitModelStack.peek());
//     }

    /**
     * Creates an {@link ImplicitModel} for the supplied element and pushes it to
     * the given {@link SaxEventInterpretationContext}.
     *
     * @param interpretationContext the context used during parsing
     * @param elementName           the XML element name (must not be {@code null})
     * @param attributes            the element's attributes (must not be {@code null})
     * @throws ActionException      if the underlying context throws it
     * @throws NullPointerException if any of the mandatory arguments is {@code null}
     */
    @Override
    public void begin(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) throws ActionException {
        if (interpretationContext == null) {
            throw new NullPointerException("interpretationContext is null");
        }
        if (elementName == null) {
            throw new NullPointerException("elementName is null");
        }
        if (attributes == null) {
            throw new NullPointerException("attributes is null");
        }
        // The constant is defined in the super‑class Action.
        String className = attributes.getValue(Action.CLASS_ATTRIBUTE);
        // Build the model and push it to the context.
        ImplicitModel model = new ImplicitModel(elementName, className);
        // may throw ActionException
        interpretationContext.pushModel(model);
        // Keep a reference for the tests (and for a possible end() implementation).
        currentImplicitModelStack.push(model);
    }

    /**
     * Pops the model that belongs to the element that is ending.  The tests do not
     * verify this behaviour, but providing a sensible implementation makes the
     * class complete.
     */
    @Override
    public void end(SaxEventInterpretationContext interpretationContext, String elementName) {
        if (!currentImplicitModelStack.isEmpty()) {
            currentImplicitModelStack.pop();
        }
    }

    // implementation satisfies the abstract contract.
    @Override
    public void body(SaxEventInterpretationContext interpretationContext, String body) {
        // No‑op
    }
}