import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
// import ch.qos.logback.core.spi.ModelHandlerException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_postHandle_Test {

    /**
     * shared mock Context – the analyser does not use it directly in the test
     */
    private static Context mockContext;

    /**
     * fresh objects for each test
     */
//     private RefContainerDependencyAnalyser analyser;

//     private ModelInterpretationContext mic;

//     class SubModel implements Model {
    }

//     class SubModel implements Model {
    }

//     class SubModel implements Model {
    }

    @BeforeAll
    static void setupBeforeAll() {
        mockContext = mock(Context.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // a concrete analyser – the modelClass argument is irrelevant for postHandle
//         analyser = new RefContainerDependencyAnalyser(mockContext, Object.class);
//         mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * When the model that is passed to {@code postHandle} is the same instance that
     * the {@link ModelInterpretationContext} returns via {@code popModel()},
     * no error should be recorded.
     */
//     @Test
//     void postHandle_whenModelMatches_noErrorAdded() throws Exception {
//         // arrange
//         Model model = mock(Model.class);
//         // push the same model onto the MIC's internal stack
//         mic.pushModel(model);
//         // spy on the analyser to verify interactions with the protected addError method
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         // act
//         spyAnalyser.postHandle(mic, model);
//         // assert – addError must never be called
//         verify(spyAnalyser, never()).addError(anyString());
//     }

    /**
     * When the model that is passed to {@code postHandle} differs from the model
     * popped from the {@link ModelInterpretationContext}, an error should be added.
     */
//     @Test
//     void postHandle_whenModelMismatches_errorAdded() throws Exception {
//         // arrange
//         Model expectedModel = mock(Model.class);
//         Model poppedModel = mock(Model.class);
//         // push a *different* model onto the MIC's stack
//         mic.pushModel(poppedModel);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         // act
//         spyAnalyser.postHandle(mic, expectedModel);
//         // assert – addError must be called once with a message that mentions both models
//         verify(spyAnalyser, times(1)).addError(argThat(msg -> msg != null && msg.contains(String.valueOf(poppedModel)) && msg.contains(String.valueOf(expectedModel))));
//     }

    /**
     * If {@code mic.popModel()} returns {@code null} while a non‑null model is supplied,
     * the method should treat it as a mismatch and record an error.
     */
//     @Test
//     void postHandle_nullPoppedModel_errorAdded() throws Exception {
//         Model supplied = mock(Model.class);
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.popModel()).thenReturn(null);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         spyAnalyser.postHandle(mockMic, supplied);
//         verify(spyAnalyser, times(1)).addError(argThat(msg -> msg != null && msg.contains("null") && msg.contains(String.valueOf(supplied))));
//     }

    /**
     * When both the supplied model and the popped model are {@code null},
     * they are considered equal and no error should be reported.
     */
//     @Test
//     void postHandle_bothModelsNull_noErrorAdded() throws Exception {
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.popModel()).thenReturn(null);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         spyAnalyser.postHandle(mockMic, null);
//         verify(spyAnalyser, never()).addError(anyString());
//     }

    /**
     * When the supplied model is {@code null} but the context returns a non‑null model,
     * an error must be recorded.
     */
//     @Test
//     void postHandle_nullModelWithNonNullPopped_errorAdded() throws Exception {
//         Model popped = mock(Model.class);
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.popModel()).thenReturn(popped);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         spyAnalyser.postHandle(mockMic, null);
//         verify(spyAnalyser, times(1)).addError(argThat(msg -> msg != null && msg.contains(String.valueOf(popped)) && msg.contains("null")));
//     }

    /**
     * Passing a {@code null} {@link ModelInterpretationContext} should result in a
     * {@link NullPointerException} because the method dereferences it to call {@code popModel()}.
     */
    @Test
    void postHandle_nullMic_throwsNullPointerException() {
        Model model = mock(Model.class);
        assertThrows(NullPointerException.class, () -> analyser.postHandle(null, model));
    }

    /**
     * If {@code mic.popModel()} throws a {@link RuntimeException},
     * the exception must propagate out of {@code postHandle}.
     */
//     @Test
//     void postHandle_micPopThrowsRuntimeException_propagates() {
//         Model model = mock(Model.class);
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.popModel()).thenThrow(new IllegalStateException("pop failed"));
//         assertThrows(IllegalStateException.class, () -> analyser.postHandle(mockMic, model));
//     }

    /**
     * Even when the concrete runtime type is a subclass of {@link Model},
     * reference equality holds; no error should be reported.
     */
//     @Test
//     void postHandle_sameSubclassInstance_noErrorAdded() throws Exception {
//         // Create a simple subclass of Model for the purpose of the test
//         class SubModel implements Model {
//         }
//         SubModel subModel = new SubModel();
//         // same instance, subclass type
//         mic.pushModel(subModel);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         spyAnalyser.postHandle(mic, subModel);
//         verify(spyAnalyser, never()).addError(anyString());
//     }

    /**
     * Two distinct model instances that have identical {@code toString()} output
     * are still considered different (reference equality). An error must be added.
     */
//     @Test
//     void postHandle_distinctModelsSameToString_errorAdded() throws Exception {
//         Model modelA = mock(Model.class);
//         Model modelB = mock(Model.class);
//         when(modelA.toString()).thenReturn("modelX");
//         when(modelB.toString()).thenReturn("modelX");
//         // popped model is B, supplied is A
//         mic.pushModel(modelB);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         spyAnalyser.postHandle(mic, modelA);
//         verify(spyAnalyser, times(1)).addError(argThat(msg -> msg != null && msg.contains("modelX") && msg.contains("modelX")));
//     }

    /**
     * When the models differ, {@code addError} is invoked. If {@code addError}
     * itself throws a {@link ModelHandlerException}, the exception must propagate.
     */
//     @Test
//     void postHandle_addErrorThrowsModelHandlerException_propagates() throws Exception {
//         Model expected = mock(Model.class);
//         Model popped = mock(Model.class);
//         mic.pushModel(popped);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         doThrow(new ModelHandlerException("addError failed")).when(spyAnalyser).addError(anyString());
//         ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> spyAnalyser.postHandle(mic, expected));
//         assertEquals("addError failed", ex.getMessage());
//     }

    /**
     * If {@code model.toString()} throws a {@link RuntimeException} while constructing
     * the error message, the exception must propagate.
     */
//     @Test
//     void postHandle_modelToStringThrowsRuntimeException_propagates() throws Exception {
//         Model model = new Model() {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("model toString failure");
//             }
//         };
//         Model popped = mock(Model.class);
//         // mismatch triggers message building
//         mic.pushModel(popped);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAnalyser.postHandle(mic, model));
//         assertEquals("model toString failure", ex.getMessage());
//     }

    /**
     * If {@code poppedModel.toString()} throws a {@link RuntimeException} while constructing
     * the error message, the exception must propagate.
     */
//     @Test
//     void postHandle_poppedModelToStringThrowsRuntimeException_propagates() throws Exception {
//         Model model = mock(Model.class);
//         Model popped = new Model() {
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("popped toString failure");
//             }
//         };
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         when(mockMic.popModel()).thenReturn(popped);
//         RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAnalyser.postHandle(mockMic, model));
//         assertEquals("popped toString failure", ex.getMessage());
//     }
}