package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class EventEvaluatorModelHandler_getSupportedModelClass_2_STest {

    /**
     * Minimal {@link Context} implementation required only for constructing the
     * {@link EventEvaluatorModelHandler}. All methods return harmless defaults.
     */
    private static final Context DUMMY_CONTEXT = new Context() {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public void addInstanceListener(LifeCycle listener) { /* no‑op */ }
        @Override public void removeInstanceListener(LifeCycle listener) { /* no‑op */ }
        @Override public void reset() { /* no‑op */ }
    };

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler using the dummy context.
        EventEvaluatorModelHandler handler = new EventEvaluatorModelHandler(DUMMY_CONTEXT);

        // Act: invoke the protected method (accessible because the test is in the same package).
        Class<? extends Model> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class must be exactly EventEvaluatorModel.class
        assertEquals(
                "The supported model class should be EventEvaluatorModel.class",
                EventEvaluatorModel.class,
                supportedClass
        );

        // Additionally, verify that the class is assignable to Model (the generic contract).
        assertTrue(
                "Returned class should be assignable to Model",
                Model.class.isAssignableFrom(supportedClass)
        );
    }
}
