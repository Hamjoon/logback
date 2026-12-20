package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.EmptyStackException;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_body_Test {

    private ImplicitModelAction action;

    @Mock
    private ImplicitModel mockImplicitModel;

    @Mock
    private SaxEventInterpretationContext mockContext;

    @Mock
    private ImplicitModel mockTopModel;

    @Mock
    private ImplicitModel mockLowerModel;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the action and inject a mocked ImplicitModel onto its stack.
        action = new ImplicitModelAction();
        // The stack is package‑private, so we can access it directly from the test class.
        action.currentImplicitModelStack.push(mockImplicitModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stack is cleared so that each test starts with a clean state.
        action.currentImplicitModelStack.clear();
    }

    @Test
    void bodyAddsTextToCurrentImplicitModel() {
        // GIVEN
        String expectedBody = "sample text";
        // WHEN
        action.body(mockContext, expectedBody);
        // THEN
        // Verify that the current (mocked) ImplicitModel received the text.
        verify(mockImplicitModel, times(1)).addText(expectedBody);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /**
     * When the stack is empty, peek() throws EmptyStackException which must propagate.
     */
    @Test
    void bodyWhenStackIsEmpty_throwsEmptyStackException() {
        // GIVEN
        // make the stack empty
        action.currentImplicitModelStack.clear();
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> action.body(mockContext, "any"));
    }

    /**
     * Null body should be forwarded as null to the ImplicitModel.
     */
    @Test
    void bodyWithNullBody_forwardsNull() {
        // GIVEN
        String nullBody = null;
        // WHEN
        action.body(mockContext, nullBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(null);
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /**
     * When multiple ImplicitModel instances are on the stack, only the top one receives the text.
     */
    @Test
    void bodyWithMultipleModels_onlyTopReceivesText() {
        // GIVEN
        action.currentImplicitModelStack.clear();
        // lower element
        action.currentImplicitModelStack.push(mockLowerModel);
        // top element
        action.currentImplicitModelStack.push(mockTopModel);
        String body = "top model text";
        // WHEN
        action.body(mockContext, body);
        // THEN
        verify(mockTopModel, times(1)).addText(body);
        verifyNoMoreInteractions(mockTopModel);
        verifyNoInteractions(mockLowerModel);
    }

    /**
     * Empty string body should be forwarded unchanged.
     */
    @Test
    void bodyWithEmptyString_forwardsEmptyString() {
        // GIVEN
        String empty = "";
        // WHEN
        action.body(mockContext, empty);
        // THEN
        verify(mockImplicitModel, times(1)).addText(empty);
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /**
     * Whitespace‑only body should be forwarded unchanged.
     */
    @Test
    void bodyWithWhitespaceOnly_forwardsExactString() {
        // GIVEN
        String whitespace = "   \t\n";
        // WHEN
        action.body(mockContext, whitespace);
        // THEN
        verify(mockImplicitModel, times(1)).addText(whitespace);
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /**
     * Very large body (10,000 characters) must be forwarded without truncation.
     */
    @Test
    void bodyWithVeryLargeString_forwardsEntireString() {
        // GIVEN
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String largeBody = sb.toString();
        // WHEN
        action.body(mockContext, largeBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(largeBody);
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /**
     * If ImplicitModel.addText throws a RuntimeException, it must propagate.
     */
    @Test
    void bodyWhenAddTextThrowsRuntimeException_propagates() {
        // GIVEN
        doThrow(new RuntimeException("boom")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.body(mockContext, "trigger"));
        assertEquals("boom", ex.getMessage());
        verify(mockImplicitModel, times(1)).addText("trigger");
    }

    /**
     * Pushing a literal null onto the stack results in a NullPointerException when body() tries to call addText.
     */
    @Test
    void bodyWithNullImplicitModelInStack_throwsNullPointerException() {
        // GIVEN
        action.currentImplicitModelStack.clear();
        // literal null
        action.currentImplicitModelStack.push(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.body(mockContext, "any text"));
    }

    /**
     * If ImplicitModel.addText throws IllegalArgumentException, it must propagate.
     */
    @Test
    void bodyWhenAddTextThrowsIllegalArgumentException_propagates() {
        // GIVEN
        doThrow(new IllegalArgumentException("invalid")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> action.body(mockContext, "invalid"));
        assertEquals("invalid", ex.getMessage());
        verify(mockImplicitModel, times(1)).addText("invalid");
    }

    /**
     * If ImplicitModel.addText throws AssertionError, it must propagate unchanged.
     */
    @Test
    void bodyWhenAddTextThrowsAssertionError_propagates() {
        // GIVEN
        doThrow(new AssertionError("assertion failed")).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        AssertionError err = assertThrows(AssertionError.class, () -> action.body(mockContext, "trigger error"));
        assertEquals("assertion failed", err.getMessage());
        verify(mockImplicitModel, times(1)).addText("trigger error");
    }

    /**
     * If the internal stack reference itself is null, a NullPointerException should be thrown.
     */
    @Test
    void bodyWhenStackIsNull_throwsNullPointerException() throws Exception {
        // GIVEN
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        // set the stack to null via reflection
        stackField.set(action, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.body(mockContext, "any"));
    }
}
