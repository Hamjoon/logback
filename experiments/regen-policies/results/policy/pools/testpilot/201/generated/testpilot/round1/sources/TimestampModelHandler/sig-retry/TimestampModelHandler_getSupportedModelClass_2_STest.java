package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * visible for testing. It supplies a {@link ContextBase} instance required by
     * the {@link TimestampModelHandler} constructor.
     */
    private static class TestableTimestampModelHandler extends TimestampModelHandler {
        public TestableTimestampModelHandler() {
            super(new ContextBase());
        }

        @SuppressWarnings("unchecked")
        public Class<TimestampModel> exposeGetSupportedModelClass() {
            // The original method returns {@code Class<? extends Model>},
            // but we know the concrete type is {@code TimestampModel}.
            return (Class<TimestampModel>) super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableTimestampModelHandler handler = new TestableTimestampModelHandler();

        Class<TimestampModel> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler must report {@link TimestampModel} as the supported model class.
        assertEquals("Supported model class should be TimestampModel.class",
                TimestampModel.class, supportedClass);

        // Additionally verify that the returned class is a subclass of Model.
        assertTrue("Supported class should be assignable to Model",
                Model.class.isAssignableFrom(supportedClass));
    }
}
