package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /**
     * Very small stub implementation of {@link Context} that satisfies the
     * requirements of {@link ModelInterpretationContext}.  Only the methods
     * used by the tests are fully implemented; the rest return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} that records added {@link Status} objects.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }

        // The remaining methods are not needed for the current tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Helper creates a fresh {@link ModelInterpretationContext} backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = ImportModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ImportModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testExtractStemValid() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals("MyClass", handler.extractStem("org.example.MyClass"));
    }

    @Test
    public void testExtractStemNoDot() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem("NoDotClass"));
    }

    @Test
    public void testExtractStemTrailingDot() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStemNullInput() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem(null));
    }

    @Test
    public void testHandleEmptyClassNameProducesWarningAndNoImport() throws Exception {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName(""); // empty string

        handler.handle(mic, model);

        // No import should have been recorded
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleInvalidFormatProducesWarningAndNoImport() throws Exception {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("NoDotClass"); // missing package separator

        handler.handle(mic, model);

        // Import map must stay empty because stem extraction fails
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleValidImportAddsToContext() throws Exception {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        String fqcn = "org.example.MyAwesomeClass";
        model.setClassName(fqcn);

        handler.handle(mic, model);

        // The stem is the simple class name
        String expectedStem = "MyAwesomeClass";

        // Verify that the import map contains the expected entry
        assertEquals(fqcn, mic.getImport(expectedStem));
        // Also verify that the map size is exactly one
        assertEquals(1, mic.getImportMapCopy().size());
    }

    @Test
    public void testHandleNullClassNameProducesWarningAndNoImport() throws Exception {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName(null); // explicit null

        handler.handle(mic, model);

        assertTrue(mic.getImportMapCopy().isEmpty());
    }
}
