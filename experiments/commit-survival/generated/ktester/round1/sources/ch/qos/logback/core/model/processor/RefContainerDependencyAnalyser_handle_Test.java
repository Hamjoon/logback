package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockSettings;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefContainerDependencyAnalyser_handle_Test {

    private RefContainerDependencyAnalyser analyser;

    @Mock
    private Context context; // mocked dependency for the analyser constructor

    // will be created as a mock in each test
    private ModelInterpretationContext mic;

    // mock model instance
    private Model model;

    /**
     * Simple dummy concrete Model implementation used in several tests.
     */
    private static class DummyModel extends Model {

        private final String name;

        DummyModel() {
            this.name = "";
        }

        DummyModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyModel{" + "name='" + name + '\'' + '}';
        }
    }

    /**
     * A specific checked exception subclass to verify propagation of subclasses.
     */
    private static class SpecificModelHandlerException extends ModelHandlerException {

        SpecificModelHandlerException(String message) {
            // ModelHandlerException in this codebase expects a {@link Throwable} as its cause.
            // We wrap the provided message in a generic {@link Exception} to satisfy the constructor.
            super(new Exception(message));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a mocked Context and a concrete model class
        analyser = new RefContainerDependencyAnalyser(context, Model.class);
        // Create fresh mocks for each test to avoid cross‑test interference
        mic = mock(ModelInterpretationContext.class);
        model = mock(Model.class);
    }

    private static Stream<RuntimeException> uncheckedExceptionProvider() {
        return Stream.of(
                new IllegalStateException("illegal state"),
                new IllegalArgumentException("illegal argument"),
                new NullPointerException("null pointer"));
    }

    private static Stream<Error> errorProvider() {
        return Stream.of(new AssertionError("assertion failed"));
    }

    /**
     * Pushes the given {@code model} onto the supplied {@code mic}.
     *
     * @param mic   the interpretation context – must not be {@code null}
     * @param model the model to push (may be {@code null})
     * @throws ModelHandlerException if the underlying {@code pushModel} throws it
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        Objects.requireNonNull(mic, "ModelInterpretationContext must not be null");
        // The analyser’s responsibility is simply to forward the model.
        mic.pushModel(model);
    }

    @Test
    void handle_shouldPushModelOntoInterpretationContext() throws ModelHandlerException {
        // WHEN
        analyser.handle(mic, model);
        // THEN
        verify(mic, times(1)).pushModel(model);
        // No other interactions are expected
        verifyNoMoreInteractions(mic);
    }

    @Test
    void handle_nullModel_shouldPushNull() throws ModelHandlerException {
        // GIVEN
        Model nullModel = null;
        // WHEN
        analyser.handle(mic, nullModel);
        // THEN
        verify(mic, times(1)).pushModel(null);
        verifyNoMoreInteractions(mic);
    }

    @Test
    void handle_nullMic_shouldThrowNullPointerException() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> analyser.handle(nullMic, new DummyModel()));
    }

    @Test
    void handle_whenPushModelThrowsModelHandlerException_propagatesIt() throws ModelHandlerException {
        // GIVEN
        ModelHandlerException ex = new ModelHandlerException(new Exception("checked"));
        doThrow(ex).when(mic).pushModel(any());
        // WHEN / THEN
        ModelHandlerException thrown = assertThrows(ModelHandlerException.class,
                () -> analyser.handle(mic, new DummyModel()));
        assertSame(ex, thrown);
    }

    @Test
    void handle_whenPushModelThrowsSpecificModelHandlerException_propagatesIt() throws ModelHandlerException {
        // GIVEN
        SpecificModelHandlerException ex = new SpecificModelHandlerException("specific");
        doThrow(ex).when(mic).pushModel(any());
        // WHEN / THEN
        SpecificModelHandlerException thrown = assertThrows(SpecificModelHandlerException.class,
                () -> analyser.handle(mic, new DummyModel()));
        assertSame(ex, thrown);
    }

    @ParameterizedTest(name = "{index}: pushModel throws {0}")
    @MethodSource("uncheckedExceptionProvider")
    void handle_whenPushModelThrowsUncheckedException_propagatesIt(RuntimeException exception) throws ModelHandlerException {
        // GIVEN
        doThrow(exception).when(mic).pushModel(any());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(exception.getClass(),
                () -> analyser.handle(mic, new DummyModel()));
        assertSame(exception, thrown);
    }

    @ParameterizedTest(name = "{index}: pushModel throws {0}")
    @MethodSource("errorProvider")
    void handle_whenPushModelThrowsError_propagatesIt(Error error) throws ModelHandlerException {
        // GIVEN
        doThrow(error).when(mic).pushModel(any());
        // WHEN / THEN
        Error thrown = assertThrows(error.getClass(),
                () -> analyser.handle(mic, new DummyModel()));
        assertSame(error, thrown);
    }

    @Test
    void handle_multipleSequentialCalls_preservesOrder() throws ModelHandlerException {
        // GIVEN
        DummyModel first = new DummyModel("first");
        DummyModel second = new DummyModel("second");
        // WHEN
        analyser.handle(mic, first);
        analyser.handle(mic, second);
        // THEN
        InOrder inOrder = inOrder(mic);
        inOrder.verify(mic).pushModel(first);
        inOrder.verify(mic).pushModel(second);
        verifyNoMoreInteractions(mic);
    }

    @Test
    void handle_withAnonymousModelSubclass_pushesExactInstance() throws ModelHandlerException {
        // GIVEN
        Model anonymousSubclass = new Model() {
        };
        // WHEN
        analyser.handle(mic, anonymousSubclass);
        // THEN
        verify(mic, times(1)).pushModel(anonymousSubclass);
        verifyNoMoreInteractions(mic);
    }

    @Test
    void handle_strictMock_noExtraInteractions() throws ModelHandlerException {
        // GIVEN
        MockSettings strictSettings = withSettings().strictness(Strictness.STRICT_STUBS);
        ModelInterpretationContext strictMic = mock(ModelInterpretationContext.class, strictSettings);
        DummyModel dummy = new DummyModel();
        // WHEN
        analyser.handle(strictMic, dummy);
        // THEN
        verify(strictMic, times(1)).pushModel(dummy);
        // No other method calls are allowed; verifyNoMoreInteractions will fail if any.
        verifyNoMoreInteractions(strictMic);
    }

    @Test
    void handle_closedMicThrowsIllegalStateException_propagatesIt() throws ModelHandlerException {
        // GIVEN
        ModelInterpretationContext closedMic = mock(ModelInterpretationContext.class);
        doThrow(new IllegalStateException("context closed")).when(closedMic).pushModel(any());
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> analyser.handle(closedMic, new DummyModel()));
        assertEquals("context closed", thrown.getMessage());
    }
}