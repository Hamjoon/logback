package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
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

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link StatusManager}.  It simply
     *  records the {@link Status} objects that are added so that the
     *  {@link ImportModelHandler} can invoke {@code addWarn(...)} without
     *  throwing a {@code NullPointerException}.
     *  -------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The real interface contains many more methods; for the purpose of
        // these tests we provide no‑op implementations that satisfy the compiler.
        @Override public void add(Status status, int threshold) {}
        @Override public void addAll(List<Status> statusList) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, Level level) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addAll(Status... status) {}
        @Override public void addAll(StatusManager other) {}
        @Override public void addAll(Iterator<Status> iterator) {}
    }

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the methods
     *  required by {@link ModelInterpretationContext} are given meaningful
     *  behaviour; everything else returns a harmless default value.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }

        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}

        // Remaining methods from the interface are not needed for the tests.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** --------------------------------------------------------------------
     *  Verify that the static factory method creates an instance of the
     *  correct type.
     *  -------------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = ImportModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof ImportModelHandler);
    }

    /** --------------------------------------------------------------------
     *  Test the package‑private {@code extractStem} method with a variety of
     *  inputs, covering normal, edge and error cases.
     *  -------------------------------------------------------------------- */
    @Test
    public void testExtractStem() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());

        // normal case
        assertEquals("Foo", handler.extractStem("com.example.Foo"));

        // no dot at all
        assertNull(handler.extractStem("NoDot"));

        // dot at the end – illegal format
        assertNull(handler.extractStem("com.example."));

        // null input
        assertNull(handler.extractStem(null));

        // empty string
        assertNull(handler.extractStem(""));
    }

    /** --------------------------------------------------------------------
     *  When a well‑formed class name is supplied, the handler must add an
     *  import entry whose stem is the simple class name.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleValidImport() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel importModel = new ImportModel();
        importModel.setClassName("org.example.MyAppender");

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        // The stem should be "MyAppender" and the full class name should be stored.
        assertEquals("org.example.MyAppender", mic.getImport("MyAppender"));
        Map<String, String> importMap = mic.getImportMapCopy();
        assertTrue(importMap.containsKey("MyAppender"));
        assertEquals("org.example.MyAppender", importMap.get("MyAppender"));
    }

    /** --------------------------------------------------------------------
     *  A class name without a dot cannot be split into a stem; the handler
     *  must therefore ignore it (no import added).
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleClassNameWithoutDot() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel importModel = new ImportModel();
        importModel.setClassName("JustAName");   // no package separator

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        // No import should have been recorded.
        assertTrue(mic.getImportMapCopy().isEmpty());
        assertNull(mic.getImport("JustAName"));
    }

    /** --------------------------------------------------------------------
     *  An empty (null or blank) class name is illegal; the handler should
     *  skip adding any import.  The test only checks that the import map
     *  stays empty – the warning path is exercised without needing to
     *  inspect the actual warning message.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleEmptyClassName() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel importModel = new ImportModel();
        importModel.setClassName("");   // empty string

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue(mic.getImportMapCopy().isEmpty());
    }
}
