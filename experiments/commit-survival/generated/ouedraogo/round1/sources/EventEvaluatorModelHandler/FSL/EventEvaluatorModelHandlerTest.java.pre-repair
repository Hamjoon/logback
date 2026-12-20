package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.OnMarkerEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandlerTest {

    /**
     * Helper that sets the private {@code className} field of {@link EventEvaluatorModel}
     * using reflection. The real Logback source defines this field but it is not part of
     * the public API that we were given.
     */
    private void setModelClassName(EventEvaluatorModel model, String className) throws Exception {
        Field f = EventEvaluatorModel.class.getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, className);
    }

    /**
     * Test the normal successful flow:
     * <ul>
     *   <li>the model provides a class name that is resolved via an import</li>
     *   <li>the evaluator is instantiated, pushed on the MIC stack and started</li>
     *   <li>the evaluator is stored in the evaluator map held by the context</li>
     * </ul>
     */
    @Test
    public void testHandleAndPostHandleSuccessWithImport() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a Context that contains an empty evaluator map.
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();
        @SuppressWarnings("unchecked")
        Map<String, EventEvaluator<?>> evaluatorMap = new HashMap<>();
        ctx.putObject(CoreConstants.EVALUATOR_MAP, evaluatorMap);

        // -----------------------------------------------------------------
        // 2. Build a ModelInterpretationContext and register an import that
        //    maps a short name to the real evaluator class.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // short name used in the XML model
        String shortName = "MyOnMarkerEval";
        // fully‑qualified class name of a concrete EventEvaluator implementation
        String fqcn = OnMarkerEvaluator.class.getName();
        mic.addImport(shortName, fqcn);

        // -----------------------------------------------------------------
        // 3. Create an EventEvaluatorModel, set its tag, name and class name.
        // -----------------------------------------------------------------
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");                 // the tag used by the handler
        model.setName("myEvaluator");               // logical name of the evaluator
        setModelClassName(model, shortName);        // class attribute (via reflection)

        // -----------------------------------------------------------------
        // 4. Exercise the handler.
        // -----------------------------------------------------------------
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // after handle the evaluator must be on top of the MIC object stack
        Object top = mic.peekObject();
        assertNotNull("Evaluator should have been pushed on the stack", top);
        assertTrue("Pushed object must implement EventEvaluator", top instanceof EventEvaluator);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) top;

        // -----------------------------------------------------------------
        // 5. Run postHandle – it should start the evaluator and put it into the map.
        // -----------------------------------------------------------------
        handler.postHandle(mic, model);

        // the evaluator implements LifeCycle – it must be started
        assertTrue("Evaluator should have been started", ((LifeCycle) evaluator).isStarted());

        // the evaluator must have been removed from the MIC stack
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // the evaluator map must contain the newly created evaluator under its name
        EventEvaluator<?> stored = evaluatorMap.get("myEvaluator");
        assertNotNull("Evaluator map must contain the evaluator", stored);
        assertSame("Stored evaluator must be the same instance", evaluator, stored);
    }

    /**
     * Test the error path when the model does not specify a class name and the
     * default component registry cannot supply a default class.
     */
    @Test
    public void testHandleMissingClassAndNoDefault() throws Exception {
        Context ctx = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Ensure the default registry does NOT know any default for the "evaluator" tag
        // (we simply leave it empty – findDefaultComponentTypeByTag will return null).

        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setName("noClassEvaluator");
        // do NOT set a class name – the handler will look for a default and fail.

        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);

        // Because of the error the handler must not have pushed anything onto the stack.
        assertTrue("Object stack must be empty after error handling", mic.isObjectStackEmpty());

        // postHandle should simply return without throwing.
        handler.postHandle(mic, model);
    }

    /**
     * Test that {@code postHandle} reports an error when the context does not contain
     * the evaluator map (the key {@link CoreConstants#EVALUATOR_MAP} is missing).
     */
    @Test
    public void testPostHandleWhenEvaluatorMapMissing() throws Exception {
        // -----------------------------------------------------------------
        // 1. Context without an evaluator map.
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();

        // -----------------------------------------------------------------
        // 2. MIC with an import that resolves to a real evaluator class.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String shortName = "MyOnMarkerEval2";
        mic.addImport(shortName, OnMarkerEvaluator.class.getName());

        // -----------------------------------------------------------------
        // 3. Model with class name set via reflection.
        // -----------------------------------------------------------------
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluator");
        model.setName("evalWithoutMap");
        setModelClassName(model, shortName);

        // -----------------------------------------------------------------
        // 4. Run handle – this will succeed and push the evaluator.
        // -----------------------------------------------------------------
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);
        handler.handle(mic, model);
        assertFalse("Evaluator should be on the stack", mic.isObjectStackEmpty());

        // -----------------------------------------------------------------
        // 5. Run postHandle – it should try to retrieve the map, fail and log an error.
        // -----------------------------------------------------------------
        handler.postHandle(mic, model);

        // The stack must be empty after postHandle (pop succeeded)
        assertTrue("Object stack must be empty after postHandle even when map is missing", mic.isObjectStackEmpty());

        // Verify that an error status was recorded.
        // The default StatusManager implementation stores statuses; we can inspect it.
        // ContextBase returns a StatusManagerImpl which implements getCopyOfStatusList().
        // We use reflection because the method is not part of the public API we were given.
        Object statusMgr = ctx.getStatusManager();
        assertNotNull("StatusManager must be non‑null", statusMgr);
        // The concrete class has a method getCopyOfStatusList()
        java.lang.reflect.Method m = statusMgr.getClass().getMethod("getCopyOfStatusList");
        @SuppressWarnings("unchecked")
        java.util.List<ch.qos.logback.core.status.Status> statusList =
                (java.util.List<ch.qos.logback.core.status.Status>) m.invoke(statusMgr);
        boolean found = false;
        for (ch.qos.logback.core.status.Status s : statusList) {
            if (s.getMessage().contains("Could not find EvaluatorMap")) {
                found = true;
                break;
            }
        }
        assertTrue("An error status about missing EvaluatorMap must have been logged", found);
    }
}
