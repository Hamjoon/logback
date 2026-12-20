package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ElseModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context (logback's Context is an interface)
    mockContext;

    // real MIC, built with the mocked Context
    ModelInterpretationContext mic;

    /**
     * The Logback {@link Context} associated with this handler.
     */
    protected Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Build a real ModelInterpretationContext using the mocked Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper that extracts the private {@code context} field from a {@link ModelHandlerBase}
     * instance via reflection.
     *
     * @param handler the handler whose internal context we want to inspect
     * @return the stored {@link Context} (may be {@code null})
     */
    private Context extractInternalContext(ModelHandlerBase handler) {
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                Field ctxField = cls.getDeclaredField("context");
                ctxField.setAccessible(true);
                return (Context) ctxField.get(handler);
            } catch (NoSuchFieldException e) {
                // try superclass
                cls = cls.getSuperclass();
            } catch (IllegalAccessException e) {
                fail("Unable to access internal context field via reflection", e);
                // unreachable, but required for compilation
                return null;
            }
        }
        fail("Unable to locate internal context field via reflection");
        // unreachable, but required for compilation
        return null;
    }

    /**
     * Returns the stored {@link Context}.
     */
    public Context getContext() {
        return context;
    }

    /**
     * Returns the stored {@link ModelInterpretationContext}.
     */
    public ModelInterpretationContext getModelInterpretationContext() {
        return mic;
    }

    @Test
    void makeInstance_returnsElseModelHandler() {
        // GIVEN – a valid Context (mock) and a ModelInterpretationContext (mic)
        // WHEN – the static factory method is invoked
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mic);
        // THEN – the returned handler should be a non‑null ElseModelHandler instance
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ElseModelHandler, "Returned handler should be an instance of ElseModelHandler");
    }

    @Test
    void makeInstance_withNonNullContext_returnsElseModelHandlerWithSameContext() {
        // GIVEN – a non‑null Context (mock) and a real ModelInterpretationContext (mic)
        // WHEN – the static factory method is invoked
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mic);
        // THEN – the returned handler is a non‑null ElseModelHandler instance
        assertNotNull(handler, "makeInstance should not return null");
        assertTrue(handler instanceof ElseModelHandler, "Returned handler should be an instance of ElseModelHandler");
        // AND – the internal context stored inside the handler equals the supplied mockContext
        Context internalCtx = extractInternalContext(handler);
        assertSame(mockContext, internalCtx, "The internal context of the handler must be the same instance supplied to makeInstance");
    }

    @Test
    void makeInstance_withNullContext_returnsElseModelHandlerWithNullContext() {
        // GIVEN – a null Context and a valid ModelInterpretationContext (mic)
        Context nullContext = null;
        // WHEN – the static factory method is invoked
        ModelHandlerBase handler = ElseModelHandler.makeInstance(nullContext, mic);
        // THEN – the returned handler is a non‑null ElseModelHandler instance
        assertNotNull(handler, "makeInstance should not return null even when Context is null");
        assertTrue(handler instanceof ElseModelHandler, "Returned handler should be an instance of ElseModelHandler");
        // AND – the internal context stored inside the handler is null
        Context internalCtx = extractInternalContext(handler);
        assertNull(internalCtx, "The internal context of the handler must be null when a null Context is supplied");
    }
}
