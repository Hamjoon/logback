package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ElseModelHandler#getSupportedModelClass()}.
 *
 * The original test failed because {@link ElseModelHandler} does not have a no‑arg
 * constructor – it requires a {@link Context} instance.  This test supplies a
 * minimal stub implementation of {@link Context} so that the handler can be
 * instantiated without pulling in the full Logback runtime.
 */
public class ElseModelHandler_getSupportedModelClass_2_SBTest {

    /**
     * Very small stub of {@link Context}.  Only the methods required by the
     * {@link ElseModelHandler} constructor are implemented; all others return
     * default values or do nothing.
     */
    private static class SimpleContext implements Context {

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public void removeObject(String key) { /* no‑op */ }

        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }

        // The remaining methods are defaulted to no‑op / null implementations.
        // They are not used by ElseModelHandler in this test.
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.spi.LifeCycleListener> getLifeCycleListeners() { return java.util.Collections.emptyList(); }
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setFrameworkPackages(java.util.List<String> frameworkPackages) {}
        @Override public java.util.List<String> getFrameworkPackages() { return java.util.Collections.emptyList(); }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setContextName(String contextName) {}
        @Override public String getContextName() { return null; }
        @Override public void setProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public void putObject(String key, Object value, boolean replace) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.spi.LifeCycleListener> getInstanceListeners() { return java.util.Collections.emptyList(); }
    }

    @Test
    public void testGetSupportedModelClass() {
        // Arrange: create a minimal Context and the handler instance
        Context context = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(context);

        // Act: retrieve the supported model class
        Class<?> supportedClass = handler.getSupportedModelClass();

        // Assert: it must be ElseModel.class
        assertEquals("ElseModelHandler should support ElseModel class",
                ElseModel.class, supportedClass);
    }
}
