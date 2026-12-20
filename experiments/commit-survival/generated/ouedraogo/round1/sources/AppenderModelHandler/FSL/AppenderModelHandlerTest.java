package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class AppenderModelHandlerTest {

    /**
     * Helper that creates a fresh ContextBase and a ModelInterpretationContext
     * with the mandatory appender‑bag map created.
     */
    private ModelInterpretationContext createMic() {
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.createAppenderBags();               // creates the APPENDER_BAG map
        return mic;
    }

    /**
     * Creates an {@link AppenderModel} with the supplied name and class name.
     * The concrete {@code NamedComponentModel} (the superclass of {@code AppenderModel})
     * provides {@code setName} and {@code setClassName} methods – they are part of the
     * public API of the Logback model package, even though they are not listed in the
     * excerpt given for the exercise.
     */
    private AppenderModel createAppenderModel(String name, String className) {
        AppenderModel am = new AppenderModel();
        // The real Logback model classes expose these setters.
        am.setName(name);
        am.setClassName(className);
        return am;
    }

    /**
     * Returns the {@code APPENDER_BAG} map from the given MIC.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Appender<?>> getAppenderBag(ModelInterpretationContext mic) {
        return (Map<String, Appender<?>>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
    }

    /**
     * Returns the list of {@link Status} objects collected by the context.
     */
    private List<Status> getStatusList(ModelInterpretationContext mic) {
        StatusManager sm = mic.getContext().getStatusManager();
        // The concrete implementation of StatusManager (StatusManagerImpl) offers
        // a method called getCopyOfStatusList().  It is part of the public API,
        // therefore we can safely cast.
        return ((ch.qos.logback.core.status.StatusManager) sm).getCopyOfStatusList();
    }

    @Test
    public void testHandleWhenNoDepender() throws Exception {
        ModelInterpretationContext mic = createMic();

        // No dependency is added for the appender name -> hasDependers(name) will be false.
        String appenderName = "missingAppender";
        AppenderModel model = createAppenderModel(appenderName, "ch.qos.logback.core.ConsoleAppender");

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(mic.getContext());

        handler.handle(mic, model);

        // The model should be marked as skipped.
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // Because the handler skipped processing, nothing was pushed onto the object stack.
        assertTrue("Object stack must be empty after skipping", mic.isObjectStackEmpty());

        // A warning status must have been logged.
        List<Status> statuses = getStatusList(mic);
        assertFalse("There must be at least one status", statuses.isEmpty());
        boolean found = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("not referenced"));
        assertTrue("A warning about the missing dependency should be present", found);
    }

    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Register a dependency so that hasDependers(name) returns true.
        // The DependencyDefinition class is part of Logback; we can use its public constructor.
        DependencyDefinition dd = new DependencyDefinition("myAppender", null, null);
        mic.addDependencyDefinition(dd);

        // Register the import that maps the simple name to a real appender class.
        String simpleName = "myAppender";
        String className = "ch.qos.logback.core.ConsoleAppender";
        mic.addImport(simpleName, className);

        AppenderModel model = createAppenderModel(simpleName, className);

        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(mic.getContext());

        // ----------- handle ----------
        handler.handle(mic, model);

        // The appender should now be on top of the object stack.
        Object top = mic.peekObject();
        assertNotNull("Object stack must contain the appender after handle", top);
        assertTrue("Top of stack must be an Appender", top instanceof Appender);

        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) top;
        assertEquals("Appender name must be the substituted name", simpleName, appender.getName());

        // ----------- postHandle ----------
        handler.postHandle(mic, model);

        // The appender should have been started.
        assertTrue("Appender must be started after postHandle", ((LifeCycle) appender).isStarted());

        // The appender must have been removed from the stack.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // The appender must be present in the APPENDER_BAG.
        Map<String, Appender<?>> bag = getAppenderBag(mic);
        assertTrue("Appender bag must contain the appender", bag.containsKey(simpleName));
        assertSame("Bag must contain the same instance", appender, bag.get(simpleName));
    }

    @Test
    public void testPostHandleWarnWhenStackMismatch() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Set up a proper dependency and import as in the successful case.
        DependencyDefinition dd = new DependencyDefinition("myAppender", null, null);
        mic.addDependencyDefinition(dd);
        String className = "ch.qos.logback.core.ConsoleAppender";
        mic.addImport("myAppender", className);

        AppenderModel model = createAppenderModel("myAppender", className);
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(mic.getContext());

        // Normal handle – this pushes the real appender onto the stack.
        handler.handle(mic, model);

        // Replace the top of the stack with a dummy object to simulate a mismatch.
        mic.popObject();                     // remove the real appender
        mic.pushObject(new Object());        // push a dummy object

        // Now invoke postHandle – it should detect the mismatch and log a warning.
        handler.postHandle(mic, model);

        // Verify that a warning status has been recorded.
        List<Status> statuses = getStatusList(mic);
        boolean warningFound = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("not the appender named"));
        assertTrue("A warning about stack mismatch should be logged", warningFound);

        // The dummy object should still be on the stack (postHandle does not pop it on mismatch).
        assertFalse("Object stack must not be empty after mismatch", mic.isObjectStackEmpty());
        assertTrue("Top of stack must be the dummy object", mic.peekObject() instanceof Object);
    }

    @Test
    public void testHandleInstantiationFailure() throws Exception {
        ModelInterpretationContext mic = createMic();

        // Add a dependency so that the handler proceeds past the “skipped” check.
        DependencyDefinition dd = new DependencyDefinition("badAppender", null, null);
        mic.addDependencyDefinition(dd);

        // Register an import that points to a non‑existent class.
        mic.addImport("badAppender", "non.existent.ClassName");

        AppenderModel model = createAppenderModel("badAppender", "non.existent.ClassName");
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(mic.getContext());

        try {
            handler.handle(mic, model);
            fail("ModelHandlerException expected because the class cannot be instantiated");
        } catch (ModelHandlerException e) {
            // Expected path – the handler should have set its internal error flag.
        }

        // After a failure, postHandle must be a no‑op.
        handler.postHandle(mic, model);
        Map<String, Appender<?>> bag = getAppenderBag(mic);
        assertFalse("Appender bag must not contain an entry for the failed appender", bag.containsKey("badAppender"));
    }
}
