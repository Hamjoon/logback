package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_makeInstance_Test {

    private Context context;

    private ModelInterpretationContext mic;

    private ModelHandlerBase handler;

    /**
     * Simple {@link Context} implementation that stores a name for identification.
     */
    private static class MockContext extends ContextBase {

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
     * Minimal subclass of {@link ModelInterpretationContext} used for mocking.
     */
    private static class MockModelInterpretationContext extends ModelInterpretationContext {

        MockModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }

    /**
     * Simple DTO that holds the expected outcome of a test case.
     */
    private static class ExpectedResult {

//         final ExpectationType type;

        // used when type == SUCCESS
        final String expectedContextName;

        // used when type == EXCEPTION
        final Class<? extends Throwable> expectedException;

//         ExpectedResult(ExpectationType type, String expectedContextName) {
            this.type = type;
            this.expectedContextName = expectedContextName;
            this.expectedException = null;
        }

//         ExpectedResult(ExpectationType type, Class<? extends Throwable> expectedException) {
            this.type = type;
            this.expectedException = expectedException;
            this.expectedContextName = null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and ModelInterpretationContext before each test.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    /**
     * Supplies the different combinations of arguments described in the JSON test cases.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>the {@link Context} instance (or {@code null})</li>
     *   <li>the {@link ModelInterpretationContext} instance (or {@code null})</li>
     *   <li>a {@link ExpectedResult} describing what the test should verify</li>
     * </ul>
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> basicFunctionalityProvider() {
//         // case 1 – valid context, ic = null
//         Context ctx1 = new MockContext("ctx1");
//         // case 2 – valid context, real ic (but we don't care about its behaviour)
//         Context ctx2 = new MockContext("ctx2");
//         ModelInterpretationContext ic2 = new MockModelInterpretationContext(ctx2);
//         // case 3 – null context, ic = null (expect exception)
//         // case 4 – valid context, ic that throws if any method is called
//         Context ctx4 = new MockContext("ctx3");
//         ModelInterpretationContext ic4 = mock(ModelInterpretationContext.class);
//         // make any interaction on the mock throw – this ensures the method does not touch it
//         doAnswer(invocation -> {
//             throw new AssertionError("ModelInterpretationContext should not be used");
//         }).when(ic4).toString();
//         return Stream.of(org.junit.jupiter.params.provider.Arguments.of(ctx1, null, new ExpectedResult(ExpectationType.SUCCESS, "ctx1")), org.junit.jupiter.params.provider.Arguments.of(ctx2, ic2, new ExpectedResult(ExpectationType.SUCCESS, "ctx2")), org.junit.jupiter.params.provider.Arguments.of(null, null, new ExpectedResult(ExpectationType.EXCEPTION, NullPointerException.class)), org.junit.jupiter.params.provider.Arguments.of(ctx4, ic4, new ExpectedResult(ExpectationType.SUCCESS, "ctx3")));
//     }

    /**
     * Utility method that walks the class hierarchy to locate the field that holds the
     * {@link Context}.  In Logback's source the field is named {@code context} in the
     * {@code ModelHandlerBase} superclass, but we search defensively.
     */
    private static Field findContextField(Class<?> clazz) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField("context");
            } catch (NoSuchFieldException ignored) {
                // continue with superclass
                current = current.getSuperclass();
            }
        }
        fail("Unable to locate 'context' field in class hierarchy of " + clazz.getName());
        // unreachable
        return null;
    }

    @Test
    void testMakeInstanceCreatesImportModelHandler() {
        // GIVEN
        // (setup performed in @BeforeEach)
        // WHEN
        handler = ImportModelHandler.makeInstance(context, mic);
        // THEN
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ImportModelHandler, "Returned handler should be an instance of ImportModelHandler");
    }

//     @ParameterizedTest(name = "[{index}] makeInstance with context={0}, ic={1}")
//     @MethodSource("basicFunctionalityProvider")
//     void testMakeInstanceBasicFunctionality(Context suppliedContext, ModelInterpretationContext suppliedIC, ExpectedResult expected) throws Exception {
//         if (expected.type == ExpectationType.EXCEPTION) {
//             // -------------------------------------------------
//             // Expecting an exception (null context case)
//             // -------------------------------------------------
//             assertThrows(expected.expectedException, () -> ImportModelHandler.makeInstance(suppliedContext, suppliedIC), "makeInstance should throw when Context is null");
//             return;
//         }
//         // -------------------------------------------------
//         // SUCCESS path – a handler should be returned
//         // -------------------------------------------------
//         handler = ImportModelHandler.makeInstance(suppliedContext, suppliedIC);
//         assertNotNull(handler, "Handler must not be null");
//         assertTrue(handler instanceof ImportModelHandler, "Returned handler should be an ImportModelHandler");
//         // Verify that the internal Context stored inside the handler equals the supplied one.
//         // The field is private; we obtain it via reflection.
//         Field ctxField = findContextField(handler.getClass());
//         ctxField.setAccessible(true);
//         Object internalCtx = ctxField.get(handler);
//         assertSame(suppliedContext, internalCtx, "Internal context of the handler must be the same instance supplied to makeInstance");
//         // Ensure that the ModelInterpretationContext argument was never touched.
//         if (suppliedIC != null && mockingDetails(suppliedIC).isMock()) {
//             verifyNoInteractions(suppliedIC);
//         }
//     }

    @Test
    void testMakeInstanceCreatesDistinctObjects() {
        // GIVEN
        Context sharedContext = new MockContext("shared");
        // WHEN
        ModelHandlerBase first = ImportModelHandler.makeInstance(sharedContext, null);
        ModelHandlerBase second = ImportModelHandler.makeInstance(sharedContext, null);
        // THEN
        assertNotNull(first, "First handler must not be null");
        assertNotNull(second, "Second handler must not be null");
        assertNotSame(first, second, "Two invocations must return distinct handler instances");
        // Additionally verify that both handlers keep the same Context instance.
        Field ctxField = findContextField(first.getClass());
        ctxField.setAccessible(true);
        try {
            Object ctxFirst = ctxField.get(first);
            Object ctxSecond = ctxField.get(second);
            assertSame(sharedContext, ctxFirst, "First handler should store the supplied Context");
            assertSame(sharedContext, ctxSecond, "Second handler should store the supplied Context");
        } catch (IllegalAccessException e) {
            fail("Reflection error while accessing internal context field", e);
        }
    }
}