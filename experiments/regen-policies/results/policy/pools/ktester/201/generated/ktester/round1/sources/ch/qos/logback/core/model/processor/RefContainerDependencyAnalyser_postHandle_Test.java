package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- concrete implementation
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_postHandle_Test {

    private Context context;

    private RefContainerDependencyAnalyser analyser;

    private ModelInterpretationContext mic;

    /**
     * Simple holder for the three parameters used by the parameterized test.
     */
    private static class ArgumentsHolder {

        final Model poppedModel;

        final Model suppliedModel;

        final boolean errorExpected;

        ArgumentsHolder(Model poppedModel, Model suppliedModel, boolean errorExpected) {
            this.poppedModel = poppedModel;
            this.suppliedModel = suppliedModel;
            this.errorExpected = errorExpected;
        }

        @Override
        public String toString() {
            return "popped=" + (poppedModel == null ? "null" : "Model@" + System.identityHashCode(poppedModel)) + ", supplied=" + (suppliedModel == null ? "null" : "Model@" + System.identityHashCode(suppliedModel)) + ", errorExpected=" + errorExpected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete ContextBase implementation (Context is abstract).
        context = new ContextBase();
        // The analyser needs a model class – any concrete class will do.
        analyser = new RefContainerDependencyAnalyser(context, Object.class);
        // Use a fresh MIC for each test.
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        context = null;
        analyser = null;
        mic = null;
    }

    /* -------------------------------------------------------------
     *  Helper for creating a spy that allows verification of the
     *  protected addError(String) method.
     * ------------------------------------------------------------- */
    private RefContainerDependencyAnalyser spyAnalyser() {
        return spy(analyser);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the remaining scenarios.
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> errorScenarios() {
        return Stream.of(// both null – no error
        new ArgumentsHolder(null, null, false), // popped null, supplied non‑null – error
        new ArgumentsHolder(null, mock(Model.class), true), // supplied null, popped non‑null – error
        new ArgumentsHolder(mock(Model.class), null, true), // different objects with identical toString – error
        new ArgumentsHolder(createModelWithToString("SameContent"), createModelWithToString("SameContent"), true));
    }

    /**
     * Creates a mock {@link Model} whose {@code toString()} returns the supplied value.
     *
     * @param representation the string to be returned by {@code toString()}
     * @return a mock Model instance.
     */
    private static Model createModelWithToString(String representation) {
        Model mock = mock(Model.class);
        when(mock.toString()).thenReturn(representation);
        return mock;
    }

    /**
     * When the model popped from the {@link ModelInterpretationContext} is the same instance
     * that is passed to {@code postHandle}, no error should be recorded.
     */
    @Test
    void postHandle_whenPoppedModelMatches_shouldNotAddError() throws ModelHandlerException {
        // GIVEN
        Model model = mock(Model.class);
        mic.pushModel(model);
        RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
        // WHEN
        spyAnalyser.postHandle(mic, model);
        // THEN
        verify(spyAnalyser, never()).addError(anyString());
    }

    /**
     * When the model popped from the {@link ModelInterpretationContext} differs from the
     * model supplied to {@code postHandle}, an error should be added.
     */
    @Test
    void postHandle_whenPoppedModelDiffers_shouldAddError() throws ModelHandlerException {
        // GIVEN
        Model poppedModel = mock(Model.class);
        Model suppliedModel = mock(Model.class);
        mic.pushModel(poppedModel);
        RefContainerDependencyAnalyser spyAnalyser = spy(analyser);
        // WHEN
        spyAnalyser.postHandle(mic, suppliedModel);
        // THEN
        verify(spyAnalyser, times(1)).addError(argThat(msg -> msg != null && msg.contains("Popped")));
    }

    @ParameterizedTest(name = "{index}: popped={0}, supplied={1}, errorExpected={2}")
    @MethodSource("errorScenarios")
    void postHandle_variousCombinations(ArgumentsHolder holder) throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext micMock = mock(ModelInterpretationContext.class);
        when(micMock.popModel()).thenReturn(holder.poppedModel);
        RefContainerDependencyAnalyser spy = spyAnalyser();
        // WHEN
        spy.postHandle(micMock, holder.suppliedModel);
        // THEN
        if (holder.errorExpected) {
            verify(spy, times(1)).addError(anyString());
        } else {
            verify(spy, never()).addError(anyString());
        }
    }

    /* -------------------------------------------------------------
     *  3. Null ModelInterpretationContext – expect NPE.
     * ------------------------------------------------------------- */
    @Test
    void postHandle_whenMicIsNull_throwsNullPointerException() {
        // GIVEN
        Model model = mock(Model.class);
        RefContainerDependencyAnalyser spy = spyAnalyser();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spy.postHandle(null, model));
    }
}
