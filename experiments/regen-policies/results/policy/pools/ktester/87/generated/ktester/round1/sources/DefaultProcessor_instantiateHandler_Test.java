package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_instantiateHandler_Test {

    private Context context;

    private ModelInterpretationContext mic;

    // will be spied
    private DefaultProcessor processor;

    /**
     * Handler that exposes a public constructor taking only a {@link Context}.
     */
    public static class HandlerWithContext extends ModelHandlerBase {

        public HandlerWithContext(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Handler that exposes a public constructor taking {@link Context}
     * and {@link BeanDescriptionCache}.
     */
    public static class HandlerWithContextAndBDC extends ModelHandlerBase {

        public HandlerWithContextAndBDC(Context context, BeanDescriptionCache bdc) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Handler that does NOT have any of the expected constructors.
     */
    public static class HandlerWithoutSuitableConstructor extends ModelHandlerBase {

        public HandlerWithoutSuitableConstructor() {
            // call the required super‑constructor with a dummy context
            super(new ContextBase());
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Both constructors are public – the single‑arg one must be chosen.
     */
    public static class HandlerWithBothConstructors extends ModelHandlerBase {

        public HandlerWithBothConstructors(Context context) {
            super(context);
        }

        public HandlerWithBothConstructors(Context context, BeanDescriptionCache bdc) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * No public constructor that matches the expected signatures.
     */
    public static class HandlerWithoutConstructor extends ModelHandlerBase {

        public HandlerWithoutConstructor() {
            super(new ContextBase());
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Private (Context) constructor – reflection should fail with IllegalAccessException.
     */
    public static class HandlerPrivateContextConstructor extends ModelHandlerBase {

        private HandlerPrivateContextConstructor(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Abstract handler with a public (Context) constructor – instantiation should fail.
     */
    public static abstract class AbstractHandler extends ModelHandlerBase {

        public AbstractHandler(Context context) {
            super(context);
        }
        // No implementation of {@code handle} – remains abstract.
    }

    /**
     * Public (Context) constructor that throws a RuntimeException.
     */
    public static class HandlerContextConstructorThrows extends ModelHandlerBase {

        public HandlerContextConstructorThrows(Context context) {
            super(context);
            throw new RuntimeException("intentional failure");
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Private (Context, BeanDescriptionCache) constructor – illegal‑access scenario.
     */
    public static class HandlerPrivateBDCConstructor extends ModelHandlerBase {

        private HandlerPrivateBDCConstructor(Context context, BeanDescriptionCache bdc) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    /**
     * Public (Context, BeanDescriptionCache) constructor that throws a RuntimeException.
     */
    public static class HandlerBDCConstructorThrows extends ModelHandlerBase {

        public HandlerBDCConstructorThrows(Context context, BeanDescriptionCache bdc) {
            super(context);
            throw new RuntimeException("intentional BDC failure");
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A real Context implementation – ContextBase – is sufficient for the test.
        context = new ContextBase();
        // ModelInterpretationContext needs a Context; we can use the real implementation.
        mic = new ModelInterpretationContext(context);
        // Create a spy so we can verify that addError(..) is invoked.
        processor = Mockito.spy(new DefaultProcessor(context, mic));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy between tests to avoid cross‑test interaction.
        Mockito.reset(processor);
    }

    static Stream<Arguments> contextConstructorProvider() {
        return Stream.of(Arguments.of(HandlerWithContext.class, HandlerWithContext.class), Arguments.of(HandlerWithBothConstructors.class, HandlerWithBothConstructors.class));
    }

    static Stream<Arguments> noSuitableConstructorProvider() {
        return Stream.of(Arguments.of(HandlerWithoutConstructor.class));
    }

    static Stream<Arguments> illegalAccessContextProvider() {
        return Stream.of(Arguments.of(HandlerPrivateContextConstructor.class));
    }

    static Stream<Arguments> instantiationExceptionProvider() {
        return Stream.of(Arguments.of(AbstractHandler.class));
    }

    static Stream<Arguments> invocationTargetExceptionContextProvider() {
        return Stream.of(Arguments.of(HandlerContextConstructorThrows.class));
    }

    static Stream<Arguments> illegalAccessBDCProvider() {
        return Stream.of(Arguments.of(HandlerPrivateBDCConstructor.class));
    }

    static Stream<Arguments> invocationTargetExceptionBDCProvider() {
        return Stream.of(Arguments.of(HandlerBDCConstructorThrows.class));
    }

    @Test
    void instantiateHandler_findsContextConstructor() {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithContext.class);
        // THEN
        assertNotNull(result, "Handler should be instantiated when a (Context) constructor exists");
        assertTrue(result instanceof HandlerWithContext, "Returned instance should be of the requested handler type");
        // No error should have been logged.
        verify(processor, never()).addError(anyString());
    }

    @Test
    void instantiateHandler_findsContextAndBDConstructor() {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithContextAndBDC.class);
        // THEN
        assertNotNull(result, "Handler should be instantiated when a (Context, BeanDescriptionCache) constructor exists");
        assertTrue(result instanceof HandlerWithContextAndBDC, "Returned instance should be of the requested handler type");
        // No error should have been logged.
        verify(processor, never()).addError(anyString());
    }

    @Test
    void instantiateHandler_noSuitableConstructor_returnsNullAndLogsError() {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(HandlerWithoutSuitableConstructor.class);
        // THEN
        assertNull(result, "Handler should be null when no suitable constructor is found");
        // Verify that an error message containing the class name was recorded.
        verify(processor, times(1)).addError(contains(HandlerWithoutSuitableConstructor.class.getName()));
    }

    @ParameterizedTest(name = "[{index}] illegal‑access (Context) constructor for {0}")
    @MethodSource("illegalAccessContextProvider")
    void instantiateHandler_illegalAccessContextConstructor_returnsNullAndLogsError(Class<? extends ModelHandlerBase> handlerClass) {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(handlerClass);
        // THEN
        assertNull(result, "Handler should be null when the (Context) constructor is not accessible");
        verify(processor, times(1)).addError(contains(handlerClass.getName()));
    }

    @ParameterizedTest(name = "[{index}] instantiation exception for abstract handler {0}")
    @MethodSource("instantiationExceptionProvider")
    void instantiateHandler_instantiationException_returnsNullAndLogsError(Class<? extends ModelHandlerBase> handlerClass) {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(handlerClass);
        // THEN
        assertNull(result, "Handler should be null when it is abstract and cannot be instantiated");
        verify(processor, times(1)).addError(contains(handlerClass.getName()));
    }

    @ParameterizedTest(name = "[{index}] constructor throws exception (Context) for {0}")
    @MethodSource("invocationTargetExceptionContextProvider")
    void instantiateHandler_invocationTargetException_context_returnsNullAndLogsError(Class<? extends ModelHandlerBase> handlerClass) {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(handlerClass);
        // THEN
        assertNull(result, "Handler should be null when its (Context) constructor throws an exception");
        verify(processor, times(1)).addError(contains(handlerClass.getName()));
    }

    @ParameterizedTest(name = "[{index}] illegal‑access (Context, BDC) constructor for {0}")
    @MethodSource("illegalAccessBDCProvider")
    void instantiateHandler_illegalAccessBDCConstructor_returnsNullAndLogsError(Class<? extends ModelHandlerBase> handlerClass) {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(handlerClass);
        // THEN
        assertNull(result, "Handler should be null when the (Context, BDC) constructor is not accessible");
        verify(processor, times(1)).addError(contains(handlerClass.getName()));
    }

    @ParameterizedTest(name = "[{index}] constructor throws exception (Context, BDC) for {0}")
    @MethodSource("invocationTargetExceptionBDCProvider")
    void instantiateHandler_invocationTargetException_bdc_returnsNullAndLogsError(Class<? extends ModelHandlerBase> handlerClass) {
        // WHEN
        ModelHandlerBase result = processor.instantiateHandler(handlerClass);
        // THEN
        assertNull(result, "Handler should be null when its (Context, BDC) constructor throws an exception");
        verify(processor, times(1)).addError(contains(handlerClass.getName()));
    }
}
