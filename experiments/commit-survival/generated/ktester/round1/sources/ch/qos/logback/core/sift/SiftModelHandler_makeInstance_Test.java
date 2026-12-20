import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_makeInstance_Test {

    private Context context;

//     private ModelInterpretationContext mic;

    class MyCustomContext extends ContextBase {
    }

    /**
     * Simple DTO used by the parameterised test for the first JSON group.
     */
    private static final class MakeInstanceTestCase {

        final Context context;

//         final ModelInterpretationContext mic;

        final boolean expectException;

        final String description;

//         MakeInstanceTestCase(Context context, ModelInterpretationContext mic, boolean expectException, String description) {
            this.context = context;
            this.mic = mic;
            this.expectException = expectException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     class MyCustomContext extends ContextBase {
    }

    /* no extra behaviour */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and ModelInterpretationContext for each test
        context = new ContextBase();
//         mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required
        context = null;
        mic = null;
    }

//     private static Stream<MakeInstanceTestCase> makeInstanceProvider() {
//         Context mockContext = mock(Context.class);
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         return Stream.of(new MakeInstanceTestCase(mockContext, mockMic, false, "Standard case: both Context and ModelInterpretationContext are non‑null."), new MakeInstanceTestCase(null, mockMic, true, "Edge case: Context is null while ModelInterpretationContext is non‑null."), new MakeInstanceTestCase(mockContext, null, false, "Edge case: ModelInterpretationContext is null but Context is valid."), new MakeInstanceTestCase(null, null, true, "Both parameters are null."));
//     }

    /**
     * Retrieves the {@code context} field from the {@link SiftModelHandler}
     * instance via reflection.  The field is defined in the superclass
     * {@code ModelHandlerBase} as a protected member named {@code context}.
     *
     * @param handler
     * 		the instance under test
     * @return the stored {@link Context}
     */
//     private static Context extractContextFromHandler(SiftModelHandler handler) {
//         try {
//             Field f = ModelHandlerBase.class.getDeclaredField("context");
//             f.setAccessible(true);
//             return (Context) f.get(handler);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access the 'context' field via reflection: " + e);
//             // unreachable
//             return null;
//         }
//     }

    @Test
    void makeInstance_returnsNonNullHandler() {
        // GIVEN – a valid Context and ModelInterpretationContext (already prepared in @BeforeEach)
        // WHEN
//         SiftModelHandler handler = SiftModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof SiftModelHandler, "Returned object should be an instance of SiftModelHandler");
    }

//     @Test
//     void makeInstance_returnsDistinctInstancesOnEachCall() {
//         // GIVEN – a valid Context and ModelInterpretationContext (already prepared)
//         // WHEN
//         SiftModelHandler first = SiftModelHandler.makeInstance(context, mic);
//         SiftModelHandler second = SiftModelHandler.makeInstance(context, mic);
//         // THEN
//         assertNotSame(first, second, "Each call to makeInstance should return a new instance");
//     }

//     @Test
//     void makeInstance_acceptsNullModelInterpretationContext() {
//         // GIVEN – a valid Context, but null ModelInterpretationContext
//         // WHEN
//         SiftModelHandler handler = SiftModelHandler.makeInstance(context, null);
//         // THEN
//         assertNotNull(handler, "Handler should be created even when ModelInterpretationContext is null");
//     }

//     @Test
//     void makeInstance_throwsExceptionWhenContextIsNull() {
//         // GIVEN – a null Context
//         Context nullContext = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> SiftModelHandler.makeInstance(nullContext, mic), "Expected NullPointerException when context is null");
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("makeInstanceProvider")
//     void makeInstance_parameterised(MakeInstanceTestCase tc) {
//         if (tc.expectException) {
//             assertThrows(NullPointerException.class, () -> SiftModelHandler.makeInstance(tc.context, tc.mic), "Expected NullPointerException for the given inputs");
//         } else {
//             SiftModelHandler handler = SiftModelHandler.makeInstance(tc.context, tc.mic);
//             assertNotNull(handler, "Handler should not be null");
//             // verify that the handler keeps the exact Context reference
//             Context stored = extractContextFromHandler(handler);
//             assertSame(tc.context, stored, "Handler must store the same Context instance that was supplied");
//         }
//     }

//     @Test
//     void makeInstance_withRealContextBase_andRealMic() {
//         // GIVEN
//         Context realContext = new ContextBase();
//         ModelInterpretationContext realMic = new ModelInterpretationContext(realContext);
//         // WHEN
//         SiftModelHandler handler = SiftModelHandler.makeInstance(realContext, realMic);
//         // THEN
//         assertNotNull(handler, "Handler should be created with real ContextBase");
//         assertSame(realContext, extractContextFromHandler(handler), "Handler must keep the exact ContextBase reference");
//     }

//     @Test
//     void makeInstance_withContextMockThatThrowsOnAnyMethod() {
//         // GIVEN – a mock Context that throws RuntimeException on any method call
//         Context throwingContext = mock(Context.class, invocation -> {
//             throw new RuntimeException("Context method invoked unexpectedly");
//         });
//         ModelInterpretationContext dummyMic = mock(ModelInterpretationContext.class);
//         // WHEN – makeInstance should NOT invoke any Context method, so no exception should be thrown
//         SiftModelHandler handler = SiftModelHandler.makeInstance(throwingContext, dummyMic);
//         // THEN
//         assertNotNull(handler, "Handler should be created even if Context throws on method calls");
//         assertSame(throwingContext, extractContextFromHandler(handler), "Handler must store the supplied throwing Context reference");
//     }

//     @Test
//     void makeInstance_withMicMockThatThrowsOnAnyMethod() {
//         // GIVEN – a mock ModelInterpretationContext that throws on any method call
//         ModelInterpretationContext throwingMic = mock(ModelInterpretationContext.class, invocation -> {
//             throw new RuntimeException("MIC method invoked unexpectedly");
//         });
//         Context validContext = mock(Context.class);
//         // WHEN – makeInstance should ignore the mic argument, so no exception should be thrown
//         SiftModelHandler handler = SiftModelHandler.makeInstance(validContext, throwingMic);
//         // THEN
//         assertNotNull(handler, "Handler should be created even if MIC throws on method calls");
//         assertSame(validContext, extractContextFromHandler(handler), "Handler must keep the supplied Context reference");
//     }

//     @Test
//     void makeInstance_twoSuccessiveCallsReturnDistinctObjects() {
//         // GIVEN
//         Context ctx = mock(Context.class);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // WHEN
//         SiftModelHandler first = SiftModelHandler.makeInstance(ctx, mic);
//         SiftModelHandler second = SiftModelHandler.makeInstance(ctx, mic);
//         // THEN
//         assertNotSame(first, second, "Successive calls must return distinct instances");
//     }

//     @Test
//     void makeInstance_acceptsCustomSubclassOfContext() {
//         // GIVEN – a user defined subclass of ContextBase
//         class MyCustomContext extends ContextBase {
//         }
//         Context customContext = new MyCustomContext();
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // WHEN
//         SiftModelHandler handler = SiftModelHandler.makeInstance(customContext, mic);
//         // THEN
//         assertNotNull(handler, "Handler should be created with a custom Context subclass");
//         assertSame(customContext, extractContextFromHandler(handler), "Handler must store the exact custom Context instance");
//     }
}