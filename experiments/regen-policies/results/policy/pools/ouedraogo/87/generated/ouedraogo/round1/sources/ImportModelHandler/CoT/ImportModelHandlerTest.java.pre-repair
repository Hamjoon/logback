package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes – minimal concrete implementations of the Logback
     *  interfaces that are required for the tests.  They deliberately do
     *  **nothing** except satisfy the compiler and avoid NPEs inside the
     *  inherited ContextAwareBase behaviour (e.g. addWarn/addInfo).
     *  ----------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int i) { /* no‑op */ }
        @Override public void addInfo(Status status) { /* no‑op */ }
        @Override public void addWarn(Status status) { /* no‑op */ }
        @Override public void addError(Status status) { /* no‑op */ }
        @Override public void addAll(StatusManager sm) { /* no‑op */ }
        @Override public boolean contains(Status s) { return false; }
        @Override public int getCount() { return 0; }
        @Override public int getCountForLevel(int level) { return 0; }
        @Override public Status getHighestLevelStatus() { return null; }
        @Override public boolean isReset() { return false; }
        @Override public void reset() { /* no‑op */ }
        @Override public void clear() { /* no‑op */ }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  1.  Public method list (for documentation purposes only)
     *  ----------------------------------------------------------------- */
    // Constructor:  public ImportModelHandler(Context context)
    // Static factory: public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // Public handle method: public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
    // Package‑private helper: String extractStem(String className)

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsImportModelHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = ImportModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an ImportModelHandler", mh instanceof ImportModelHandler);
    }

    @Test
    public void testHandleAddsImportWhenClassNameIsValid() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("java.util.ArrayList");   // valid fully‑qualified name

        handler.handle(mic, model);

        // The stem should be "ArrayList"
        assertEquals("ArrayList", mic.getImport("ArrayList"));
        // The import map should contain exactly one entry
        assertEquals(1, mic.getImportMapCopy().size());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case / exceptional scenarios for `handle`
     *  ----------------------------------------------------------------- */

    @Test
    public void testHandleWithNullClassNameProducesNoImport() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);

        ImportModel model = new ImportModel();
        model.setClassName(null);   // null class name

        handler.handle(mic, model);

        // No import should be recorded
        assertTrue("Import map must be empty when className is null", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleWithEmptyClassNameProducesNoImport() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("   ");   // all‑spaces (treated as empty)

        handler.handle(mic, model);

        assertTrue("Import map must be empty for an all‑spaces className", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleWithClassNameWithoutDotProducesWarningAndNoImport() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);

        ImportModel model = new ImportModel();
        model.setClassName("NoDotClass");   // no '.' character

        handler.handle(mic, model);

        // No import should be added because the format is incorrect
        assertTrue("Import map must be empty for className without dot", mic.getImportMapCopy().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  4.  Tests for the package‑private `extractStem` helper
     *  ----------------------------------------------------------------- */

    @Test
    public void testExtractStemReturnsNullForNullInput() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("extractStem(null) should return null", handler.extractStem(null));
    }

    @Test
    public void testExtractStemReturnsNullWhenNoDotPresent() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("extractStem(\"NoDot\") should return null", handler.extractStem("NoDot"));
    }

    @Test
    public void testExtractStemReturnsNullWhenDotIsLastCharacter() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("extractStem(\"com.example.\") should return null", handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStemReturnsCorrectStemForSimpleQualifiedName() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals("ArrayList", handler.extractStem("java.util.ArrayList"));
    }

    @Test
    public void testExtractStemHandlesMultipleDots() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals("Inner", handler.extractStem("org.example.Outer.Inner"));
    }

    @Test
    public void testExtractStemHandlesLeadingDot() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        // Leading dot means empty package part before the dot; stem is after the dot
        assertEquals("Hidden", handler.extractStem(".Hidden"));
    }

    /** --------------------------------------------------------------------
     *  5.  Verify that `handle` does not throw for valid input
     *  ----------------------------------------------------------------- */

    @Test
    public void testHandleDoesNotThrowForValidModel() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModelHandler handler = new ImportModelHandler(ctx);
        ImportModel model = new ImportModel();
        model.setClassName("java.lang.String");

        try {
            handler.handle(mic, model);
        } catch (ModelHandlerException e) {
            fail("handle should not throw ModelHandlerException for a valid class name");
        }
    }
}
