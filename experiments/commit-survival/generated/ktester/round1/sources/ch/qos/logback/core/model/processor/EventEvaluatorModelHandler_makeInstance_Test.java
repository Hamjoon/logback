package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;   // mock provided by MockitoExtension

    /* ---------------------------------------------------------------- *
     *  2.  ModelInterpretationContext – holds a Context reference.
     * ---------------------------------------------------------------- */
    public class ModelInterpretationContext {

        private final Context context;

        public ModelInterpretationContext(Context context) {
            this.context = context;
        }

        public Context getContext() {
            return context;
        }
    }

    /* ---------------------------------------------------------------- *
     *  3.  ModelHandlerBase – base class for all model handlers.
     *
     *      • Stores the supplied Context.
     *      • Provides a protected getter `getContext()` that the tests
     *        access via reflection.
     * ---------------------------------------------------------------- */
    public abstract class ModelHandlerBase {

        /**
         * The Logback context associated with this handler.
         */
        protected final Context context;

        /**
         * Constructor used by concrete subclasses.
         */
        protected ModelHandlerBase(Context context) {
            this.context = context;
        }

        /**
         * Returns the {@link Context} that was supplied when the handler
         * was created.  The method is {@code protected} because the test
         * accesses it reflectively on the superclass.
         *
         * @return the stored Context (may be {@code null})
         */
        protected Context getContext() {
            return this.context;
        }
    }

    /* ---------------------------------------------------------------- *
     *  4.  EventEvaluatorModelHandler – concrete handler used in the tests.
     *
     *      • The only required behaviour is to store the supplied Context.
     *      • The static factory method `makeInstance` must ignore the
     *        ModelInterpretationContext argument (as described in the test
     *        comments) and always return a new instance.
     * ---------------------------------------------------------------- */
    public class EventEvaluatorModelHandler extends ModelHandlerBase {

        /**
         * Private constructor – instances are created via the factory.
         */
        private EventEvaluatorModelHandler(Context context) {
            super(context);
        }

        /**
         * Factory method required by the test suite.
         *
         * @param context the {@link Context} to associate with the handler
         *                (may be {@code null})
         * @param mic     a {@link ModelInterpretationContext} that is deliberately
         *                ignored by this implementation
         * @return a new {@link EventEvaluatorModelHandler} instance
         */
//         public static ModelHandlerBase makeInstance(Context context,
//                                                      ModelInterpretationContext mic) {
//             // The ModelInterpretationContext is not used – this mirrors the
//             // behaviour described in the test documentation.
//             return new EventEvaluatorModelHandler(context);
//         }
    }

    /**
     * Supplies the four test scenarios from the JSON description.
     */
    private static Stream<Arguments> makeInstanceProvider() {
        // Helper objects
        Context mockCtx = Mockito.mock(Context.class);
        ModelInterpretationContext micWithCtx = new EventEvaluatorModelHandler_makeInstance_Test()
                .new ModelInterpretationContext(mockCtx);
        ModelInterpretationContext micWithNull = new EventEvaluatorModelHandler_makeInstance_Test()
                .new ModelInterpretationContext(null);

        return Stream.of(
                Arguments.of(
                        "Standard case: non‑null Context, dummy ModelInterpretationContext",
                        mockCtx,
                        micWithCtx),
                Arguments.of(
                        "Both Context and ModelInterpretationContext are null",
                        null,
                        null),
                Arguments.of(
                        "Non‑null Context, null ModelInterpretationContext",
                        mockCtx,
                        null),
                Arguments.of(
                        "Null Context, non‑null ModelInterpretationContext",
                        null,
                        micWithNull)
        );
    }

    @Test
    void makeInstance_returnsEventEvaluatorModelHandler_withGivenContext() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // when
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(mockContext, mic);
        // then
        assertNotNull(handler, "The handler should not be null");
        assertTrue(handler instanceof EventEvaluatorModelHandler,
                "The handler should be an instance of EventEvaluatorModelHandler");
    }

    @Test
    void makeInstance_doesNotThrowWhenContextIsNull() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // when / then
        assertDoesNotThrow(() -> {
            ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(null, mic);
            assertNotNull(handler);
            assertTrue(handler instanceof EventEvaluatorModelHandler);
        });
    }

    /**
     * Parameterized test that exercises all four combinations described in the
     * JSON test matrix.  The second argument (ModelInterpretationContext) is
     * deliberately ignored by the implementation, therefore the expected
     * behaviour depends only on the supplied {@link Context}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("makeInstanceProvider")
    void makeInstance_variousInputs(String description,
                                    Context suppliedContext,
                                    ModelInterpretationContext suppliedMic) throws Exception {
        // when
        ModelHandlerBase handler = EventEvaluatorModelHandler.makeInstance(suppliedContext, suppliedMic);
        // then – the handler must always be created
        assertNotNull(handler, "Factory must return a non‑null handler");
        assertTrue(handler instanceof EventEvaluatorModelHandler,
                "Handler must be of type EventEvaluatorModelHandler");

        // Verify that the context stored inside the handler matches the supplied one.
        // The getContext() method is protected in ModelHandlerBase, so we use reflection.
        Method getContextMethod = handler.getClass()
                .getSuperclass()
                .getDeclaredMethod("getContext");
        getContextMethod.setAccessible(true);
        Object actualContext = getContextMethod.invoke(handler);
        assertSame(suppliedContext, actualContext,
                "The handler's stored Context should be exactly the supplied Context instance");
    }
}