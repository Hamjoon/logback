package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that makes the protected {@code getSupportedModelClass()} method
     * visible for testing and supplies a {@link ContextBase} required by the
     * {@link TimestampModelHandler} constructor.
     */
    private static class TestableTimestampModelHandler extends TimestampModelHandler {
        public TestableTimestampModelHandler() {
            super(new ContextBase());
        }

        public Class<TimestampModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableTimestampModelHandler handler = new TestableTimestampModelHandler();
        Class<TimestampModel> supportedClass = handler.exposeGetSupportedModelClass();
        assertEquals("The handler should support TimestampModel class",
                     TimestampModel.class, supportedClass);
    }
}
