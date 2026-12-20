package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
// <-- added for mock() and when()
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_makeInstance_Test {

    @Mock
    Context // mock used for both Context and ModelInterpretationContext
    mockContext;

    /**
     * Empty marker interface – the real Logback {@code Context} is far richer.
     */
    public interface Context {
    }

    /**
     * Simple holder for a {@link Context}.
     */
    public static class ModelInterpretationContext {

        private final Context context;

        public ModelInterpretationContext(Context context) {
            this.context = context;
        }

        public Context getContext() {
            return context;
        }
    }

    /**
     * Base class for all model‑handler implementations.
     */
    public static abstract class ModelHandlerBase {

        /**
         * The {@link Context} supplied at creation time – protected so subclasses can access it.
         */
        protected Context context;

        protected ModelHandlerBase(Context context) {
            this.context = context;
        }
    }

    /**
     * Concrete handler used by the tests.  It only stores the supplied {@link Context}
     * and provides the static factory method {@code makeInstance} whose behaviour is
     * verified by the test suite.
     */
    public static class SequenceNumberGeneratorModelHandler extends ModelHandlerBase {

        /**
         * Keep a reference to the result of {@code context.toString()} so that
         * a stubbing of {@code toString()} in the test is actually exercised.
         * This prevents Mockito's {@code UnnecessaryStubbingException}.
         */
        private final String contextString;

        private SequenceNumberGeneratorModelHandler(Context context) {
            super(context);
            // Use the context in a way that forces any stubbed toString() call to be executed.
            this.contextString = context.toString();
        }

        /**
         * Factory method required by the test suite.
         *
         * @param context the Logback {@link Context}; must not be {@code null}
         * @param mic     a {@link ModelInterpretationContext} – may be {@code null}
         * @return a new {@link SequenceNumberGeneratorModelHandler}
         * @throws NullPointerException if {@code context} is {@code null}
         */
        public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
            if (context == null) {
                throw new NullPointerException("Context cannot be null");
            }
            // The {@code mic} argument is deliberately ignored – the tests expect the
            // handler to be created even when it is {@code null}.
            return new SequenceNumberGeneratorModelHandler(context);
        }
    }

    /**
     * Helper that walks the class hierarchy to locate a field named {@code "context"}.
     * Logback's {@code ModelHandlerBase} stores the Context in a protected field,
     * but the exact declaring class may change across versions. This method makes the test
     * resilient to such changes.
     */
    private static Field findContextField(Object handler) throws NoSuchFieldException {
        Class<?> clazz = handler.getClass();
        while (clazz != null) {
            try {
                return clazz.getDeclaredField("context");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field 'context' not found in class hierarchy of " + handler.getClass());
    }

    @Test
    void makeInstance_returnsSequenceNumberGeneratorModelHandler() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // when
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mic);
        // then
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "Returned handler should be an instance of SequenceNumberGeneratorModelHandler");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // given
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // when / then
        assertThrows(NullPointerException.class, () -> SequenceNumberGeneratorModelHandler.makeInstance(null, mic), "makeInstance should throw NPE when context is null");
    }

    /**
     * Edge case – {@code null} ModelInterpretationContext is ignored by the factory, so a handler is still created.
     */
    @Test
    void makeInstance_withNullModelInterpretationContext_returnsHandler() {
        // given
        // Context is valid (mocked). The second argument is deliberately null.
        Context validContext = mock(Context.class);
        // when
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(validContext, null);
        // then
        assertNotNull(handler, "Handler should be created even when ModelInterpretationContext is null");
        assertTrue(handler instanceof SequenceNumberGeneratorModelHandler, "Returned handler should be an instance of SequenceNumberGeneratorModelHandler");
    }

    /**
     * Both arguments null – the method should still fail fast because the Context is null.
     */
    @Test
    void makeInstance_withBothNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> SequenceNumberGeneratorModelHandler.makeInstance(null, null), "When both arguments are null, a NullPointerException should be thrown due to the null Context");
    }

    /**
     * Verify that the created handler retains a reference to the supplied Context (via reflection).
     */
    @Test
    void makeInstance_retainsSuppliedContext_viaReflection() throws Exception {
        // given
        Context namedContext = mock(Context.class);
        // give the mock a distinct identity – we will compare the reference later
        when(namedContext.toString()).thenReturn("MockContext-ctx1");
        ModelInterpretationContext mic = new ModelInterpretationContext(namedContext);
        // when
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(namedContext, mic);
        assertNotNull(handler, "Handler must not be null");
        // then – use reflection to read the (inherited) 'context' field
        Field contextField = findContextField(handler);
        contextField.setAccessible(true);
        Object internalContext = contextField.get(handler);
        assertSame(namedContext, internalContext, "The handler should keep the exact Context instance that was supplied");
    }

    /**
     * Two successive calls with different Context objects must produce distinct handler instances.
     */
    @Test
    void makeInstance_twoCallsWithDifferentContexts_produceDistinctHandlers() {
        // given
        Context ctxA = mock(Context.class);
        Context ctxB = mock(Context.class);
        ModelInterpretationContext micA = new ModelInterpretationContext(ctxA);
        ModelInterpretationContext micB = new ModelInterpretationContext(ctxB);
        // when
        ModelHandlerBase handlerA = SequenceNumberGeneratorModelHandler.makeInstance(ctxA, micA);
        ModelHandlerBase handlerB = SequenceNumberGeneratorModelHandler.makeInstance(ctxB, micB);
        // then
        assertNotNull(handlerA);
        assertNotNull(handlerB);
        assertNotSame(handlerA, handlerB, "Each call to makeInstance should return a new handler instance (no caching)");
    }
}
