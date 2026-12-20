package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderModelHandlerTest {

    /**
     * Helper {@link ModelInterpretationContext} that forces {@code hasDependers}
     * to return {@code true} for a given appender name.  The class is a concrete
     * subclass (the original class is concrete) – this is allowed because the
     * restriction only forbids subclassing abstract classes or interfaces.
     */
    private static class TestMic extends ModelInterpretationContext {
        private final String dependerName;

        public TestMic(Context context, String dependerName) {
            super(context);
            this.dependerName = dependerName;
            // initialise the APPENDER_BAG map – the real implementation does this
            // via {@code createAppenderBags()}, but we can do it manually.
            createAppenderBags();
        }

        @Override
        public boolean hasDependers(String dependeeName) {
            return dependeeName != null && dependeeName.equals(dependerName);
        }
    }

    /**
     * Utility to set the private fields {@code name} and {@code className}
     * that are defined in {@code NamedComponentModel} (the superclass of
     * {@link AppenderModel}).  The fields are not exposed via public setters,
     * therefore reflection is required for the test.
     */
    private static void setAppenderModelNameAndClass(AppenderModel model,
                                                     String name,
                                                     String className) throws Exception {
        // NamedComponentModel defines a private field called "name"
        Field nameField = null;
        // NamedComponentModel defines a private field called "className"
        Field classField = null;

        Class<?> clazz = model.getClass().getSuperclass(); // NamedComponentModel
        while (clazz != null && (nameField == null || classField == null)) {
            try {
                if (nameField == null) {
                    nameField = clazz.getDeclaredField("name");
                }
            } catch (NoSuchFieldException ignored) {
            }
            try {
                if (classField == null) {
                    classField = clazz.getDeclaredField("className");
                }
            } catch (NoSuchFieldException ignored) {
            }
            clazz = clazz.getSuperclass();
        }

        assertNotNull("Could not locate field 'name' via reflection", nameField);
        assertNotNull("Could not locate field 'className' via reflection", classField);

        nameField.setAccessible(true);
        classField.setAccessible(true);
        nameField.set(model, name);
        classField.set(model, className);
    }

    /**
     * Test that when no dependant is defined for the appender, the handler
     * marks the model as skipped and does not attempt instantiation.
     */
    @Test
    public void testHandleSkippedWhenNoDependers() throws Exception {
        // Context can be null – the handler never dereferences it in the skip path.
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        AppenderModel appenderModel = new AppenderModel();
        setAppenderModelNameAndClass(appenderModel, "noDepender", "java.lang.Object");

        // The default implementation of hasDependers returns false.
        handler.handle(mic, appenderModel);

        // Verify that the model is marked as skipped.
        assertTrue("Model should be marked as skipped", appenderModel.isSkipped());

        // Verify that the private flag 'skipped' is true.
        Field skippedField = AppenderModelHandler.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        assertTrue("Handler should have 'skipped' = true", skippedField.getBoolean(handler));
    }

    /**
     * Test that a failure to instantiate the appender class results in a
     * {@link ModelHandlerException} and that the internal error flag is set.
     */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(null);
        // Force hasDependers to be true so that the code reaches the instantiation block.
        TestMic mic = new TestMic(null, "badAppender");

        AppenderModel appenderModel = new AppenderModel();
        setAppenderModelNameAndClass(appenderModel, "badAppender", "non.existent.FakeAppender");

        try {
            handler.handle(mic, appenderModel);
            fail("Expected ModelHandlerException due to missing class");
        } catch (ModelHandlerException e) {
            // expected
        }

        // Verify that the private flag 'inError' is true.
        Field inErrorField = AppenderModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        assertTrue("Handler should have 'inError' = true after failure", inErrorField.getBoolean(handler));
    }

    /**
     * Test the successful path: the appender is instantiated, pushed on the
     * object stack, started (because it implements {@link LifeCycle}) and
     * finally stored in the APPENDER_BAG map.
     */
    @Test
    public void testSuccessfulHandleAndPostHandle() throws Exception {
        // Use a concrete appender class that is part of Logback.  The class is
        // known to implement Appender<E> and LifeCycle.
        final String appenderClass = "ch.qos.logback.core.ConsoleAppender";

        // Mic that pretends the appender has a dependant.
        TestMic mic = new TestMic(null, "myAppender");
        // Ensure the APPENDER_BAG map exists.
        mic.createAppenderBags();

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(null);

        AppenderModel appenderModel = new AppenderModel();
        setAppenderModelNameAndClass(appenderModel, "myAppender", appenderClass);

        // -----------------------------------------------------------------
        // 1) invoke handle()
        // -----------------------------------------------------------------
        handler.handle(mic, appenderModel);

        // After handle() the appender should be on top of the object stack.
        Object top = mic.peekObject();
        assertNotNull("Object stack should contain the instantiated appender", top);
        assertTrue("Top of stack must be an Appender", top instanceof Appender);

        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) top;
        assertEquals("Appender name must be set by the handler", "myAppender", appender.getName());

        // -----------------------------------------------------------------
        // 2) invoke postHandle()
        // -----------------------------------------------------------------
        handler.postHandle(mic, appenderModel);

        // After postHandle the appender should have been removed from the stack.
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());

        // Verify that the appender was started (LifeCycle.start() should set started flag)
        assertTrue("Appender (LifeCycle) should be started after postHandle", ((LifeCycle) appender).isStarted());

        // Verify that the appender is stored in the APPENDER_BAG map.
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderBag = (Map<String, Appender<Object>>)
                mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        assertNotNull("APPENDER_BAG map must exist", appenderBag);
        assertTrue("APPENDER_BAG must contain the newly created appender", appenderBag.containsKey("myAppender"));
        assertSame("APPENDER_BAG must contain the same instance", appender, appenderBag.get("myAppender"));
    }
}
