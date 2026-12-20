package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.Context;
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
     * Simple {@link EventEvaluator} implementation used for the test.
     */
    public static class TestEvaluator implements EventEvaluator, LifeCycle {

        private Context context;
        private boolean started = false;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        @Override
        public boolean isStarted() {
            return this.started;
        }

        @Override
        public boolean evaluate(Object event) {
            // trivial implementation – not used in this test
            return false;
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Joran interpretation context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // a real map that the handler is expected to populate
        Map<String, Object> objectMap = new HashMap<>();
        Mockito.when(mic.getObjectMap()).thenReturn(objectMap);

        // build the model that describes the evaluator to be created
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClazz(TestEvaluator.class.getName()); // class name to instantiate
        model.setName("myTestEvaluator");               // name under which it will be registered

        // the handler under test
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler();

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // the evaluator should be stored in the object map under the given name
        assertTrue("Object map should contain the evaluator", objectMap.containsKey("myTestEvaluator"));
        Object stored = objectMap.get("myTestEvaluator");
        assertTrue("Stored object should be a TestEvaluator", stored instanceof TestEvaluator);
        TestEvaluator evaluator = (TestEvaluator) stored;

        // the evaluator must have received the Context from the MIC
        assertSame("Evaluator should have the same Context as supplied by MIC", mockContext, evaluator.getContext());

        // the handler should have started the evaluator (LifeCycle.start())
        assertTrue("Evaluator should be started after handling", evaluator.isStarted());
    }
}
