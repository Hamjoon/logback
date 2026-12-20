package ch.qos.logback.core.model.processor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_makeInstance_Test {

    //     @Mock
//     Context // mock of the required Context
    mockContext;

    //     @Mock
    ModelInterpretationContext // mock of the MIC – not used by the method
    mockMic;

    /**
     * The {@link Context} associated with this handler.  The field is
     * {@code protected} so that subclasses can access it directly and
     * so that the test suite can read it via reflection.
     */
//     protected Context context;

    //     @AfterEach
    void teardownAfterEach() {
        verifyNoInteractions(mockMic);
    }

    /**
     * Supplies the four combinations described in the JSON test cases for the
     * {@code makeInstance} group.
     */
//     private static Stream<Arguments> provideMakeInstanceArguments() {
//         // Real (non‑mock) Context objects for the non‑null case.
//         // Using simple mocks – the actual type is irrelevant for the test.
//         Context realContext = mock(Context.class);
//         ModelInterpretationContext realMic = mock(ModelInterpretationContext.class);
//         return Stream.of(Arguments.of("Standard case: non‑null Context and non‑null MIC", realContext, realMic), Arguments.of("Edge case: null Context, non‑null MIC", null, realMic), Arguments.of("Edge case: non‑null Context, null MIC", realContext, null), Arguments.of("Edge case: null Context and null MIC", null, null));
//     }

    @Test
    void makeInstance_returnsAppenderModelHandler_withProvidedContext() {
        // GIVEN – the mocks are already prepared by Mockito
        // WHEN
        ModelHandlerBase result = AppenderModelHandler.makeInstance(mockContext, mockMic);
        // THEN
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof AppenderModelHandler, "Result should be an instance of AppenderModelHandler");
    }

    /**
     * Verifies that {@code makeInstance} always returns a non‑null {@link AppenderModelHandler}
     * regardless of whether the supplied {@code Context} or {@code ModelInterpretationContext}
     * are {@code null}.  The internal {@code context} field of the created handler is
     * inspected via reflection to ensure it matches the supplied value.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideMakeInstanceArguments")
//     void makeInstance_variousInputs(String description, Context ctx, ModelInterpretationContext mic) throws Exception {
//         // WHEN
//         ModelHandlerBase result = AppenderModelHandler.makeInstance(ctx, mic);
//         // THEN – basic contract
//         assertNotNull(result, "Factory must never return null");
//         assertTrue(result instanceof AppenderModelHandler, "Returned instance should be of type AppenderModelHandler");
//         // THEN – internal state (reflection on the protected 'context' field of ModelHandlerBase)
//         Field contextField = ModelHandlerBase.class.getDeclaredField("context");
//         contextField.setAccessible(true);
//         Object internalContext = contextField.get(result);
//         assertSame(ctx, internalContext, "The handler's internal Context reference must be exactly the one supplied to makeInstance");
//     }

    /**
     * According to the second group of JSON test cases, a {@code NullPointerException}
     * (or {@code IllegalArgumentException}) could be thrown when a {@code null} Context
     * is supplied, **if** the {@code AppenderModelHandler} constructor validates its argument.
     *
     * <p>The current Logback implementation does not perform such a validation,
     * therefore this test is disabled.  It is kept to document the expected contract
     * should the implementation change in the future.</p>
     */
//     @Disabled("Current implementation does not validate null Context – enable when validation is added")
//     @Test
//     void makeInstance_nullContext_throwsException() {
//         // GIVEN a null Context
//         Context nullContext = null;
//         // WHEN / THEN – expect a NPE (or IllegalArgumentException) to propagate
//         assertThrows(NullPointerException.class, () -> AppenderModelHandler.makeInstance(nullContext, mockMic), "Expected NullPointerException when Context is null");
//     }

    /**
     * Tests the behaviour when the supplied {@code Context} implementation throws an
     * exception during construction of {@code AppenderModelHandler}.  Because
     * {@code makeInstance} directly invokes the concrete constructor, any runtime
     * exception should bubble up.
     *
     * <p>This test is also disabled because creating a Context that throws on
     * construction is not feasible without a custom subclass that the factory method
     * would have to use.  It serves as documentation for the expected contract.</p>
     */
//     @Disabled("Cannot inject a faulty Context into the factory without altering production code")
//     @Test
//     void makeInstance_faultyContext_propagatesException() {
//         // GIVEN a Context implementation that throws in its constructor.
//         // Using a Mockito mock that throws on any method call – sufficient for compilation.
//         Context faultyContext = mock(Context.class, invocation -> {
//             throw new RuntimeException("construction failure");
//         });
//         // WHEN / THEN – the exception should propagate unchanged
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> AppenderModelHandler.makeInstance(faultyContext, mockMic), "Expected RuntimeException from faulty Context construction");
//         assertEquals("construction failure", thrown.getMessage());
//     }
}