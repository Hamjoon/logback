package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.EmptyStackException;
import java.util.Stack;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelAction_body_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    ImplicitModel mockImplicitModel;

    ImplicitModelAction action;

    SaxEventInterpretationContext ec;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the action for each test.
        action = new ImplicitModelAction();
        // Build the interpretation context using mocked dependencies.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Ensure the internal stack is clean and push the mocked ImplicitModel.
        action.currentImplicitModelStack.clear();
        action.currentImplicitModelStack.push(mockImplicitModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the internal stack to avoid cross‑test contamination.
        action.currentImplicitModelStack.clear();
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("regular non‑empty string", "Sample text"), Arguments.of("empty string", ""), Arguments.of("null body", null));
    }

    @Test
    void bodyAddsTextToCurrentImplicitModel() {
        // GIVEN
        String body = "sample text";
        // WHEN
        action.body(ec, body);
        // THEN
        verify(mockImplicitModel).addText(body);
    }

    /* --------------------------------------------------------------------- *
     *  Normal operation – the stack contains a (single) ImplicitModel.
     *  Parameterised test covers: normal string, empty string and null body.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] body=\"{1}\"")
    @MethodSource("normalOperationProvider")
    void bodyAddsTextToCurrentImplicitModel_Normals(String description, String body) {
        // WHEN
        action.body(ec, body);
        // THEN
        verify(mockImplicitModel, times(1)).addText(body);
        // No other interactions.
        verifyNoMoreInteractions(mockImplicitModel);
    }

    /* --------------------------------------------------------------------- *
     *  Error handling – empty internal stack should propagate EmptyStackException.
     * --------------------------------------------------------------------- */
    @Test
    void bodyThrowsEmptyStackExceptionWhenStackIsEmpty() {
        // GIVEN: clear the stack so peek() fails.
        action.currentImplicitModelStack.clear();
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> action.body(ec, "any text"));
    }

    /* --------------------------------------------------------------------- *
     *  Multiple models – only the top model receives the body.
     * --------------------------------------------------------------------- */
    @Test
    void bodyAddsTextOnlyToTopModelWhenMultipleModelsInStack() {
        // GIVEN: two distinct mock models.
        ImplicitModel lowerModel = mock(ImplicitModel.class);
        ImplicitModel topModel = mock(ImplicitModel.class);
        action.currentImplicitModelStack.clear();
        // bottom
        action.currentImplicitModelStack.push(lowerModel);
        // top
        action.currentImplicitModelStack.push(topModel);
        String body = "Top model text";
        // WHEN
        action.body(ec, body);
        // THEN: only topModel receives the call.
        verify(topModel, times(1)).addText(body);
        verifyNoMoreInteractions(topModel);
        verifyNoInteractions(lowerModel);
        // Stack size must remain unchanged.
        assertEquals(2, action.currentImplicitModelStack.size(), "Stack size should stay the same after body execution");
    }

    /* --------------------------------------------------------------------- *
     *  Propagation of unchecked exception thrown by ImplicitModel.addText().
     * --------------------------------------------------------------------- */
    @Test
    void bodyPropagatesRuntimeExceptionFromAddText() {
        // GIVEN: configure mock to throw.
        RuntimeException ex = new RuntimeException("trigger exception");
        doThrow(ex).when(mockImplicitModel).addText(anyString());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.body(ec, "trigger exception"));
        assertSame(ex, thrown, "The same RuntimeException instance should be propagated");
    }

    /* --------------------------------------------------------------------- *
     *  Stack contains a null element – NullPointerException expected.
     * --------------------------------------------------------------------- */
    @Test
    void bodyThrowsNullPointerExceptionWhenStackElementIsNull() {
        // GIVEN: replace top element with null.
        action.currentImplicitModelStack.clear();
        action.currentImplicitModelStack.push(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.body(ec, "any text"));
    }

    /* --------------------------------------------------------------------- *
     *  Large body string handling (10 000 characters).
     * --------------------------------------------------------------------- */
    @Test
    void bodyHandlesLargeBodyString() {
        // GIVEN: a 10k‑character string.
        String largeBody = "a".repeat(10_000);
        // WHEN
        action.body(ec, largeBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(largeBody);
    }

    /* --------------------------------------------------------------------- *
     *  Body with special Unicode characters.
     * --------------------------------------------------------------------- */
    @Test
    void bodyForwardsUnicodeStringUnchanged() {
        // Snowman, accented e, emoji.
        String unicodeBody = "\u2603 \u00E9 \uD83D\uDE00";
        // WHEN
        action.body(ec, unicodeBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(unicodeBody);
    }

    /* --------------------------------------------------------------------- *
     *  Whitespace‑only body string.
     * --------------------------------------------------------------------- */
    @Test
    void bodyForwardsWhitespaceOnlyString() {
        String whitespaceBody = "   \t\n  ";
        // WHEN
        action.body(ec, whitespaceBody);
        // THEN
        verify(mockImplicitModel, times(1)).addText(whitespaceBody);
    }

    /* --------------------------------------------------------------------- *
     *  Internal stack field is null – NullPointerException expected.
     * --------------------------------------------------------------------- */
    @Test
    void bodyThrowsNullPointerExceptionWhenInternalStackIsNull() throws Exception {
        // GIVEN: set the private field to null via reflection.
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        stackField.set(action, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.body(ec, "any text"));
    }
}
