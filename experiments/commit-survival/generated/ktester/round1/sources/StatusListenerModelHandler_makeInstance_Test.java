package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
// import ch.qos.logback.core.context.spi.ConfigurationEventListener;

@ExtendWith(MockitoExtension.class)
class StatusListenerModelHandler_makeInstance_Test {

    @Mock
    Context // mocked Context supplied to the handler
    mockContext;

    // real MIC that wraps the mocked Context
    ModelInterpretationContext mic;

    /**
     * A {@link Context} implementation that throws on *any* method call.
     */
    static class ThrowingContext extends ContextBase {

        @Override
        public String getName() {
            throw new RuntimeException("Context method invoked");
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

//         @Override
//         public void addStatusListener(ch.qos.logback.core.status.StatusListener sl) {
//             // no‑op
//         }

//         @Override
//         public void removeStatusListener(ch.qos.logback.core.status.StatusListener sl) {
//             // no‑op
//         }

//         @Override
//         public void addInfo(String msg) {
//             // no‑op
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//             // no‑op
//         }

//         @Override
//         public void addWarn(String msg) {
//             // no‑op
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//             // no‑op
//         }

//         @Override
//         public void addError(String msg) {
//             // no‑op
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//             // no‑op
//         }

        @Override
        public void reset() {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

//         @Override
//         public boolean isResetResistant() {
//             return false;
//         }

//         @Override
//         public void setPackagingDataEnabled(boolean packagingDataEnabled) {
//             // no‑op
//         }

//         @Override
//         public boolean isPackagingDataEnabled() {
//             return false;
//         }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public Object getObject(String key) {
            throw new RuntimeException("Context method invoked");
        }

//         @Override
//         public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {
//             // no‑op
//         }

//         @Override
//         public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {
//             // no‑op
//         }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent event) {
            // no‑op
        }

        // Newer versions of Logback add methods for configuration‑event listeners.
//         @Override
//         public void addConfigurationEventListener(ConfigurationEventListener cel) {
//             // no‑op
//         }

//         @Override
//         public void removeConfigurationEventListener(ConfigurationEventListener cel) {
//             // no‑op
//         }
    }

    /**
     * A {@link ModelInterpretationContext} that throws on any accessor.
     */
    static class ThrowingModelInterpretationContext extends ModelInterpretationContext {

        ThrowingModelInterpretationContext(Context ctx) {
            super(ctx);
        }

//         @Override
//         public Object getObject(String key) {
//             throw new RuntimeException("MIC accessor invoked");
//         }
    }

    /**
     * A concrete subclass of {@link Context} used to verify that the factory does not
     * require a specific implementation.
     */
    static class CustomContextSubclass extends ContextBase {

        @Override
        public String getName() {
            return "custom";
        }
        // All other behaviour is inherited from ContextBase (no‑op for our purposes)
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void makeInstance_returnsStatusListenerModelHandlerWithSameContext() {
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);
        assertNotNull(handler, "Factory should not return null");
        assertTrue(handler instanceof StatusListenerModelHandler, "Factory should create an instance of StatusListenerModelHandler");
        assertTrue(handler instanceof ContextAware, "Handler should implement ContextAware");
        ContextAware ca = (ContextAware) handler;
        assertSame(mockContext, ca.getContext(), "Handler's Context should be the one passed to the factory");
    }

    @Test
    void makeInstance_withNullContext_returnsHandlerThatHasNullContext() {
        Context nullContext = null;
        ModelInterpretationContext micWithNull = new ModelInterpretationContext(nullContext);
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(nullContext, micWithNull);
        assertNotNull(handler, "Factory should still return a handler instance even with null Context");
        assertTrue(handler instanceof StatusListenerModelHandler, "Handler should still be of type StatusListenerModelHandler");
        assertTrue(handler instanceof ContextAware, "Handler should implement ContextAware");
        ContextAware ca = (ContextAware) handler;
        assertNull(ca.getContext(), "Handler's Context should be null when null was supplied");
    }

    @Test
    void makeInstance_standardCase_returnsHandlerWithDefaultFields() {
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler, "Factory must return a StatusListenerModelHandler");
        assertTrue(handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame(mockContext, ca.getContext(), "Handler must keep the exact Context instance supplied to the factory");
        StatusListenerModelHandler slh = (StatusListenerModelHandler) handler;
        assertFalse(slh.inError, "inError should be false by default");
        assertNull(slh.effectivelyAdded, "effectivelyAdded should be null by default");
        assertNull(slh.statusListener, "statusListener should be null by default");
    }

    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        Context nullContext = null;
        ModelInterpretationContext micWithNull = new ModelInterpretationContext(nullContext);
        assertThrows(NullPointerException.class, () -> StatusListenerModelHandler.makeInstance(nullContext, micWithNull), "Passing a null Context should result in NPE");
    }

    @Test
    void makeInstance_nullModelInterpretationContext_stillCreatesHandler() {
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, null);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler);
        assertTrue(handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame(mockContext, ca.getContext());
    }

    @Test
    void makeInstance_bothArgumentsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StatusListenerModelHandler.makeInstance(null, null), "Both arguments null must cause NPE");
    }

    @Test
    void makeInstance_contextThatThrowsOnMethodCalls_returnsHandlerWithoutInvokingContext() {
        Context throwingContext = new ThrowingContext();
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(throwingContext, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler);
        assertTrue(handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame(throwingContext, ca.getContext(), "Handler must keep the reference even if the Context is hostile");
    }

    @Test
    void makeInstance_customContextSubclass_isStoredExactly() {
        Context customCtx = new CustomContextSubclass();
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(customCtx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame(customCtx, ca.getContext(), "The handler must store the exact subclass instance supplied");
    }

    @Test
    void makeInstance_spyContext_andThrowingMIC_noInteractionOccurs() {
        Context spyCtx = Mockito.spy(new CustomContextSubclass());
        ModelInterpretationContext throwingMIC = new ThrowingModelInterpretationContext(spyCtx);
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(spyCtx, throwingMIC);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler);
        Mockito.verifyNoInteractions(spyCtx);
    }

    @Test
    void makeInstance_normalContext_andThrowingMIC_stillCreatesHandler() {
        ModelInterpretationContext throwingMIC = new ThrowingModelInterpretationContext(mockContext);
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, throwingMIC);
        assertNotNull(handler);
        assertTrue(handler instanceof StatusListenerModelHandler);
        StatusListenerModelHandler slh = (StatusListenerModelHandler) handler;
        assertFalse(slh.inError);
        assertNull(slh.effectivelyAdded);
        assertNull(slh.statusListener);
    }

    @Test
    void makeInstance_returnsExactConcreteClass_notAProxyOrSubclass() {
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(mockContext, mic);
        assertEquals(StatusListenerModelHandler.class, handler.getClass(), "Factory must return an instance of the concrete class, not a proxy/subclass");
    }

    @Test
    void makeInstance_twoCallsProduceDistinctInstances() {
        ModelHandlerBase first = StatusListenerModelHandler.makeInstance(mockContext, mic);
        ModelHandlerBase second = StatusListenerModelHandler.makeInstance(mockContext, mic);
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each invocation must create a fresh handler instance");
    }
}