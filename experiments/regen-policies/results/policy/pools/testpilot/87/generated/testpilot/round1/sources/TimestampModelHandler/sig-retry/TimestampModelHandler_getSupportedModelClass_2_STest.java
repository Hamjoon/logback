package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModelHandler_getSupportedModelClass_2_STest {

    // Subclass to expose the protected method for testing
    private static class TestHandler extends TimestampModelHandler {
        public TestHandler() {
            super(new ContextBase()); // provide required Context instance
        }

        public Class<?> callGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestHandler handler = new TestHandler();
        Class<?> supportedClass = handler.callGetSupportedModelClass();
        assertEquals("TimestampModelHandler should support TimestampModel class",
                     TimestampModel.class, supportedClass);
    }
}
