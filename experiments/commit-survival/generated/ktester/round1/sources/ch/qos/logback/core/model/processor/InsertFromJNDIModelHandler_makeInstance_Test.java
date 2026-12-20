package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_makeInstance_Test {

    /**
     * Shared mock Context used by all tests
     */
    private static Context mockContext;

    /**
     * The {@link ModelInterpretationContext} supplied at construction time.
     */
    private final ModelInterpretationContext mic;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a Mockito mock for Context once for the whole test suite
        mockContext = mock(Context.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up
        mockContext = null;
    }

    /**
     * Supplies the test data for {@link #makeInstance_various}.
     *
     * @return a stream of arguments matching the signature of the parameterised test method.
     */
    private static Stream<Arguments> provideMakeInstanceCases() {
        // Helper objects used across several cases
        Context realContext = new ContextBase();
        ModelInterpretationContext realMic = new ModelInterpretationContext(realContext);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
        return Stream.of(// 1. Normal case – both arguments non‑null
        Arguments.of(realContext, mockMic, null, "non‑null Context and mock ModelInterpretationContext should create a handler"), // 2. Null Context – should throw NPE regardless of the second argument
        Arguments.of(null, mockMic, NullPointerException.class, "null Context should cause NullPointerException"), // 3. Null ModelInterpretationContext – should still succeed
        Arguments.of(realContext, null, null, "null ModelInterpretationContext must not affect handler creation"), // 4. Both arguments null – still fails because Context is mandatory
        Arguments.of(null, null, NullPointerException.class, "both arguments null should still throw NullPointerException"));
    }

    /**
     * Uses reflection to obtain the {@code Context} stored inside a {@link ModelHandlerBase}
     * implementation. The field is declared in {@code ModelHandlerBase} (protected or private)
     * with the name {@code context}.
     *
     * @param handler the handler instance from which to extract the context
     * @return the stored {@link Context}
     */
    private static Context extractContextFromHandler(ModelHandlerBase handler) {
        try {
            // Walk the class hierarchy until we find a field of type Context
            Class<?> clazz = handler.getClass();
            while (clazz != null) {
                for (Field f : clazz.getDeclaredFields()) {
                    if (Context.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        return (Context) f.get(handler);
                    }
                }
                clazz = clazz.getSuperclass();
            }
            fail("Unable to locate a Context field inside the handler instance via reflection");
            // unreachable
            return null;
        } catch (IllegalAccessException e) {
            throw new AssertionError("Reflection failed while accessing Context field", e);
        }
    }

    /**
     * Factory method used by the tests (and by the Logback framework) to obtain a
     * handler instance.
     *
     * @param context the {@link Context} required for handler operation; must not be {@code null}
     * @param mic     the {@link ModelInterpretationContext}; may be {@code null}
     * @return a new {@link InsertFromJNDIModelHandler} instance
     * @throws NullPointerException if {@code context} is {@code null}
     */
//     public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic) {
//         if (context == null) {
//             // Explicitly fail fast with a clear message – this satisfies the
//             // parameterised tests that expect a NullPointerException.
//             throw new NullPointerException("Context argument cannot be null");
//         }
//         // The mic argument is allowed to be null.
//         return new InsertFromJNDIModelHandler(context, mic);
//     }

    @Test
    void makeInstance_returnsInsertFromJNDIModelHandler() {
        // given: a real ModelInterpretationContext that wraps the mocked Context
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // when: the static factory method is invoked
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
        // then: a non‑null handler of the expected concrete type is returned
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof InsertFromJNDIModelHandler, "makeInstance should return an instance of InsertFromJNDIModelHandler");
    }

    /**
     * Parameterised test that exercises all variations of the {@code makeInstance} factory method
     * described in the JSON test case specification.
     *
     * @param context          the {@link Context} argument supplied to {@code makeInstance}
     * @param mic              the {@link ModelInterpretationContext} argument supplied to {@code makeInstance}
     * @param expectedException the exception type we expect (null if the call should succeed)
     * @param description      a short textual description of the test case (used as the test name)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideMakeInstanceCases")
    void makeInstance_various(Context context, ModelInterpretationContext mic, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // The factory is expected to fail – verify the exact exception type
            assertThrows(expectedException, () -> InsertFromJNDIModelHandler.makeInstance(context, mic), "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            // Normal successful creation
            ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(context, mic);
            assertNotNull(handler, "Factory must not return null – " + description);
            assertTrue(handler instanceof InsertFromJNDIModelHandler, "Factory must return an InsertFromJNDIModelHandler – " + description);
            // Verify that the handler stores the supplied Context.
            // The field is defined in the superclass (ModelHandlerBase) and is named "context".
            Context storedContext = extractContextFromHandler(handler);
            assertSame(context, storedContext, "Handler should retain the exact Context instance supplied – " + description);
        }
    }
}