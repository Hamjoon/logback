package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /** A very small stub implementation of {@link Status} that only stores a message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        // The remaining methods of the Status interface are not needed for the tests.
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0L; }
        @Override public String getOrigin() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addAll(List<Status> statusList) {}
        @Override public void remove(Status status) {}
        @Override public void clear() {}
        @Override public int size() { return 0; }
        @Override public boolean contains(Status status) { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void add(Status status, int level) {}
        @Override public void addInfo(String msg, int level) {}
        @Override public void addWarn(String msg, int level) {}
        @Override public void addError(String msg, int level) {}
        @Override public void addInfo(String msg, Throwable ex, int level) {}
        @Override public void addWarn(String msg, Throwable ex, int level) {}
        @Override public void addError(String msg, Throwable ex, int level) {}
        @Override public void setOrigin(Object origin) {}
        @Override public Object getOriginObject() { return null; }
        @Override public void setOrigin(Object origin) {}
        @Override public void setOrigin(String origin) {}
        @Override public String toString() { return message; }
    }

    /** Simple {@link StatusManager} that records all added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        List<Status> getStatuses() {
            return statuses;
        }

        // The remaining methods are not required for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addAll(List<Status> statusList) { statuses.addAll(statusList); }
        @Override public void remove(Status status) { statuses.remove(status); }
        @Override public void clear() { statuses.clear(); }
        @Override public int size() { return statuses.size(); }
        @Override public boolean contains(Status status) { return statuses.contains(status); }
    }

    /** Minimal stub implementation of {@link Context}. Only the methods required by the tests are functional. */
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
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private ImportModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new ImportModelHandler(context);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        ModelHandlerBase instance = ImportModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof ImportModelHandler);
    }

    @Test
    public void testExtractStem_nullInput() {
        assertNull(handler.extractStem(null));
    }

    @Test
    public void testExtractStem_noDot() {
        assertNull(handler.extractStem("NoDotClassName"));
    }

    @Test
    public void testExtractStem_endsWithDot() {
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStem_regularClassName() {
        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
    }

    @Test
    public void testHandle_nullClassName() throws Exception {
        ImportModel model = new ImportModel();
        model.setClassName(null);
        handler.handle(mic, model);

        // No import should be added
        assertTrue(mic.getImportMapCopy().isEmpty());

        // A warning should have been recorded
        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("Empty className not allowed")));
    }

    @Test
    public void testHandle_emptyClassName() throws Exception {
        ImportModel model = new ImportModel();
        model.setClassName("");
        handler.handle(mic, model);

        assertTrue(mic.getImportMapCopy().isEmpty());

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("Empty className not allowed")));
    }

    @Test
    public void testHandle_allSpacesClassName() throws Exception {
        ImportModel model = new ImportModel();
        model.setClassName("   ");
        handler.handle(mic, model);

        assertTrue(mic.getImportMapCopy().isEmpty());

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("Empty className not allowed")));
    }

    @Test
    public void testHandle_invalidFormat_noDot() throws Exception {
        ImportModel model = new ImportModel();
        model.setClassName("InvalidClassName"); // No dot
        handler.handle(mic, model);

        assertTrue(mic.getImportMapCopy().isEmpty());

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("could not be imported due to incorrect format")));
    }

    @Test
    public void testHandle_validClassName() throws Exception {
        ImportModel model = new ImportModel();
        String fqcn = "org.example.project.Service";
        model.setClassName(fqcn);

        handler.handle(mic, model);

        Map<String, String> imports = mic.getImportMapCopy();
        assertEquals(1, imports.size());
        assertEquals(fqcn, imports.get("Service"));
    }

    @Test
    public void testHandle_classNameEndsWithDot() throws Exception {
        ImportModel model = new ImportModel();
        model.setClassName("org.example.");
        handler.handle(mic, model);

        assertTrue(mic.getImportMapCopy().isEmpty());

        List<Status> warnings = ((SimpleStatusManager) context.getStatusManager()).getStatuses();
        assertTrue(warnings.stream().anyMatch(s -> s.getMessage().contains("could not be imported due to incorrect format")));
    }
}
