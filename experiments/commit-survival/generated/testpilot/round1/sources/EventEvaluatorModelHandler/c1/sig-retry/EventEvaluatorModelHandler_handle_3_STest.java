package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_handle_3_STest {

    /**
     * Verifies that {@link EventEvaluatorModelHandler#handle(InterpretationContext, Model)}
     * creates an {@link EventEvaluator} instance, registers it in the interpretation
     * context's object map under the supplied name and does not throw an exception.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy EventEvaluator implementation that can be instantiated by the handler
        class DummyEvaluator implements EventEvaluator, LifeCycle {
            private Context context;
            private String name;

            @Override public boolean evaluate(Object event) { return false; }

            @Override public void start() {}

            @Override public void stop() {}

            @Override public boolean isStarted() { return true; }

            @Override public void setContext(Context context) { this.context = context; }

            @Override public Context getContext() { return this.context; }

            @Override public void setName(String name) { this.name = name; }

            @Override public String getName() { return this.name; }
        }

        // mock the model – we only need the name and the class name
        EventEvaluatorModel model = Mockito.mock(EventEvaluatorModel.class);
        Mockito.when(model.getName()).thenReturn("myEvaluator");
        Mockito.when(model.getClazz()).thenReturn(DummyEvaluator.class.getName());

        // mock the InterpretationContext and its collaborators
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);
        Map<String, Object> objectMap = new HashMap<>();

        Mockito.when(mic.getContext()).thenReturn(ctx);
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);

        // the handler under test (requires a Context in its constructor)
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(ctx);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // the object map must contain the newly created evaluator under the given name
        assertTrue("Object map should contain the evaluator under the configured name",
                objectMap.containsKey("myEvaluator"));
        Object stored = objectMap.get("myEvaluator");
        assertNotNull("Stored object must not be null", stored);
        assertTrue("Stored object must be an EventEvaluator", stored instanceof EventEvaluator);
        assertEquals("Stored evaluator must be of the expected class",
                DummyEvaluator.class, stored.getClass());

        // the evaluator should have received the context (the handler sets it)
        DummyEvaluator evaluator = (DummyEvaluator) stored;
        assertEquals("Evaluator's context must be the one supplied by the MIC",
                ctx, evaluator.getContext());
    }
}
