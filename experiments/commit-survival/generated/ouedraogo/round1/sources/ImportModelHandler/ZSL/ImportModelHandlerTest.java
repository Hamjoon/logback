package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;

public class ImportModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used for tests.
     * All methods return harmless defaults; the only method that matters
     * for {@link ContextAwareBase} is {@link #getStatusManager()}.
     */
    private static class MinimalContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small {@link StatusManager} that just records the messages it receives.
     * This allows us to inspect warnings produced by the handler (if we need to).
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void add(Status status, int i) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public List<Status> getCopyOfStatusList(int i) { return getCopyOfStatusList(); }
        @Override public List<Status> getStatusList() { return statusList; }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addInfo(Status status, int i) {}
        @Override public void addWarn(Status status, int i) {}
        @Override public void addError(Status status, int i) {}
    }

    /**
     * Sub‑class of {@link ImportModelHandler} that captures warnings emitted via
     * {@link ContextAwareBase#addWarn(String)} so that the tests can assert on them.
     */
    private static class TestableImportModelHandler extends ImportModelHandler {
        private final List<String> warnings = new ArrayList<>();

        public TestableImportModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg); // still forward to the base implementation
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    @Test
    public void testMakeInstanceReturnsImportModelHandler() {
        Context ctx = new MinimalContext();
        ModelHandlerBase handler = ImportModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ImportModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new MinimalContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testExtractStemVariousCases() {
        Context ctx = new MinimalContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);

        // null input
        assertNull(handler.extractStem(null));

        // normal fully‑qualified name
        assertEquals("FooBar", handler.extractStem("com.example.FooBar"));

        // name without a dot -> cannot extract stem
        assertNull(handler.extractStem("FooBar"));

        // name ending with a dot -> illegal
        assertNull(handler.extractStem("com.example."));

        // name with multiple dots, should return the part after last dot
        assertEquals("Baz", handler.extractStem("org.sample.sub.Baz"));
    }

    @Test
    public void testHandleEmptyClassNameProducesWarningAndNoImport() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName(""); // empty string

        handler.handle(mic, model);

        // Expect a warning about empty className
        assertThat(handler.getWarnings(), Matchers.hasItem("Empty className not allowed"));

        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleNullClassNameProducesWarningAndNoImport() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName(null); // null

        handler.handle(mic, model);

        // Same warning as empty case (OptionHelper treats null as empty)
        assertThat(handler.getWarnings(), Matchers.hasItem("Empty className not allowed"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleInvalidFormatNoDotProducesWarningAndNoImport() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("JustAClassName"); // no package separator

        handler.handle(mic, model);

        assertThat(handler.getWarnings(),
                Matchers.hasItem("[JustAClassName] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleInvalidFormatEndsWithDotProducesWarningAndNoImport() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("com.example."); // ends with dot

        handler.handle(mic, model);

        assertThat(handler.getWarnings(),
                Matchers.hasItem("[com.example.] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleValidClassNameAddsImport() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        String fqcn = "org.sample.project.MyClass";
        model.setClassName(fqcn);

        handler.handle(mic, model);

        // No warnings expected for a valid import
        assertTrue(handler.getWarnings().isEmpty());

        // Verify that the import map contains the correct stem -> fully qualified class name
        Map<String, String> importMap = mic.getImportMapCopy();
        assertEquals(1, importMap.size());
        assertEquals(fqcn, importMap.get("MyClass"));
    }

    @Test
    public void testHandleValidClassNameWithMultipleDots() throws Exception {
        Context ctx = new MinimalContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        String fqcn = "a.b.c.d.Everything";
        model.setClassName(fqcn);

        handler.handle(mic, model);

        assertTrue(handler.getWarnings().isEmpty());

        Map<String, String> importMap = mic.getImportMapCopy();
        assertEquals(1, importMap.size());
        assertEquals(fqcn, importMap.get("Everything"));
    }
}
