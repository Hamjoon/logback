package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Minimal {@link Context} implementation required only for constructing
     * {@link AppenderRefModelHandler}. All methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override public String getName() { return "simple"; }

        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}

        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}

        @Override public void start() {}

        @Override public void stop() {}

        @Override public boolean isStarted() { return true; }

        @Override public void reset() {}

        @Override public void putObject(String key, Object value) {}

        @Override public Object getObject(String key) { return null; }

        @Override public void putProperty(String key, String value) {}

        @Override public String getProperty(String key) { return null; }

        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }

        @Override public void setName(String name) {}

        @Override public void setContext(Context context) {}

        @Override public Context getContext() { return this; }

        @Override public void addError(String msg) {}

        @Override public void addError(String msg, Throwable ex) {}

        @Override public void addInfo(String msg) {}

        @Override public void addInfo(String msg, Throwable ex) {}

        @Override public void addWarn(String msg) {}

        @Override public void addWarn(String msg, Throwable ex) {}

        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}

        @Override public java.util.List<ch.qos.logback.core.status.Status> getStatusManager() { return java.util.Collections.emptyList(); }

        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }

        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}

        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create an instance of the handler under test with a dummy Context
        AppenderRefModelHandler handler = new AppenderRefModelHandler(new SimpleContext());

        // Act: invoke the protected method (accessible because the test resides in the same package)
        Class<? extends AppenderRefModel> supportedClass = handler.getSupportedModelClass();

        // Assert: the returned class should be exactly AppenderRefModel.class
        assertEquals("Supported model class should be AppenderRefModel.class",
                     AppenderRefModel.class, supportedClass);
    }
}
