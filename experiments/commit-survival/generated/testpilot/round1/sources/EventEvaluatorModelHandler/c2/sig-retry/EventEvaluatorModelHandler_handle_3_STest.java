package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class EventEvaluatorModelHandler_handle_3_STest {

    /**
     * Minimal {@link EventEvaluator} implementation used only for this test.
     */
    public static class DummyEvaluator implements EventEvaluator {

        private String name;

        @Override
        public boolean evaluate(Object event) {
            return false;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        // LifeCycle methods are not required for the test, but we provide empty
        // implementations to keep the compiler happy if the interface is extended.
        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return false; }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the handler and mock the collaborators
        // -----------------------------------------------------------------
        Context context = mock(Context.class);
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(context);

        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(context);

        // -----------------------------------------------------------------
        // Arrange – prepare a model that mimics an <evaluator> element
        // -----------------------------------------------------------------
        EventEvaluatorModel model = mock(EventEvaluatorModel.class);
        Map<String, String> attrs = new HashMap<>();
        attrs.put("name", "myDummyEval");
        attrs.put("class", DummyEvaluator.class.getName()); // fully‑qualified class name
        when(model.getAttributeMap()).thenReturn(attrs);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        handler.handle(mic, model);

        // -----------------------------------------------------------------
        // Assert – verify that the evaluator was instantiated, stored and
        //          pushed onto the interpretation context stack.
        // -----------------------------------------------------------------
        // Capture the object that was put into the Context
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(context).putObject(keyCaptor.capture(), valueCaptor.capture());

        assertEquals("myDummyEval", keyCaptor.getValue());
        assertTrue("The stored object must be an EventEvaluator",
                valueCaptor.getValue() instanceof EventEvaluator);
        assertTrue("The stored object must be an instance of DummyEvaluator",
                valueCaptor.getValue() instanceof DummyEvaluator);

        // Verify that the same instance was pushed onto the MIC stack
        verify(mic).pushObject(valueCaptor.getValue());
    }
}
