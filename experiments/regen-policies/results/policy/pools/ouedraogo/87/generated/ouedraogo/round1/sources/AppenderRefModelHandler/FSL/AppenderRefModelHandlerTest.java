package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /**
     * Helper to create a dynamic proxy that implements {@link AppenderAttachable}
     * and records whether {@code addAppender} has been invoked and with which
     * {@link Appender} instance.
     */
    private static class AttachableProxy implements InvocationHandler {
        boolean addAppenderCalled = false;
        Appender<?> addedAppender = null;

        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> create() {
            return (AppenderAttachable<Object>) Proxy.newProxyInstance(
                    AppenderAttachable.class.getClassLoader(),
                    new Class[]{AppenderAttachable.class},
                    this);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("addAppender".equals(method.getName()) && args != null && args.length == 1) {
                addAppenderCalled = true;
                addedAppender = (Appender<?>) args[0];
                return null;
            }
            // For the other methods return reasonable defaults
            if (method.getReturnType() == boolean.class) {
                return false;
            }
            if (method.getReturnType() == Appender.class) {
                return null;
            }
            if (method.getReturnType() == java.util.Iterator.class) {
                return java.util.Collections.emptyIterator();
            }
            return null;
        }
    }

    /**
     * Helper to create a dynamic proxy that implements {@link Appender}
     * and returns a fixed name.
     */
    private static class AppenderProxy implements InvocationHandler {
        private final String name;

        AppenderProxy(String name) {
            this.name = name;
        }

        @SuppressWarnings("unchecked")
        Appender<Object> create() {
            return (Appender<Object>) Proxy.newProxyInstance(
                    Appender.class.getClassLoader(),
                    new Class[]{Appender.class},
                    this);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("getName".equals(method.getName())) {
                return name;
            }
            // All other methods are no‑ops / return defaults
            if (method.getReturnType() == void.class) {
                return null;
            }
            if (method.getReturnType() == boolean.class) {
                return false;
            }
            if (method.getReturnType() == String.class) {
                return null;
            }
            return null;
        }
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context dummyContext = null; // Context is not needed for this test
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(dummyContext, null);
        assertNotNull(handler);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertEquals(AppenderRefModel.class, supported);
    }

    @Test
    public void testHandleWhenTopOfStackIsNotAppenderAttachable() throws ModelHandlerException {
        // Create a MIC with a null context (the context is not used by the code path we test)
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Push an object that does NOT implement AppenderAttachable
        mic.pushObject("I am not attachable");

        // Prepare a simple AppenderRefModel
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // The handler should have recorded an error condition
        assertTrue("Handler should be in error state when top object is not AppenderAttachable",
                handler.inError);
    }

    @Test
    public void testHandleAttachesExistingAppender() throws ModelHandlerException {
        // Prepare MIC
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Create and push a proxy that implements AppenderAttachable
        AttachableProxy attachableProxy = new AttachableProxy();
        AppenderAttachable<Object> attachable = attachableProxy.create();
        mic.pushObject(attachable);

        // Build an appender bag with a single appender named "myAppender"
        AppenderProxy appenderProxy = new AppenderProxy("myAppender");
        Appender<Object> appender = appenderProxy.create();
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("myAppender", appender);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, appenderBag);

        // Create model that refers to the existing appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        // Execute handler
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // Verify that the attachable received the appender
        assertTrue("addAppender should have been called on the attachable", attachableProxy.addAppenderCalled);
        assertSame("The attached appender should be the one from the bag", appender, attachableProxy.addedAppender);
    }

    @Test
    public void testHandleWhenAppenderNotFoundDoesNotAttach() throws ModelHandlerException {
        // Prepare MIC
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Attach a proxy attachable
        AttachableProxy attachableProxy = new AttachableProxy();
        AppenderAttachable<Object> attachable = attachableProxy.create();
        mic.pushObject(attachable);

        // Create an empty appender bag
        Map<String, Appender> emptyBag = new HashMap<>();
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, emptyBag);

        // Model refers to a non‑existent appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        // Execute handler
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // No appender should have been attached
        assertFalse("addAppender must not be called when appender is missing", attachableProxy.addAppenderCalled);
        // The handler should still be in a non‑error state (inError is only set for stack type errors)
        assertFalse("Handler should not be in error state when appender is simply missing", handler.inError);
    }
}
