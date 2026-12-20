package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_SBTest {

    /** Minimal stub implementation of {@link Context} required for the handler's constructor. */
    private static class DummyContext implements Context {

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public Object putObject(String key, Object value) {
            return null;
        }

        @Override
        public void removeObject(String key) {
            // no‑op
        }

        @Override
        public void addListener(ContextAware listener) {
            // no‑op
        }

        @Override
        public void removeListener(ContextAware listener) {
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
    }

    /** Subclass that exposes the protected method as public for testing. */
    private static class TestHandler extends EventEvaluatorModelHandler {
        TestHandler() {
            super(new DummyContext());
        }

        public Class<EventEvaluatorModel> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<EventEvaluatorModel> supportedClass = handler.exposeSupportedModelClass();
        assertEquals("The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class, supportedClass);
    }
}
