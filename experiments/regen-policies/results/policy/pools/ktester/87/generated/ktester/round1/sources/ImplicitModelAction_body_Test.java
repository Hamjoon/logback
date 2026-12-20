package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import java.util.EmptyStackException;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_body_Test {

    private ImplicitModelAction action;

    @Mock
    private SaxEventInterpretationContext // not used by body, but required by signature
    mockEc;

    @Mock
    private ImplicitModel mockImplicitModel;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action and inject a mock ImplicitModel into its stack.
        action = new ImplicitModelAction();
        // The field `currentImplicitModelStack` has package‑private visibility,
        // therefore the test class (in the same package) can access it directly.
        Stack<ImplicitModel> stack = action.currentImplicitModelStack;
        // ensure a clean state
        stack.clear();
        // push the mock that we will verify
        stack.push(mockImplicitModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the stack to avoid cross‑test contamination.
        if (action != null) {
            action.currentImplicitModelStack.clear();
        }
        // No explicit Mockito cache clearing required; @ExtendWith(MockitoExtension.class) handles mock lifecycle.
    }

    private static Stream<String> normalBodyProvider() {
        return Stream.of(// regular non‑empty string
        "Sample text", // empty string
        "", // null value – method does not guard against it
        null);
    }

    @Test
    void bodyAddsTextToCurrentImplicitModel() {
        // GIVEN
        String body = "some sample text";
        // WHEN
        action.body(mockEc, body);
        // THEN
        verify(mockImplicitModel, times(1)).addText(body);
    }

    @Test
    void bodyThrowsEmptyStackExceptionWhenNoImplicitModelPresent() {
        // GIVEN
        // Empty the stack deliberately
        action.currentImplicitModelStack.clear();
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> action.body(mockEc, "any text"));
    }

    /* --------------------------------------------------------------
     *  Multiple models on stack – only the topmost model should receive
     *  the text.
     * -------------------------------------------------------------- */
    @Test
    void bodyUsesTopModelWhenMultipleModelsOnStack() {
        // GIVEN
        ImplicitModel mockBottom = mock(ImplicitModel.class);
        ImplicitModel mockTop = mock(ImplicitModel.class);
        Stack<ImplicitModel> stack = action.currentImplicitModelStack;
        stack.clear();
        // bottom element
        stack.push(mockBottom);
        // top element – should be used
        stack.push(mockTop);
        String body = "inner text";
        // WHEN
        action.body(mockEc, body);
        // THEN
        verify(mockTop, times(1)).addText(body);
        verifyNoInteractions(mockBottom);
    }

    /* --------------------------------------------------------------
     *  Repeated body calls – each call must result in a distinct
     *  addText invocation on the same model, preserving order.
     * -------------------------------------------------------------- */
    @Test
    void bodyMultipleInvocationsForwardEachCallInOrder() {
        // GIVEN
        String first = "first call";
        String second = "second call";
        // WHEN
        action.body(mockEc, first);
        action.body(mockEc, second);
        // THEN
        InOrder inOrder = inOrder(mockImplicitModel);
        inOrder.verify(mockImplicitModel).addText(first);
        inOrder.verify(mockImplicitModel).addText(second);
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /* --------------------------------------------------------------
     *  Exception propagation – RuntimeException from ImplicitModel.
     * -------------------------------------------------------------- */
    @Test
    void bodyPropagatesRuntimeExceptionFromImplicitModel() {
        // GIVEN
        doThrow(new RuntimeException("boom")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.body(mockEc, "trigger"));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Exception propagation – NullPointerException from ImplicitModel.
     * -------------------------------------------------------------- */
    @Test
    void bodyPropagatesNullPointerExceptionFromImplicitModel() {
        // GIVEN
        doThrow(new NullPointerException("null boom")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> action.body(mockEc, "trigger"));
        assertEquals("null boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Exception propagation – AssertionError from ImplicitModel.
     * -------------------------------------------------------------- */
    @Test
    void bodyPropagatesAssertionErrorFromImplicitModel() {
        // GIVEN
        doThrow(new AssertionError("assert fail")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> action.body(mockEc, "trigger"));
        assertEquals("assert fail", err.getMessage());
    }

    /* --------------------------------------------------------------
     *  Null model on stack – a NullPointerException should be thrown
     *  when body() attempts to invoke addText on a null reference.
     * -------------------------------------------------------------- */
    @Test
    void bodyThrowsNullPointerExceptionWhenTopOfStackIsNull() {
        // GIVEN
        action.currentImplicitModelStack.clear();
        // explicit null entry
        action.currentImplicitModelStack.push(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.body(mockEc, "any"));
    }

    /* --------------------------------------------------------------
     *  Large body string handling – verify that a very long string is
     *  passed unchanged to addText().
     * -------------------------------------------------------------- */
    @Test
    void bodyHandlesLargeBodyStringWithoutTruncation() {
        // GIVEN
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        String largeBody = sb.toString();
        // WHEN
        action.body(mockEc, largeBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(largeBody);
    }
}
