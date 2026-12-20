package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_isSupportedModelType_Test extends ContextAwareBase {

    /**
     * Mocked Logback context used by the handler.
     */
    private Context context;

    /**
     * Simple concrete Model implementation used for the “supported” case.
     */
    private static class TestModel extends Model {
        // No additional behaviour required for the test.
    }

    /**
     * Simple concrete Model implementation used for the “unsupported” case.
     */
    private static class OtherModel extends Model {
        // No additional behaviour required for the test.
    }

    /**
     * Minimal concrete subclass of {@link ModelHandlerBase} that declares
     * {@code TestModel} as the only supported model type.
     */
    private static class TestHandler extends ModelHandlerBase {

        TestHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return TestModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for this test.
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            // No‑op for this test.
        }
    }

    /**
     * Model that the handler declares as supported.
     */
    private static class SupportedModel extends Model {
        // No extra behaviour required.
    }

    /**
     * Sub‑class of {@link SupportedModel} – should also be accepted.
     */
    private static class DerivedSupportedModel extends SupportedModel {
        // No extra behaviour required.
    }

    /**
     * Model that is not supported by the handler.
     */
    private static class UnsupportedModel extends Model {
        // No extra behaviour required.
    }

    /**
     * Handler that supports {@link SupportedModel}.
     */
    private static class SupportedHandler extends ModelHandlerBase {

        SupportedHandler(Context ctx) {
            super(ctx);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for tests.
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            // No‑op for tests.
        }
    }

    /**
     * Handler that deliberately returns {@code null} for the supported class.
     */
    private static class NullSupportedHandler extends ModelHandlerBase {

        NullSupportedHandler(Context ctx) {
            super(ctx);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            // Simulate a mis‑configured handler.
            return null;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op.
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            // No‑op.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock Context for each test.
        context = mock(Context.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock invocations to avoid cross‑test interference.
        clearInvocations(context);
    }

    private static Stream<Arguments> supportedModelProvider() {
        return Stream.of(
                Arguments.of(new SupportedModel(), "exact supported type"),
                Arguments.of(new DerivedSupportedModel(), "sub‑class of supported type")
        );
    }

    @Test
    void isSupportedModelType_returnsTrueWhenModelMatchesSupportedClass() {
        // given
        TestModel model = new TestModel();
        TestHandler handler = new TestHandler(context);
        // when
        boolean supported = handler.isSupportedModelType(model);
        // then
        assertTrue(supported, "Handler should report true for a supported model type");
    }

    @Test
    void isSupportedModelType_returnsFalseAndLogsErrorWhenModelDoesNotMatchSupportedClass() {
        // given
        OtherModel model = new OtherModel();
        TestHandler realHandler = new TestHandler(context);
        // Spy on the concrete handler to verify the protected addError call.
        TestHandler handler = spy(realHandler);
        // when
        boolean supported = handler.isSupportedModelType(model);
        // then
        assertFalse(supported, "Handler should report false for an unsupported model type");
        // Verify that addError was invoked with a message containing the supported class name.
        verify(handler).addError(argThat(msg ->
                msg != null
                        && msg.contains(TestHandler.class.getSimpleName())
                        && msg.contains(TestModel.class.getName())));
    }

    @ParameterizedTest(name = "Supported model test – {1}")
    @MethodSource("supportedModelProvider")
    void isSupportedModelType_returnsTrueForSupportedModels(Model model, String description) {
        // given
        SupportedHandler realHandler = new SupportedHandler(context);
        // spy to verify no error is logged
        SupportedHandler handler = spy(realHandler);
        // when
        boolean result = handler.isSupportedModelType(model);
        // then
        assertTrue(result, "Handler should return true for supported model: " + description);
        // No error should be logged for a supported model.
        verify(handler, never()).addError(anyString());
    }

    @Test
    void isSupportedModelType_returnsFalseAndLogsErrorWhenModelIsUnsupported() {
        // given
        UnsupportedModel model = new UnsupportedModel();
        SupportedHandler realHandler = new SupportedHandler(context);
        SupportedHandler handler = spy(realHandler);
        // when
        boolean result = handler.isSupportedModelType(model);
        // then
        assertFalse(result, "Handler should return false for an unsupported model");
        verify(handler).addError(argThat(msg ->
                msg != null
                        && msg.contains(SupportedHandler.class.getSimpleName())
                        && msg.contains(SupportedModel.class.getName())));
    }

    @Test
    void isSupportedModelType_returnsFalseAndLogsErrorWhenModelIsNull() {
        // given
        Model nullModel = null;
        SupportedHandler realHandler = new SupportedHandler(context);
        SupportedHandler handler = spy(realHandler);
        // when
        boolean result = handler.isSupportedModelType(nullModel);
        // then
        assertFalse(result, "Handler should return false when the model argument is null");
        verify(handler).addError(argThat(msg ->
                msg != null
                        && msg.contains(SupportedHandler.class.getSimpleName())
                        && msg.contains(SupportedModel.class.getName())));
    }

    @Test
    void isSupportedModelType_throwsNullPointerExceptionWhenSupportedClassIsNull() {
        // given
        SupportedModel model = new SupportedModel();
        NullSupportedHandler handler = new NullSupportedHandler(context);
        // when / then
        assertThrows(NullPointerException.class,
                () -> handler.isSupportedModelType(model),
                "Calling isSupportedModelType with a handler that returns null from getSupportedModelClass() should throw NPE");
    }
}