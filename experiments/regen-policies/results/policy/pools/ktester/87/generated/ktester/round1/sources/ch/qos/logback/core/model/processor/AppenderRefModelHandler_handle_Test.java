package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefModelHandler_handle_Test {

    @Mock
    Context mockContext;

    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Provides the two error‑case inputs described in the JSON spec.
     */
    private static Stream<Arguments> provideNonAppenderAttachableTopObjects() {
        return Stream.of(
                Arguments.of("notAppenderAttachable", "testModel"),
                Arguments.of(null, "nullTopObject")
        );
    }

    @Test
    void handle_whenTopOfStackIsNotAppenderAttachable_recordsErrorAndSetsInError() throws ModelHandlerException {
        // arrange
        mic.pushObject(new Object());
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));

        // act
        handler.handle(mic, dummyModel);

        // assert
        assertTrue(handler.inError, "Handler should be in error state");
        verify(handler).addError(contains("Could not find an AppenderAttachable"));
    }

    @Test
    void handle_whenTopIsAppenderAttachable_invokesAttachRefencedAppenders() throws ModelHandlerException {
        // arrange
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockAttachable = mock(AppenderAttachable.class);
        mic.pushObject(mockAttachable);
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        doNothing().when(handler).attachRefencedAppenders(any(), any(), any());

        // act
        handler.handle(mic, dummyModel);

        // assert
        assertFalse(handler.inError, "Handler should not be in error state");
        verify(handler).attachRefencedAppenders(eq(mic), eq(dummyModel), eq(mockAttachable));
        verify(handler, never()).addError(anyString());
    }

    @ParameterizedTest(name = "[{index}] topObject={0}")
    @MethodSource("provideNonAppenderAttachableTopObjects")
    void handle_whenTopObjectIsNotAppenderAttachable_recordsErrorAndSetsInError(Object topObject,
                                                                                String modelId) throws Exception {
        // arrange
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        when(mockMic.peekObject()).thenReturn(topObject);
        AppenderRefModel mockModel = mock(AppenderRefModel.class);
        when(mockModel.idString()).thenReturn(modelId);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));

        // act
        handler.handle(mockMic, mockModel);

        // assert
        assertTrue(handler.inError, "Handler should be in error state");
        verify(handler).addError(contains("Could not find an AppenderAttachable"));
        verify(handler).addError(contains(modelId));
        verify(handler, never()).attachRefencedAppenders(any(), any(), any());
    }

    @Test
    void handle_whenAttachRefencedAppendersThrows_propagatesException() throws Exception {
        // arrange
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockAttachable = mock(AppenderAttachable.class);
        mic.pushObject(mockAttachable);
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = spy(new AppenderRefModelHandler(mockContext));
        ModelHandlerException expected = new ModelHandlerException(new Exception("boom"));
        doThrow(expected).when(handler).attachRefencedAppenders(any(), any(), any());

        // act & assert
        ModelHandlerException actual = assertThrows(ModelHandlerException.class,
                () -> handler.handle(mic, dummyModel),
                "Exception from attachRefencedAppenders must be propagated");
        assertSame(expected, actual, "The same exception instance should be propagated");
        assertFalse(handler.inError, "inError must remain false when an exception is thrown");
        verify(handler, never()).addError(anyString());
    }

    @Test
    void handle_whenInterpContextIsNull_throwsNullPointerException() throws Exception {
        // arrange
        AppenderRefModel dummyModel = mock(AppenderRefModel.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(mockContext);

        // act & assert
        assertThrows(NullPointerException.class,
                () -> handler.handle(null, dummyModel),
                "Calling handle with a null ModelInterpretationContext should throw NPE");
        assertFalse(handler.inError, "inError must stay false after NPE");
    }
}