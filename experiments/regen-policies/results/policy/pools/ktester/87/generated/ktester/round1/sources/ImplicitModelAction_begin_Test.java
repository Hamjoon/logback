package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_begin_Test {

    @Mock
    private ch.qos.logback.core.Context // dependency of SaxEventInterpretationContext
    mockContext;

    @Mock
    private ch.qos.logback.core.joran.spi.SaxEventInterpreter // dependency of SaxEventInterpretationContext
    mockInterpreter;

    @Mock
    private Attributes // attributes passed to begin()
    mockAttributes;

    // class under test
    private ImplicitModelAction action;

    // spy to verify pushModel
    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // instantiate the action (no‑arg constructor)
        action = new ImplicitModelAction();
        // create a real interpretation context and spy on it so we can verify pushModel(...)
        interpretationContext = spy(new SaxEventInterpretationContext(mockContext, mockInterpreter));
    }

    private static Stream<Arguments> provideTagAndClassVariations() {
        return Stream.of(// Normal case (already covered by the simple test, but kept for completeness)
        Arguments.of("myTag", "com.example.MyClass"), // Missing class attribute (null)
        Arguments.of("anotherTag", null), // Empty tag name
        Arguments.of("", "com.example.EmptyTag"), // Empty class attribute
        Arguments.of("emptyClassTag", ""), // Tag with whitespace
        Arguments.of("   spacedTag   ", "com.example.SpacedClass"), // Tag with special characters
        Arguments.of("tag-!@#$%^&*()_+", "com.example.SpecialClass"), // Very long tag (256 characters)
        Arguments.of("a".repeat(256), "com.example.LongTagClass"));
    }

    @Test
    void beginCreatesAndPushesImplicitModel() throws ActionException {
        // ----- GIVEN ---------------------------------------------------------
        final String expectedTag = "myTag";
        final String expectedClassName = "com.example.MyClass";
        // The Action class (superclass) defines CLASS_ATTRIBUTE; we use the same key.
        // If the constant is not accessible we simply stub getValue for any key.
        when(mockAttributes.getValue(anyString())).thenReturn(expectedClassName);
        // ----- WHEN ----------------------------------------------------------
        action.begin(interpretationContext, expectedTag, mockAttributes);
        // ----- THEN ----------------------------------------------------------
        // Capture the model passed to interpretationContext.pushModel(...)
        ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(interpretationContext, times(1)).pushModel(modelCaptor.capture());
        ImplicitModel capturedModel = modelCaptor.getValue();
        assertNotNull(capturedModel, "The model pushed to the context must not be null");
        assertEquals(expectedTag, capturedModel.getTag(), "Tag should be set from the element name");
        assertEquals(expectedClassName, capturedModel.getClassName(), "Class name should be taken from the attribute");
        // The same model must be on the action's internal stack
        assertFalse(action.currentImplicitModelStack.isEmpty(), "Action's internal stack should contain the model");
        ImplicitModel topOfStack = action.currentImplicitModelStack.peek();
        assertSame(capturedModel, topOfStack, "Model on the internal stack must be the same instance pushed to the context");
    }

    /**
     * Parameterized test covering several variations of tag / class attribute values.
     */
    @ParameterizedTest(name = "{index} => tag=''{0}'', class=''{1}''")
    @MethodSource("provideTagAndClassVariations")
    void beginHandlesVariousTagAndClassValues(String tag, String classValue) throws ActionException {
        // ----- GIVEN ---------------------------------------------------------
        when(mockAttributes.getValue(anyString())).thenReturn(classValue);
        // ----- WHEN ----------------------------------------------------------
        action.begin(interpretationContext, tag, mockAttributes);
        // ----- THEN ----------------------------------------------------------
        ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(interpretationContext, times(1)).pushModel(captor.capture());
        ImplicitModel model = captor.getValue();
        assertEquals(tag, model.getTag(), "Tag should be stored exactly as supplied");
        assertEquals(classValue, model.getClassName(), "Class name should reflect the attribute value (may be null or empty)");
        assertEquals(1, action.currentImplicitModelStack.size(), "Stack size must be 1 after a single begin call");
        assertSame(model, action.currentImplicitModelStack.peek(), "Stack top must be the model that was pushed");
    }

    /**
     * Passing a null {@link Attributes} instance should result in an {@link ActionException}
     * whose cause is a {@link NullPointerException}.
     */
    @Test
    void beginNullAttributesThrowsActionException() {
        // ----- GIVEN ---------------------------------------------------------
        final String tag = "nullAttrTag";
        // ----- WHEN ----------------------------------------------------------
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(interpretationContext, tag, null));
        // ----- THEN ----------------------------------------------------------
        assertNotNull(thrown.getCause(), "ActionException should wrap the original cause");
        assertTrue(thrown.getCause() instanceof NullPointerException, "Cause should be NullPointerException when attributes is null");
    }

    /**
     * Passing a null {@link SaxEventInterpretationContext} should result in an {@link ActionException}
     * caused by a {@link NullPointerException}.
     */
    @Test
    void beginNullInterpretationContextThrowsActionException() {
        // ----- GIVEN ---------------------------------------------------------
        final String tag = "anyTag";
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.AnyClass");
        // ----- WHEN ----------------------------------------------------------
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(null, tag, mockAttributes));
        // ----- THEN ----------------------------------------------------------
        assertNotNull(thrown.getCause(), "ActionException should wrap the original cause");
        assertTrue(thrown.getCause() instanceof NullPointerException, "Cause should be NullPointerException when interpretationContext is null");
    }

    /**
     * Passing a null tag name should result in an {@link ActionException}
     * caused by a {@link NullPointerException}.
     */
    @Test
    void beginNullTagThrowsActionException() {
        // ----- GIVEN ---------------------------------------------------------
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.SomeClass");
        // ----- WHEN ----------------------------------------------------------
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(interpretationContext, null, mockAttributes));
        // ----- THEN ----------------------------------------------------------
        assertNotNull(thrown.getCause(), "ActionException should wrap the original cause");
        assertTrue(thrown.getCause() instanceof NullPointerException, "Cause should be NullPointerException when tag name is null");
    }

    /**
     * Simulate an {@link Attributes} implementation that throws a {@link RuntimeException}
     * when {@code getValue("class")} is called. The method should wrap this in an
     * {@link ActionException}.
     */
    @Test
    void beginAttributesThrowsRuntimeException() {
        // ----- GIVEN ---------------------------------------------------------
        final String tag = "exceptionTag";
        when(mockAttributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        // ----- WHEN ----------------------------------------------------------
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(interpretationContext, tag, mockAttributes));
        // ----- THEN ----------------------------------------------------------
        assertNotNull(thrown.getCause(), "ActionException should wrap the original cause");
        assertTrue(thrown.getCause() instanceof RuntimeException, "Cause should be the RuntimeException thrown by Attributes");
        assertEquals("boom", thrown.getCause().getMessage(), "Cause message should match the exception thrown by Attributes");
    }

    /**
     * Verify that if the underlying {@link SaxEventInterpretationContext#pushModel}
     * throws an {@link ActionException}, the exception propagates and the internal
     * stack remains unchanged.
     */
    @Test
    void beginInterpretationContextPushModelThrowsActionException() throws ActionException {
        // ----- GIVEN ---------------------------------------------------------
        final String tag = "faultyTag";
        final String className = "com.example.FaultyClass";
        when(mockAttributes.getValue(anyString())).thenReturn(className);
        // Create a mock interpretation context that throws when pushModel is called
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        doThrow(new ActionException("push failed")).when(mockContext).pushModel(any());
        // ----- WHEN ----------------------------------------------------------
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(mockContext, tag, mockAttributes));
        // ----- THEN ----------------------------------------------------------
        assertEquals("push failed", thrown.getMessage(), "The original ActionException should be re‑thrown");
        assertTrue(action.currentImplicitModelStack.isEmpty(), "Internal stack must remain empty when pushModel fails");
    }

    /**
     * Multiple sequential {@code begin} calls on the same {@link ImplicitModelAction}
     * instance should grow the internal stack and forward each model to the context.
     */
    @Test
    void beginMultipleSequentialCallsMaintainStackOrder() throws ActionException {
        // ----- GIVEN ---------------------------------------------------------
        // First call
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.First");
        action.begin(interpretationContext, "firstTag", mockAttributes);
        // Second call
        when(mockAttributes.getValue(anyString())).thenReturn("com.example.Second");
        action.begin(interpretationContext, "secondTag", mockAttributes);
        // Third call (class attribute null)
        when(mockAttributes.getValue(anyString())).thenReturn(null);
        action.begin(interpretationContext, "thirdTag", mockAttributes);
        // ----- THEN ----------------------------------------------------------
        assertEquals(3, action.currentImplicitModelStack.size(), "Stack size should be 3 after three begin invocations");
        // Verify order (LIFO)
        ImplicitModel top = action.currentImplicitModelStack.pop();
        assertEquals("thirdTag", top.getTag());
        assertNull(top.getClassName());
        ImplicitModel middle = action.currentImplicitModelStack.pop();
        assertEquals("secondTag", middle.getTag());
        assertEquals("com.example.Second", middle.getClassName());
        ImplicitModel bottom = action.currentImplicitModelStack.pop();
        assertEquals("firstTag", bottom.getTag());
        assertEquals("com.example.First", bottom.getClassName());
        // Verify that the context received three pushModel calls with the correct models
        ArgumentCaptor<ImplicitModel> captor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(interpretationContext, times(3)).pushModel(captor.capture());
        assertEquals(3, captor.getAllValues().size(), "Three models should have been pushed");
    }
}