package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_handle_Test {

    @Mock
    Context // mocked dependency for the analyser
    mockContext;

    @InjectMocks
    RefContainerDependencyAnalyser // instance under test
    analyser;

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> nullAndExceptionScenarios() {
        return Stream.of(// mic null -> NPE
        Arguments.of(null, mock(Model.class), NullPointerException.class, null), // model null -> mic throws NPE (we stub it in the test body)
        Arguments.of(mock(ModelInterpretationContext.class), null, NullPointerException.class, "mic NPE"), // mic throws RuntimeException
        Arguments.of(mock(ModelInterpretationContext.class), mock(Model.class), RuntimeException.class, "boom"), // mic throws ModelHandlerException
        Arguments.of(mock(ModelInterpretationContext.class), mock(Model.class), ModelHandlerException.class, "error"));
    }

    @Test
    void handle_shouldPushModelOntoMic() throws ModelHandlerException {
        // given
        Model mockModel = mock(Model.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // when
        analyser.handle(mockMic, mockModel);
        // then
        verify(mockMic, times(1)).pushModel(mockModel);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("handle throws NullPointerException when mic is null")
    void handle_nullMic_throwsNPE() {
        Model dummyModel = mock(Model.class);
        assertThrows(NullPointerException.class, () -> analyser.handle(null, dummyModel), "Expected NPE when ModelInterpretationContext is null");
    }

    @Test
    @DisplayName("handle forwards null model to mic (mic may throw NPE)")
    void handle_nullModel_propagatesNPEFromMic() throws ModelHandlerException {
        // given
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // Simulate mic throwing NPE when receiving a null model
        doThrow(new NullPointerException("mic NPE")).when(mockMic).pushModel(null);
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> analyser.handle(mockMic, null));
        assertEquals("mic NPE", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("handle propagates RuntimeException thrown by mic")
    void handle_micThrowsRuntimeException_propagates() throws ModelHandlerException {
        // given
        Model mockModel = mock(Model.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        doThrow(new RuntimeException("boom")).when(mockMic).pushModel(mockModel);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> analyser.handle(mockMic, mockModel));
        assertEquals("boom", ex.getMessage());
    }

//     @Test
//     @DisplayName("handle propagates ModelHandlerException thrown by mic")
//     void handle_micThrowsModelHandlerException_propagates() throws ModelHandlerException {
//         // given
//         Model mockModel = mock(Model.class);
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         // Throw the checked exception directly; Mockito accepts any Throwable
//         doThrow(new ModelHandlerException("error")).when(mockMic).pushModel(mockModel);
//         // when / then
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> analyser.handle(mockMic, mockModel));
//         assertEquals("error", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("handle pushes model onto an already populated mic stack")
    void handle_micWithExistingStack_pushesOnTop() throws ModelHandlerException {
        // given: a mutable list that mimics the internal stack of the mic
        List<Model> internalStack = new ArrayList<>();
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        internalStack.add(modelA);
        internalStack.add(modelB);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        // make pushModel add the model to our list so we can inspect the state afterwards
        doAnswer(invocation -> {
            Model m = invocation.getArgument(0);
            internalStack.add(m);
            return null;
        }).when(mockMic).pushModel(any(Model.class));
        // the new model to be handled
        Model modelC = mock(Model.class);
        // when
        analyser.handle(mockMic, modelC);
        // then
        // verify that pushModel was called exactly once with modelC
        verify(mockMic, times(1)).pushModel(modelC);
        // the stack size should be original size + 1
        assertEquals(3, internalStack.size(), "Stack size should increase by one");
        // the top element (last in the list) must be modelC
        assertSame(modelC, internalStack.get(internalStack.size() - 1), "Top of stack should be the newly pushed model");
    }

//     @ParameterizedTest(name = "[{index}] mic={0}, model={1}, expectedException={2}")
//     @MethodSource("nullAndExceptionScenarios")
//     @DisplayName("parameterised handle exception propagation tests")
//     void handle_parameterisedExceptionTests(ModelInterpretationContext mic, Model model, Class<? extends Throwable> expectedException, String message) throws ModelHandlerException {
//         // Arrange specific stubbing based on the expected exception type
//         if (mic != null && model != null) {
//             if (expectedException == RuntimeException.class) {
//                 doThrow(new RuntimeException(message)).when(mic).pushModel(model);
//             } else if (expectedException == ModelHandlerException.class) {
//                 doThrow(new ModelHandlerException(message)).when(mic).pushModel(model);
//             }
//         } else if (mic != null && model == null && expectedException == NullPointerException.class) {
//             // simulate mic throwing NPE when receiving a null model
//             doThrow(new NullPointerException(message)).when(mic).pushModel(null);
//         }
//         // Act & Assert
//         Throwable thrown = assertThrows(expectedException, () -> analyser.handle(mic, model));
//         if (message != null) {
//             assertEquals(message, thrown.getMessage());
//         }
//     }
}