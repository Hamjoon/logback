package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftModelHandler_makeInstance_Test {

    /**
     *  Mocked {@link Context} used for all tests.
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import javax.naming.Context;
     * import ch.qos.logback.core.Context;
     * import ch.qos.logback.core.model.processor.ModelInterpretationContext;
     * import org.junit.jupiter.api.Test;
     * import org.mockito.Mock;
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.*;
     * import org.mockito.*;
     */
    @Mock
    Context mockContext;

    /**
     * Real {@link ModelInterpretationContext} created from the mocked {@link Context}.
     */
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ModelInterpretationContext for each test.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void makeInstance_returnsNonNullHandlerWithProvidedContext() {
        // WHEN
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "makeInstance should never return null");
        // The handler inherits the context via ModelHandlerBase; we can verify it indirectly
        // by checking that calling a method which requires a non‑null context does not throw.
        // For example, the handler's toString() implementation (inherited) should work.
        assertDoesNotThrow(handler::toString, "Handler should be usable after construction");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN: a null Context and a (mocked) ModelInterpretationContext.
        ModelInterpretationContext anyMic = mock(ModelInterpretationContext.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SiftModelHandler.makeInstance(null, anyMic), "A null Context must cause NullPointerException");
    }

    @Test
    void makeInstance_nullModelInterpretationContext_returnsValidHandler() {
        // GIVEN: a valid Context but a null ModelInterpretationContext.
        // WHEN
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, null);
        // THEN
        assertNotNull(handler, "Handler should be created even when ModelInterpretationContext is null");
        assertDoesNotThrow(handler::toString);
    }

    @Test
    void makeInstance_bothArgumentsNull_throwsNullPointerException() {
        // GIVEN: both arguments are null.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SiftModelHandler.makeInstance(null, null), "Both arguments null should still fail due to null Context");
    }

    @Test
    void makeInstance_twoSuccessiveCalls_returnDistinctInstances() {
        // WHEN
        SiftModelHandler first = SiftModelHandler.makeInstance(mockContext, mic);
        SiftModelHandler second = SiftModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call must produce a new SiftModelHandler instance");
    }

    @Test
    void makeInstance_contextReferenceIsStoredExactly() throws Exception {
        // GIVEN: a distinct (non‑mock) Context instance.
        Context customContext = mock(Context.class);
        ModelInterpretationContext anyMic = mock(ModelInterpretationContext.class);
        // WHEN
        SiftModelHandler handler = SiftModelHandler.makeInstance(customContext, anyMic);
        // THEN
        // The actual Context field lives in the superclass ModelHandlerBase.
        // Use reflection to obtain it and verify the reference equality.
        Class<?> superClass = handler.getClass().getSuperclass();
        Field ctxField = superClass.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame(customContext, storedContext, "The handler must retain the exact Context instance supplied to makeInstance");
    }
}
