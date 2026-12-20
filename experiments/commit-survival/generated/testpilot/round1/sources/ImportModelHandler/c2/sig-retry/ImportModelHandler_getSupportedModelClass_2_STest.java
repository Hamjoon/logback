package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportModelHandler_getSupportedModelClass_2_STest {

    /**
     * Minimal {@link Context} implementation required only to satisfy the
     * {@link ImportModelHandler} constructor. All methods are no‑ops because
     * the test does not depend on any Context behaviour.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public void addListener(ch.qos.logback.core.spi.ContextListener listener) { }
        @Override public void removeListener(ch.qos.logback.core.spi.ContextListener listener) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return false; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public void removeObject(String key) { }
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Arrange: create an instance of the class under test with a dummy Context
        ImportModelHandler handler = new ImportModelHandler(new DummyContext());

        // Act: access the protected method via reflection
        Method method = ImportModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ImportModel> result = (Class<ImportModel>) method.invoke(handler);

        // Assert: the returned class should be ImportModel.class
        assertEquals("The supported model class should be ImportModel.class",
                     ImportModel.class, result);
    }
}
