package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_STest {

    /**
     * A thin concrete subclass that supplies the required {@code Context}
     * to the {@link AppenderRefModelHandler} constructor and exposes the
     * protected {@code getSupportedModelClass()} method as a public one
     * for testing purposes.
     */
    private static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        public TestableAppenderRefModelHandler() {
            // AppenderRefModelHandler requires a Context; ContextBase is a simple concrete implementation.
            super(new ContextBase());
        }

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
