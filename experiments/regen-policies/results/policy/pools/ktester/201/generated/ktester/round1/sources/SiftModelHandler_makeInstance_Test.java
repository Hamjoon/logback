package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.mockito.Mockito;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_makeInstance_Test {

    @Mock
    Context // Mockito will create a mock Context for us
    mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        mic = null;
    }

    /**
     * Helper that walks the class hierarchy to locate the field that holds the
     * {@link Context} reference.  In Logback's source this field is named
     * {@code context} and resides in {@link ch.qos.logback.core.model.processor.ModelHandlerBase}.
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
    void makeInstanceShouldReturnNonNullSiftModelHandler() {
        // GIVEN – a mock Context and a corresponding ModelInterpretationContext (already prepared in @BeforeEach)
        // WHEN – the static factory method is invoked
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mic);
        // THEN – a non‑null instance of the expected type is returned
        assertNotNull(handler, "The handler should not be null");
        assertEquals(SiftModelHandler.class, handler.getClass(), "The returned object should be an instance of SiftModelHandler");
    }

    /* --------------------------------------------------------------
     *  Null Context – the constructor of SiftModelHandler is expected to reject it.
     * -------------------------------------------------------------- */
    @Test
    void makeInstanceWithNullContextShouldThrowException() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SiftModelHandler.makeInstance(null, mic), "Passing a null Context should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Null ModelInterpretationContext – the argument is ignored, so a handler
     *  should still be created.
     * -------------------------------------------------------------- */
    @Test
    void makeInstanceWithNullModelInterpretationContextReturnsHandler() {
        // WHEN
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "Handler must be created even when ModelInterpretationContext is null");
        assertEquals(SiftModelHandler.class, handler.getClass(), "Returned object must be exactly SiftModelHandler");
    }

    /* --------------------------------------------------------------
     *  Two successive calls must produce distinct objects (no caching).
     * -------------------------------------------------------------- */
    @Test
    void twoCallsReturnDistinctInstances() {
        // WHEN
        SiftModelHandler first = SiftModelHandler.makeInstance(mockContext, mic);
        SiftModelHandler second = SiftModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotSame(first, second, "Each call should produce a new SiftModelHandler instance");
    }

    /* --------------------------------------------------------------
     *  Verify that the supplied ModelInterpretationContext receives no
     *  interactions – makeInstance should ignore it completely.
     * -------------------------------------------------------------- */
//     @Test
//     void makeInstanceDoesNotInteractWithModelInterpretationContext() {
//         // GIVEN a pure Mockito mock for ModelInterpretationContext
//         ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);
//         // WHEN
//         SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockMic);
//         // THEN
//         assertNotNull(handler);
//         verifyNoInteractions(mockMic);
//     }

    /* --------------------------------------------------------------
     *  Custom (non‑mock) Context implementation – ensure the handler
     *  stores the exact reference supplied.
     * -------------------------------------------------------------- */
    @Test
    void makeInstanceStoresSuppliedCustomContext() throws Exception {
        // GIVEN a concrete Context implementation
        Context customContext = new ContextBase();
        // WHEN
        SiftModelHandler handler = SiftModelHandler.makeInstance(customContext, mic);
        // THEN – use reflection to read the private 'context' field from the superclass
        Field ctxField = findContextField(handler.getClass());
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame(customContext, storedContext, "The internal Context reference must be the same instance that was supplied");
    }
}