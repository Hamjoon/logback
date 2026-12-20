package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_instantiateHandler_Test {

    private Context mockContext;

    private ModelInterpretationContext mic;

    private DefaultProcessor processor;

    /**
     * Handler with a constructor that takes only a {@link Context}.
     */
    public static class HandlerWithContext extends ModelHandlerBase {

        public HandlerWithContext(Context ctx) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for test purposes
        }
    }

    /**
     * Handler with a constructor that takes {@link Context} and {@link BeanDescriptionCache}.
     */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {

        public HandlerWithContextAndBDC(Context ctx, BeanDescriptionCache bdc) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op for test purposes
        }
    }

    /**
     * Handler that does NOT provide any of the expected constructors.
     */
    public static class HandlerWithoutSuitableConstructor extends ModelHandlerBase {

        public HandlerWithoutSuitableConstructor() {
            // Pass a null context – the processor will never use this instance
            // because it cannot find a suitable constructor via reflection.
            super(null);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op
        }
    }

    /**
     * Abstract handler – instantiation via reflection will throw {@link InstantiationException}.
     */
    public abstract static class AbstractHandler extends ModelHandlerBase {

        public AbstractHandler(Context ctx) {
            super(ctx);
        }
    }

    /**
     * Handler whose constructor throws a checked exception that is wrapped in {@link InvocationTargetException}.
     */
    public static class HandlerThrowsCheckedException extends ModelHandlerBase {

        public HandlerThrowsCheckedException(Context ctx) throws Exception {
            super(ctx);
            throw new Exception("simulated checked exception");
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op
        }
    }

    /**
     * Handler whose constructor throws an unchecked {@link IllegalArgumentException}.
     */
    public static class HandlerThrowsIllegalArgument extends ModelHandlerBase {

        public HandlerThrowsIllegalArgument(Context ctx) {
            super(ctx);
            throw new IllegalArgumentException("simulated illegal argument");
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op
        }
    }

    /**
     * Simple holder for parameterised test data.
     */
    private static class ExceptionScenario {

        final Class<? extends ModelHandlerBase> handlerClass;

        final String exceptionName;

        ExceptionScenario(Class<? extends ModelHandlerBase> handlerClass, String exceptionName) {
            this.handlerClass = handlerClass;
            this.exceptionName = exceptionName;
        }

        @Override
        public String toString() {
            return handlerClass.getSimpleName() + " → " + exceptionName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A mock Context is sufficient – the processor only stores it.
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(new ExceptionScenario(AbstractHandler.class, "InstantiationException"), new ExceptionScenario(HandlerThrowsCheckedException.class, "InvocationTargetException"), new ExceptionScenario(HandlerThrowsIllegalArgument.class, "IllegalArgumentException"));
    }

    @Test
    void instantiateHandler_findsContextConstructor() {
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithContext.class);
        assertNotNull(result, "Handler should be instantiated");
        assertTrue(result instanceof HandlerWithContext, "Returned instance should be of type HandlerWithContext");
    }

    @Test
    void instantiateHandler_findsContextAndBDConstructor() {
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull(result, "Handler should be instantiated");
        assertTrue(result instanceof HandlerWithContextAndBDC, "Returned instance should be of type HandlerWithContextAndBDC");
    }

    @Test
    void instantiateHandler_noSuitableConstructor_logsErrorAndReturnsNull() {
        DefaultProcessor spyProcessor = Mockito.spy(processor);
        ModelHandlerBase result = spyProcessor.instantiateHandler(HandlerWithoutSuitableConstructor.class);
        assertNull(result, "When no suitable constructor exists, null should be returned");
        verify(spyProcessor, atLeastOnce()).addError(contains(HandlerWithoutSuitableConstructor.class.getName()));
    }

    @Test
    void instantiateHandler_findsContextAndBDCConstructor() {
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        assertNotNull(result, "Handler should be instantiated");
        assertTrue(result instanceof HandlerWithContextAndBDC, "Returned instance should be of type HandlerWithContextAndBDC");
    }

    @Test
    void instantiateHandler_constructorThrowsInstantiationException_returnsNull() {
        DefaultProcessor spyProcessor = Mockito.spy(processor);
        ModelHandlerBase result = spyProcessor.instantiateHandler(AbstractHandler.class);
        assertNull(result, "InstantiationException should lead to a null result");
        verify(spyProcessor, atLeastOnce()).addError(contains(AbstractHandler.class.getName()));
    }

    @Test
    void instantiateHandler_constructorThrowsInvocationTargetException_returnsNull() {
        DefaultProcessor spyProcessor = Mockito.spy(processor);
        ModelHandlerBase result = spyProcessor.instantiateHandler(HandlerThrowsCheckedException.class);
        assertNull(result, "InvocationTargetException should lead to a null result");
        verify(spyProcessor, atLeastOnce()).addError(contains(HandlerThrowsCheckedException.class.getName()));
    }

    @Test
    void instantiateHandler_constructorThrowsIllegalArgumentException_returnsNull() {
        DefaultProcessor spyProcessor = Mockito.spy(processor);
        ModelHandlerBase result = spyProcessor.instantiateHandler(HandlerThrowsIllegalArgument.class);
        assertNull(result, "IllegalArgumentException should lead to a null result");
        verify(spyProcessor, atLeastOnce()).addError(contains(HandlerThrowsIllegalArgument.class.getName()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionScenarios")
    void instantiateHandler_exceptionScenarios(ExceptionScenario scenario) {
        DefaultProcessor spy = Mockito.spy(processor);
        ModelHandlerBase result = spy.instantiateHandler(scenario.handlerClass);
        assertNull(result, "Expected null when " + scenario.exceptionName + " occurs");
        verify(spy, atLeastOnce()).addError(contains(scenario.handlerClass.getName()));
    }
}
