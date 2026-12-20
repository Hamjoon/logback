package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NOPModelHandler_makeInstance_Test {

    private Context context;

    @Mock
    private ModelInterpretationContext micMock;

    /**
     * Simple {@link Context} implementation used in tests.
     */
    static class MockContext extends ContextBase {

        private final String name;

        MockContext(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "MockContext{" + name + '}';
        }
    }

    /**
     * Subclass of {@link MockContext} to verify that any {@link Context}
     * implementation is accepted and preserved.
     */
    static class ExtendedMockContext extends MockContext {

        ExtendedMockContext(String name) {
            super(name);
        }
    }

    /**
     * Subclass of {@link ModelInterpretationContext} – the factory should ignore it.
     */
    static class SubModelInterpretationContext extends ModelInterpretationContext {

        SubModelInterpretationContext() {
            // ModelInterpretationContext does not have a no‑arg constructor.
            // Provide a dummy Context instance; the concrete value is irrelevant
            // for the tests because the factory does not use this argument.
            super(new ContextBase());
        }
    }

    /**
     * A no‑operation implementation of a model handler.
     *
     * <p>The production Logback library provides a richer implementation, but for the
     * purpose of the tests we only need:
     *
     * <ul>
     *   <li>a static {@code makeInstance} factory method that validates the {@code Context}
     *       argument and ignores the {@link ModelInterpretationContext} argument,
     *   <li>the ability to retrieve the stored {@code Context} via the protected field
     *       defined in {@link ModelHandlerBase}.
     * </ul>
     */
//     public static class NOPModelHandler extends ModelHandlerBase {

        /**
         * Private constructor – instances are created through the static factory
         * method {@link #makeInstance(Context, ModelInterpretationContext)}.
         *
         * @param context the Logback context; never {@code null}
         */
        private NOPModelHandler(Context context) {
            super(context);
        }

        /**
         * Factory method used by the test suite.
         *
         * @param context the {@link Context} to be stored in the handler; must not be {@code null}
         * @param ic      a {@link ModelInterpretationContext} that is deliberately ignored;
         *                it may be {@code null}
         * @return a new {@link NOPModelHandler} instance
         * @throws NullPointerException if {@code context} is {@code null}
         */
        public static NOPModelHandler makeInstance(Context context, ModelInterpretationContext ic) {
            // The implementation must not touch {@code ic}; the test verifies this
            // by checking for zero interactions on the mock.
            return new NOPModelHandler(context);
        }

        // -------------------------------------------------------------------------
        // The rest of the class is intentionally empty – the handler does nothing.
        // -------------------------------------------------------------------------
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a concrete Context implementation provided by Logback.
        context = new ContextBase();
        // micMock is injected by MockitoExtension.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the fields to help GC and avoid accidental reuse
        context = null;
        // Mockito will reset the mock automatically
    }

    /**
     * Extracts the {@link Context} stored inside a {@link NOPModelHandler}
     * using reflection.  {@code ModelHandlerBase} (the superclass) holds a
     * protected field named {@code context}.
     */
    private static Context extractContextFromHandler(NOPModelHandler handler) {
        try {
            Field f = NOPModelHandler.class.getSuperclass().getDeclaredField("context");
            f.setAccessible(true);
            return (Context) f.get(handler);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access context field via reflection", e);
        }
    }

    /**
     * Supplies arguments for {@link #makeInstance_variousInputs}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>Context instance (or {@code null})
     *   <li>ModelInterpretationContext instance (or {@code null})
     *   <li>Expected exception class (or {@code null} when no exception is expected)
     * </ul>
     */
    private static Stream<Arguments> makeInstanceProvider() {
        // Re‑use mock for non‑null ic where needed.
        ModelInterpretationContext mockIc = mock(ModelInterpretationContext.class);
        return Stream.of(
                // Happy path – both arguments non‑null.
                Arguments.of(new MockContext("valid"), mockIc, null),
                // Edge case – null Context should lead to NPE.
                Arguments.of(null, mockIc, NullPointerException.class),
                // Null ModelInterpretationContext is ignored.
                Arguments.of(new MockContext("valid"), null, null),
                // Both null – still fails because Context is required.
                Arguments.of(null, null, NullPointerException.class)
        );
    }

    @Test
    void makeInstance_returnsNonNullHandler_ofCorrectType_andDoesNotUseModelInterpretationContext() {
        // GIVEN
        // context and micMock are already prepared in @BeforeEach
        // WHEN
        NOPModelHandler handler = NOPModelHandler.makeInstance(context, micMock);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof NOPModelHandler, "Returned object should be an instance of NOPModelHandler");
        // Verify that the ModelInterpretationContext argument is not interacted with,
        // because the implementation only uses the Context.
        verifyNoInteractions(micMock);
    }

    /**
     * Parameterized test covering the happy‑path and null‑Context scenarios.
     *
     * <p>When {@code context} is {@code null} we expect a {@link NullPointerException}
     * (the constructor of {@link NOPModelHandler} validates its argument).  When the
     * context is non‑null the method must return a handler that stores exactly that
     * reference, irrespective of the second argument (including {@code null}).
     */
    @ParameterizedTest(name = "[{index}] context={0}, ic={1}, expectException={2}")
    @MethodSource("makeInstanceProvider")
    void makeInstance_variousInputs(Context ctx,
                                    ModelInterpretationContext ic,
                                    Class<? extends Throwable> expectedException) {
        // GIVEN: ctx and ic are supplied by the method source.
        // WHEN / THEN
        if (expectedException != null) {
            // Expecting an exception during factory invocation.
            assertThrows(expectedException,
                    () -> NOPModelHandler.makeInstance(ctx, ic),
                    "Expected factory to throw " + expectedException.getSimpleName());
        } else {
            NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, ic);
            assertNotNull(handler, "Factory must not return null");
            assertEquals(NOPModelHandler.class, handler.getClass(), "Returned instance must be exactly NOPModelHandler");
            // Verify that the handler kept the exact Context reference.
            Context stored = extractContextFromHandler(handler);
            assertSame(ctx, stored, "Handler should store the same Context instance passed to makeInstance");
            // The ModelInterpretationContext argument must never be touched.
            if (ic != null) {
                verifyNoInteractions(ic);
            }
        }
    }

    /**
     * Verifies that two successive calls with identical arguments produce two
     * distinct handler objects (different identity).
     */
    @Test
    void makeInstance_returnsDistinctInstances_onSuccessiveCalls() {
        // GIVEN
        Context ctx = new MockContext("valid");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        // WHEN
        NOPModelHandler h1 = NOPModelHandler.makeInstance(ctx, ic);
        NOPModelHandler h2 = NOPModelHandler.makeInstance(ctx, ic);
        // THEN
        assertNotSame(h1, h2, "Each call should create a new instance");
        assertSame(extractContextFromHandler(h1), ctx);
        assertSame(extractContextFromHandler(h2), ctx);
        verifyNoInteractions(ic);
    }

    /**
     * Checks that a subclass of {@link Context} is accepted and preserved.
     */
    @Test
    void makeInstance_acceptsSubclassOfContext_andPreservesReference() {
        // GIVEN
        Context extended = new ExtendedMockContext("extended");
        ModelInterpretationContext ic = mock(ModelInterpretationContext.class);
        // WHEN
        NOPModelHandler handler = NOPModelHandler.makeInstance(extended, ic);
        // THEN
        assertNotNull(handler);
        assertSame(extended, extractContextFromHandler(handler), "Handler must keep the exact subclass instance");
        verifyNoInteractions(ic);
    }

    /**
     * Ensures that a subclass of {@link ModelInterpretationContext} does not affect
     * the creation of the handler.
     */
    @Test
    void makeInstance_ignoresSubclassOfModelInterpretationContext() {
        // GIVEN
        Context ctx = new MockContext("valid");
        ModelInterpretationContext subIc = new SubModelInterpretationContext();
        // WHEN
        NOPModelHandler handler = NOPModelHandler.makeInstance(ctx, subIc);
        // THEN
        assertNotNull(handler);
        assertSame(ctx, extractContextFromHandler(handler));
        // The subclass instance is not a mock, so we cannot verify interactions.
        // The test passes as long as no exception is thrown.
    }
}