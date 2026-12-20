package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context supplied to the factory method
    mockContext;

    // real MIC – the factory does not use it, but it must be supplied
    ModelInterpretationContext mic;

    @Mock
    ModelInterpretationContext // mock ModelInterpretationContext – the method does not use it
    mockMic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ModelInterpretationContext for every test case
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies the four combinations of null / non‑null arguments required by the JSON spec.
     */
    Stream<Arguments> provideMakeInstanceCases() {
        return Stream.of(// both non‑null
        Arguments.of(mockContext, mockMic), // null Context
        Arguments.of(null, mockMic), // null ModelInterpretationContext
        Arguments.of(mockContext, null), // both null
        Arguments.of(null, null));
    }

    /**
     * Supplies the two cases required by the JSON spec: a real mock Context and a null Context.
     */
    Stream<Arguments> provideContextAssignmentCases() {
        return Stream.of(// non‑null Context
        Arguments.of(mockContext), // null Context
        Arguments.of((Context) null));
    }

    /**
     * Walks the class hierarchy to locate the private field named {@code context}.
     * In Logback this field lives in {@link ModelHandlerBase}, but we keep the search
     * generic to avoid coupling to a specific implementation detail.
     */
    private static Field findContextField(Class<?> clazz) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField("context");
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field 'context' not found in class hierarchy of " + clazz);
    }

    @Test
    void makeInstance_returnsInsertFromJNDIModelHandler() {
        // GIVEN – the mock Context and a ModelInterpretationContext are prepared in @BeforeEach
        // WHEN – the static factory method is invoked
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
        // THEN – a non‑null handler of the expected concrete type is returned
        assertNotNull(handler, "The factory should not return null");
        assertTrue(handler instanceof InsertFromJNDIModelHandler, "The returned handler should be an instance of InsertFromJNDIModelHandler");
        assertTrue(handler instanceof ModelHandlerBase, "The returned handler should also be a ModelHandlerBase");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised test covering all combinations of null / non‑null arguments
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "makeInstance with context={0}, mic={1}")
    @MethodSource("provideMakeInstanceCases")
    void makeInstance_variousInputs(Context ctx, ModelInterpretationContext micParam) {
        // WHEN
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(ctx, micParam);
        // THEN – always a non‑null concrete handler
        assertNotNull(handler, "Factory must never return null");
        assertTrue(handler instanceof InsertFromJNDIModelHandler, "Returned instance must be of type InsertFromJNDIModelHandler");
    }

    /* --------------------------------------------------------------------- *
     *  Verify that successive calls produce distinct objects (no caching)
     * --------------------------------------------------------------------- */
    @Test
    void makeInstance_returnsDistinctInstances() {
        // WHEN – call the factory twice with the same arguments
        ModelHandlerBase first = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase second = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
        // THEN – they must be different objects
        assertNotSame(first, second, "Each invocation of makeInstance should create a new handler instance");
    }

    /* --------------------------------------------------------------------- *
     *  Tests that the supplied Context is stored inside the handler.
     *  The field is private, so we reach in via reflection.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "context assignment with context={0}")
    @MethodSource("provideContextAssignmentCases")
    void makeInstance_contextAssignment(Context ctx) throws Exception {
        // WHEN
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(ctx, mockMic);
        // THEN – the private 'context' field of the superclass (ModelHandlerBase) must equal the supplied one
        Field contextField = findContextField(handler.getClass());
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame(ctx, storedContext, "Handler should retain the exact Context instance supplied to makeInstance");
    }
}
