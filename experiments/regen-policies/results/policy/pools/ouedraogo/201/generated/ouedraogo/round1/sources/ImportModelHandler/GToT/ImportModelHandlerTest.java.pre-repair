package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportModelHandler}.
 *
 * The suite covers:
 *   1. Public API extraction.
 *   2. Basic functional tests for each public method.
 *   3. Edge‑case / exception scenarios (nulls, empty strings, malformed class names, etc.).
 *   4. Verification that the handler correctly registers imports in the {@link ModelInterpretationContext}.
 *
 * No external mocking frameworks are used – a minimal concrete {@link Context}
 * implementation ( {@code SimpleContext} ) is provided inside the test file.
 */
public class ImportModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper – a very small concrete Context implementation.
     * ------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        // Simple in‑memory stores – sufficient for the tests.
        private final Map<String, Object> objectMap = new java.util.HashMap<>();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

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

        // PropertyContainer default methods (no extra behaviour needed)
        @Override public Object getObject(String key, Object defaultValue) { return null; }
    }

    /* -------------------------------------------------------------
     *  1. Public API extraction (for documentation purposes)
     * ------------------------------------------------------------- */
    // Constructor:            ImportModelHandler(Context context)
    // Static factory:        public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // getSupportedModelClass:protected Class<ImportModel> getSupportedModelClass()
    // handle:                 public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
    // extractStem (package‑private): String extractStem(String className)

    /* -------------------------------------------------------------
     *  2. Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNotNull("Handler should be instantiated", handler);
    }

    @Test
    public void testMakeInstanceReturnsImportModelHandler() {
        ModelHandlerBase base = ImportModelHandler.makeInstance(new SimpleContext(), null);
        assertTrue("Factory should return ImportModelHandler", base instanceof ImportModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals("Supported model class must be ImportModel",
                ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testExtractStemNormalCase() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertEquals("Foo", handler.extractStem("com.example.Foo"));
    }

    @Test
    public void testExtractStemNoDotReturnsNull() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("Class name without a dot should yield null stem", handler.extractStem("Foo"));
    }

    @Test
    public void testExtractStemEndsWithDotReturnsNull() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("Trailing dot should yield null stem", handler.extractStem("com.example."));
    }

    @Test
    public void testExtractStemNullInput() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        assertNull("Null input must return null", handler.extractStem(null));
    }

    @Test
    public void testHandleValidImportIsRegistered() throws ModelHandlerException {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName("java.util.List");

        ImportModelHandler handler = new ImportModelHandler(ctx);

        // Act
        handler.handle(mic, importModel);

        // Assert
        Map<String, String> imports = mic.getImportMapCopy();
        assertEquals("Exactly one import should be registered", 1, imports.size());
        assertEquals("Stem should be 'List'", "java.util.List", imports.get("List"));
    }

    @Test
    public void testHandleEmptyClassNameProducesNoImport() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName(""); // empty string

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue("Import map must stay empty for empty className", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleClassNameAllSpacesProducesNoImport() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName("   "); // only spaces

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue("Import map must stay empty for whitespace‑only className", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleNullClassNameProducesNoImport() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName(null); // null

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue("Import map must stay empty for null className", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleMalformedClassNameProducesNoImport() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName("MalformedClassName"); // no dot

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue("Import map must stay empty for malformed className", mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleClassNameEndingWithDotProducesNoImport() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ImportModel importModel = new ImportModel();
        importModel.setClassName("com.example."); // ends with dot

        ImportModelHandler handler = new ImportModelHandler(ctx);
        handler.handle(mic, importModel);

        assertTrue("Import map must stay empty for className ending with dot", mic.getImportMapCopy().isEmpty());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case tests for extractStem (additional sanity checks)
     * ------------------------------------------------------------- */

    @Test
    public void testExtractStemWithInnerClass() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        // Using $ to denote an inner class – method treats it as part of the stem.
        assertEquals("Outer$Inner", handler.extractStem("com.example.Outer$Inner"));
    }

    @Test
    public void testExtractStemWithMultipleDots() {
        ImportModelHandler handler = new ImportModelHandler(new SimpleContext());
        // Should return the part after the last dot only.
        assertEquals("Baz", handler.extractStem("a.b.c.Baz"));
    }
}
