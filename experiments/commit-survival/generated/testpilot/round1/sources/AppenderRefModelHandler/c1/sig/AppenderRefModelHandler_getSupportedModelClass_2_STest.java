package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code getSupportedModelClass()}
     * method as a public one for testing purposes.
     */
    private static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        public Class<? extends AppenderRefModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler();
        Class<? extends AppenderRefModel> supportedClass = handler.exposeGetSupportedModelClass();

        // The handler should report that it supports the AppenderRefModel class.
        assertNotNull("Supported model class must not be null", supportedClass);
        assertEquals("Handler should support AppenderRefModel.class",
                AppenderRefModel.class, supportedClass);
    }
}
