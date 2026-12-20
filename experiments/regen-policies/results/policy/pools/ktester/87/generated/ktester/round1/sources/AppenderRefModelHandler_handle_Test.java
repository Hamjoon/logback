package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.model.processor.ModelHandlerException;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_handle_Test {

    @Mock
    Context // shared mock Context for all tests
    mockContext;

    // fresh MIC for each test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The real MIC is only required for the tests that push objects onto the stack.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides the two error‑case inputs described in the JSON spec.
     */
    private static Stream<Arguments> provideNonAppenderAttachableTopObjects() {
        return Stream.of(// case 1 – a plain String on the stack
        Arguments.of("notAppenderAttachable", "testModel"), // case 2 – a null on the stack
        Arguments.of(null, "nullTopObject"));
    }

    /**
     * When the object at the top of the MIC stack is not an {@link AppenderAttachable},
     * the handler must record an error and set {@code inError} to true.
     */
    @Test
    void handle_whenTopOfStackIsNotAppenderAttachable_recordsErrorAndSetsInError() throws ModelHandlerException {
        // arrange – push a plain Object (not an AppenderAttachable) onto the stack
        mic.pushObject(new Object());
        // a dummy AppenderRefModel; its concrete behaviour is irrelevant for this test
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        // spy the handler so we can verify the protected addError call
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        // act
        handler.handle(mic, dummyModel);
        // assert
        assertTrue(handler.inError, "Handler should be in error state");
        verify(handler).addError(contains("Could not find an AppenderAttachable"));
    }

    /**
     * When the object at the top of the MIC stack implements {@link AppenderAttachable},
     * the handler must invoke {@code attachRefencedAppenders} and must not set the error flag.
     */
    @Test
    void handle_whenTopIsAppenderAttachable_invokesAttachRefencedAppenders() throws ModelHandlerException {
        // ----- arrange ----------------------------------------------------
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockAttachable = mock(AppenderAttachable.class);
        mic.pushObject(mockAttachable);
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        // Stub the protected method so that the real implementation is not executed.
        doNothing().when(handler).attachRefencedAppenders(any(), any(), any());
        // ----- act --------------------------------------------------------
        handler.handle(mic, dummyModel);
        // ----- assert ------------------------------------------------------
        assertFalse(handler.inError, "Handler should not be in error state");
        verify(handler).attachRefencedAppenders(eq(mic), eq(dummyModel), eq(mockAttachable));
        verify(handler, never()).addError(anyString());
    }

    @ParameterizedTest(name = "[{index}] topObject={0}")
    @MethodSource("provideNonAppenderAttachableTopObjects")
    void handle_whenTopObjectIsNotAppenderAttachable_recordsErrorAndSetsInError(Object topObject, String modelId) throws Exception {
        // ----- arrange ----------------------------------------------------
        // Mock the interpretation context so that peekObject() returns the
        // supplied topObject (String, null, …)
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenReturn(topObject);
        // Mock the model to control the idString used in the error message.
        AppenderRefModel mockModel = mock(AppenderRefModel.class);
        when(mockModel.idString()).thenReturn(modelId);
        // Spy the handler to verify the protected addError call.
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        // ----- act --------------------------------------------------------
        handler.handle(mockMic, mockModel);
        // ----- assert ------------------------------------------------------
        assertTrue(handler.inError, "Handler should be in error state");
        // The error message must contain the model id.
        verify(handler).addError(contains("Could not find an AppenderAttachable"));
        verify(handler).addError(contains(modelId));
        // attachRefencedAppenders must never be invoked in error paths.
        verify(handler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenAttachRefencedAppendersThrows_propagatesException() throws Exception {
        // ----- arrange ----------------------------------------------------
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockAttachable = mock(AppenderAttachable.class);
        mic.pushObject(mockAttachable);
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        // Create a ModelHandlerException with a Throwable cause (the constructor expects a Throwable)
        ModelHandlerException expected = new ModelHandlerException(new Exception("boom"));
        doThrow(expected).when(handler).attachRefencedAppenders(any(), any(), any());
        // ----- act & assert ------------------------------------------------
        ModelHandlerException actual = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, dummyModel), "Exception from attachRefencedAppenders must be propagated");
        assertSame(expected, actual, "The same exception instance should be propagated");
        assertFalse(handler.inError, "inError must remain false when an exception is thrown");
        verify(handler, never()).addError(anyString());
    }

    @Test
    void handle_whenInterpContextIsNull_throwsNullPointerException() throws Exception {
        // ----- arrange ----------------------------------------------------
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(mockContext);
        // ----- act & assert ------------------------------------------------
        assertThrows(NullPointerException.class, () -> handler.handle(null, dummyModel), "Calling handle with a null ModelInterpretationContext should throw NPE");
        // No state change should occur.
        assertFalse(handler.inError, "inError must stay false after NPE");
    }
}
