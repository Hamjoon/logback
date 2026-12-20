package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_postHandle_4_STest {

    /**
     * Simple {@link EventEvaluator} implementation used only for the test.
     * It implements {@link LifeCycle} so that the handler can start it.
     */
    public static class TestEvaluator implements EventEvaluator, LifeCycle {

        private boolean started = false;

        @Override
        public boolean evaluate(Object event) {
            // trivial implementation – not used in this test
            return false;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // 1️⃣ Set up a real Logback context
        ContextBase context = new ContextBase();

        // 2️⃣ Create the model that represents an <evaluator> element
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEval");
        // Use the test evaluator defined above – it has a public no‑arg constructor
        model.setClazz(TestEvaluator.class.getName());

        // 3️⃣ Create the handler – the constructor requires a Context
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        // 4️⃣ Build a ModelInterpretationContext (the wrapper used by the processor)
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // 5️⃣ Invoke the method under test
        handler.postHandle(mic, model);

        // 6️⃣ Verify that the evaluator instance has been stored under the given name
        Object stored = mic.getObject("myEval");
        assertNotNull("Evaluator should be stored in the interpretation context", stored);
        assertTrue("Stored object must be an EventEvaluator", stored instanceof EventEvaluator);

        // 7️⃣ Verify that the evaluator has been started (LifeCycle contract)
        EventEvaluator evaluator = (EventEvaluator) stored;
        assertTrue("Evaluator should be started after postHandle", ((LifeCycle) evaluator).isStarted());
    }
}
