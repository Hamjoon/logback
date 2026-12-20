package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Simple stub implementation of {@link Context}.  Only the methods that
     *  are exercised by the code under test are given concrete behaviour;
     *  the rest return harmless defaults.
     *  -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  Very small {@link StatusManager} that only records the textual
     *  representation of the statuses that are added.
     *  -------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) {
            messages.add(status.toString());
        }

        // The remaining methods are not required for the tests – they are
        // implemented as no‑ops.
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return messages.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }

        List<String> getMessages() { return messages; }

        private static class SimpleStatus implements Status {
            private final String msg;
            SimpleStatus(String msg) { this.msg = msg; }
            SimpleStatus(String msg, Throwable t) { this.msg = msg + " (" + t + ")"; }
            @Override public String getMessage() { return msg; }
            @Override public Level getLevel() { return Level.INFO; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public String toString() { return msg; }
        }
    }

    /** --------------------------------------------------------------------
     *  Subclass of {@link ImportModelHandler} that records warnings emitted via
     *  {@code addWarn(String)}.  This avoids dealing with the internal
     *  {@link StatusManager} machinery while still exercising the same code path.
     *  -------------------------------------------------------------------- */
    private static class TestableImportModelHandler extends ImportModelHandler {
        private final List<String> warnings = new ArrayList<>();

        TestableImportModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg); // keep default behaviour (adds to StatusManager)
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    /** ---------------------------  makeInstance  --------------------------- */
    @Test
    public void testMakeInstanceReturnsImportModelHandler() {
        SimpleContext ctx = new SimpleContext();
        ImportModelHandler handler = (ImportModelHandler) ImportModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ImportModelHandler);
        // verify that the context passed to the constructor is stored
        assertSame(ctx, handler.getContext());
    }

    /** ------------------------  getSupportedModelClass  ------------------- */
    @Test
    public void testGetSupportedModelClass() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    /** ----------------------------  extractStem  -------------------------- */
    @Test
    public void testExtractStemValid() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());

        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
        assertEquals("C", handler.extractStem("a.b.c.C"));
        // multiple dots, only the part after the last dot matters
        assertEquals("Last", handler.extractStem("org.foo.bar.Last"));
    }

    @Test
    public void testExtractStemNoDotReturnsNull() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem("SimpleClass"));
    }

    @Test
    public void testExtractStemEndsWithDotReturnsNull() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStemNullReturnsNull() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull(handler.extractStem(null));
    }

    /** -------------------------------  handle  ---------------------------- */

    @Test
    public void testHandleValidClassNameAddsImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("org.sample.TestClass");

        handler.handle(mic, model);

        // No warnings should have been recorded
        assertTrue(handler.getWarnings().isEmpty());

        // The import map should contain the stem -> fully qualified class name
        assertEquals("org.sample.TestClass", mic.getImport("TestClass"));
    }

    @Test
    public void testHandleEmptyClassNameEmitsWarningAndDoesNotImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("   "); // spaces only -> treated as empty

        handler.handle(mic, model);

        // Verify warning
        assertThat(handler.getWarnings(), hasItem("Empty className not allowed"));
        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleNullClassNameEmitsWarningAndDoesNotImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName(null); // explicit null

        handler.handle(mic, model);

        assertThat(handler.getWarnings(), hasItem("Empty className not allowed"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleIncorrectFormatEmitsWarningAndDoesNotImport() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableImportModelHandler handler = new TestableImportModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("JustAClassNameWithoutDot");

        handler.handle(mic, model);

        assertThat(handler.getWarnings(),
                hasItem("[JustAClassNameWithoutDot] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }
}
