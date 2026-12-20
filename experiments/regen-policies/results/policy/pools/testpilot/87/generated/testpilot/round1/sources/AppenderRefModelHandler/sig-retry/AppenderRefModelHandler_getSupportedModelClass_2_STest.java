package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_STest {

    /**
     * Subclass that supplies a {@link ch.qos.logback.core.Context} to the
     * {@link AppenderRefModelHandler} constructor and exposes the protected
     * {@code getSupportedModelClass()} method as a public method so that it can be
     * exercised from a test.
     */
    private static class TestableAppenderRefModelHandler extends AppenderRefModelHandler {
        TestableAppenderRefModelHandler() {
            super(new ContextBase()); // provide a concrete Context instance
        }

        public Class<? extends AppenderRefModel> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testGetSupportedModelClass() {
        TestableAppenderRefModelHandler handler = new TestableAppenderRefModelHandler();
        Class<? extends AppenderRefModel> supportedClass = handler.getSupportedModelClassPublic();

        // The handler should report that it supports the AppenderRefModel class.
        assertEquals("AppenderRefModelHandler should support AppenderRefModel",
                AppenderRefModel.class, supportedClass);
    }
}
