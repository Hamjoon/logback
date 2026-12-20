package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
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
        private String name; // required by EventEvaluator in newer Logback versions

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        // (optional) getter – not used by the test but satisfies the interface contract
        @Override
        public String getName() {
            return this.name;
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
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(mockContext);

        // a real map that the handler is expected to populate
        Map<String, Object> objectMap = new HashMap<>();
        Mockito.when(ic.getObjectMap()).thenReturn(objectMap);

        // build the model that describes the evaluator to be created
        EventEvaluatorModel model = new EventEvaluatorModel();
        // In the current Logback API the method is setClass (or setClassName)
        // setClass is used here; if the API uses setClassName, adjust accordingly.
        model.setClass(TestEvaluator.class.getName());
        model.setName("myTestEvaluator");

        // the handler under test – it requires a Context in its constructor
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(mockContext);

        // ----- act -----------------------------------------------------------
        handler.handle(ic, model);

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
