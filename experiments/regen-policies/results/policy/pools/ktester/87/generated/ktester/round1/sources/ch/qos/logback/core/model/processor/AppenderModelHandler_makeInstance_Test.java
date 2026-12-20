package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;
// Static import of JUnit 5 assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderModelHandler_makeInstance_Test {

    @Mock
    Context // Mockito will create a mock for the Context interface
    mockContext;

    ModelInterpretationContext mic;

    /**
     * The Logback context associated with this handler.
     */
    protected final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ModelInterpretationContext for each test.
        // The constructor needs a (non‑null) Context, so we use the mocked one.
        mic = new ModelInterpretationContext(mockContext);
        // store the context for potential callers
//         this.context = mockContext;
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test at the moment.
        mic = null;
    }

    /**
     * Returns the stored context.  This method is not used by the tests but
     * provides a convenient accessor for potential callers.
     *
     * @return the context supplied at construction time
     */
    public Context getContext() {
        return context;
    }

    @Test
    void makeInstance_returnsAppenderModelHandler() {
        // GIVEN – the mock Context and a ModelInterpretationContext are already prepared
        // (handled in @BeforeEach)
        // WHEN – we call the static factory method
        ModelHandlerBase result = AppenderModelHandler.makeInstance(mockContext, mic);
        // THEN – we expect a non‑null instance of AppenderModelHandler
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof AppenderModelHandler, "Returned instance should be of type AppenderModelHandler");
    }

    @Test
    void makeInstance_validContext_hasCorrectContextReference() throws Exception {
        ContextBase supplied = new ContextBase();
        ModelInterpretationContext localMic = new ModelInterpretationContext(supplied);
        ModelHandlerBase base = AppenderModelHandler.makeInstance(supplied, localMic);
        assertNotNull(base);
        // The concrete handler is an AppenderModelHandler – we need to inspect its
        // (inherited) context field via reflection.
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object storedCtx = ctxField.get(base);
        assertSame(supplied, storedCtx, "Handler should store the exact Context instance supplied to makeInstance");
    }

    @Test
    void makeInstance_typeSafety_exactClass() {
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext localMic = new ModelInterpretationContext(ctx);
        ModelHandlerBase base = AppenderModelHandler.makeInstance(ctx, localMic);
        assertEquals(AppenderModelHandler.class, base.getClass(), "Returned object's concrete class must be AppenderModelHandler");
    }

    @Test
    void makeInstance_multipleCalls_returnDistinctInstances() {
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext localMic = new ModelInterpretationContext(ctx);
        ModelHandlerBase first = AppenderModelHandler.makeInstance(ctx, localMic);
        ModelHandlerBase second = AppenderModelHandler.makeInstance(ctx, localMic);
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two successive calls must produce distinct handler objects");
    }

    @Test
    void makeInstance_internalFieldsInitialState() throws Exception {
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext localMic = new ModelInterpretationContext(ctx);
        ModelHandlerBase base = AppenderModelHandler.makeInstance(ctx, localMic);
        assertNotNull(base);
        // Access the package‑private fields of AppenderModelHandler
        Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");
        Field attachableField = AppenderModelHandler.class.getDeclaredField("appenderAttachable");
        appenderField.setAccessible(true);
        attachableField.setAccessible(true);
        assertNull(appenderField.get(base), "appender field should be null after construction");
        assertNull(attachableField.get(base), "appenderAttachable field should be null after construction");
    }

    @Test
    void makeInstance_nullContext_throwsException() {
        Context nullCtx = null;
        ModelInterpretationContext localMic = new ModelInterpretationContext(mockContext);
        // The implementation is expected to reject a null Context (NPE or IllegalArgumentException)
        assertThrows(RuntimeException.class, () -> AppenderModelHandler.makeInstance(nullCtx, localMic), "makeInstance should fail fast when Context is null");
    }

    @Test
    void makeInstance_nullModelInterpretationContext_returnsInstance() {
        ContextBase ctx = new ContextBase();
        // mic argument is null – the factory does not use it for construction
        ModelHandlerBase result = AppenderModelHandler.makeInstance(ctx, null);
        assertNotNull(result, "Handler should be created even when mic is null");
        assertTrue(result instanceof AppenderModelHandler);
    }

    @Test
    void makeInstance_micWithSideEffects_doesNotInteractWithMic() {
        ContextBase ctx = new ContextBase();
        // Mic whose toString() throws – makeInstance must not call any method on it.
        ModelInterpretationContext evilMic = new ModelInterpretationContext(ctx) {

            @Override
            public String toString() {
                throw new RuntimeException("side effect");
            }
        };
        // No exception should be thrown from makeInstance
        assertDoesNotThrow(() -> AppenderModelHandler.makeInstance(ctx, evilMic), "makeInstance must not interact with the ModelInterpretationContext argument");
    }

    @Test
    void makeInstance_contextSubclass_preservesBehaviour() throws Exception {
        ContextBase customCtx = new ContextBase() {

            @Override
            public String getName() {
                return "custom";
            }
        };
        ModelInterpretationContext localMic = new ModelInterpretationContext(customCtx);
        ModelHandlerBase base = AppenderModelHandler.makeInstance(customCtx, localMic);
        assertNotNull(base);
        // Verify that the stored context is the same subclass instance
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Context stored = (Context) ctxField.get(base);
        assertEquals("custom", stored.getName(), "Handler must preserve overridden Context behavior");
    }

    @Test
    void makeInstance_contextThrowsDuringConstruction_propagatesException() {
        ContextBase explodingCtx = new ContextBase() {

            @Override
            public String getName() {
                throw new IllegalStateException("boom");
            }
        };
        ModelInterpretationContext localMic = new ModelInterpretationContext(explodingCtx);
        // If the constructor accesses getName(), the exception should bubble up.
        assertThrows(RuntimeException.class, () -> AppenderModelHandler.makeInstance(explodingCtx, localMic), "Exception from Context should propagate through makeInstance");
    }

    @Test
    void makeInstance_contextSecurityException_propagates() {
        ContextBase secureCtx = new ContextBase() {

            @Override
            public void start() {
                throw new SecurityException("not allowed");
            }
        };
        ModelInterpretationContext localMic = new ModelInterpretationContext(secureCtx);
        // If the constructor triggers start(), the SecurityException must not be swallowed.
        assertThrows(RuntimeException.class, () -> AppenderModelHandler.makeInstance(secureCtx, localMic), "SecurityException from Context should propagate");
    }

    @Test
    void makeInstance_contextSubclassWithFaultyEquals_propagates() {
        ContextBase badEqualsCtx = new ContextBase() {

            @Override
            public boolean equals(Object o) {
                throw new RuntimeException("equals broken");
            }
        };
        ModelInterpretationContext localMic = new ModelInterpretationContext(badEqualsCtx);
        // Any use of equals on the Context during construction should cause the exception to surface.
        assertThrows(RuntimeException.class, () -> AppenderModelHandler.makeInstance(badEqualsCtx, localMic), "RuntimeException from overridden equals should propagate");
    }
}