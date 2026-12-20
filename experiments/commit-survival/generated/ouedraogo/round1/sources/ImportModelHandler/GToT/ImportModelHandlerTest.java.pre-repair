package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the tests.
     * All methods return simple in‑memory structures or {@code null} where the
     * behaviour of {@link ImportModelHandler} does not depend on them.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            // Returning {@code null} is acceptable because {@link ContextAwareBase}
            // checks the reference before using it.
            return null;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper method that creates a fresh {@link ImportModelHandler} together
     * with a fresh {@link ModelInterpretationContext}.
     */
    private static class TestSetup {
        final SimpleContext context = new SimpleContext();
        final ImportModelHandler handler = new ImportModelHandler(context);
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor & factory methods                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        SimpleContext ctx = new SimpleContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNotNull("Handler should be instantiated", handler);
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase instance = ImportModelHandler.makeInstance(ctx, null);
        assertTrue("Factory should return ImportModelHandler",
                instance instanceof ImportModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        TestSetup ts = new TestSetup();
        assertEquals("Supported model class must be ImportModel.class",
                ImportModel.class, ts.handler.getSupportedModelClass());
    }

    /* --------------------------------------------------------------------- */
    /*  extractStem() – normal and edge cases                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testExtractStemNormal() {
        TestSetup ts = new TestSetup();
        assertEquals("List", ts.handler.extractStem("java.util.List"));
    }

    @Test
    public void testExtractStemNoDot() {
        TestSetup ts = new TestSetup();
        assertNull("Class name without a dot should yield null", ts.handler.extractStem("List"));
    }

    @Test
    public void testExtractStemTrailingDot() {
        TestSetup ts = new TestSetup();
        assertNull("Trailing dot should yield null", ts.handler.extractStem("java.util."));
    }

    @Test
    public void testExtractStemNullInput() {
        TestSetup ts = new TestSetup();
        assertNull("Null input must return null", ts.handler.extractStem(null));
    }

    @Test
    public void testExtractStemMultipleDots() {
        TestSetup ts = new TestSetup();
        assertEquals("Inner$Class", ts.handler.extractStem("com.example.Outer.Inner$Class"));
    }

    /* --------------------------------------------------------------------- */
    /*  handle() – happy path                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleValidImportAddsToContext() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        ImportModel model = new ImportModel();
        model.setClassName("java.util.List");

        ts.handler.handle(ts.mic, model);

        // The stem is the simple class name after the last dot.
        assertEquals("Import map must contain the supplied class",
                "java.util.List", ts.mic.getImport("List"));
    }

    /* --------------------------------------------------------------------- */
    /*  handle() – edge cases (empty or malformed class names)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleEmptyClassNameDoesNotAddImport() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        ImportModel model = new ImportModel();
        model.setClassName(""); // empty string

        ts.handler.handle(ts.mic, model);

        assertTrue("Import map must stay empty for empty class name",
                ts.mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleNullClassNameDoesNotAddImport() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        ImportModel model = new ImportModel();
        model.setClassName(null); // null class name

        ts.handler.handle(ts.mic, model);

        assertTrue("Import map must stay empty for null class name",
                ts.mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleMalformedClassNameDoesNotAddImport() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        ImportModel model = new ImportModel();
        model.setClassName("JustAClassNameWithoutDot");

        ts.handler.handle(ts.mic, model);

        assertTrue("Import map must stay empty for malformed class name",
                ts.mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleClassNameEndsWithDotDoesNotAddImport() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        ImportModel model = new ImportModel();
        model.setClassName("org.example."); // ends with dot

        ts.handler.handle(ts.mic, model);

        assertTrue("Import map must stay empty when class name ends with a dot",
                ts.mic.getImportMapCopy().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleDoesNotThrowWhenImportAlreadyExists() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        // First import
        ImportModel first = new ImportModel();
        first.setClassName("java.util.List");
        ts.handler.handle(ts.mic, first);

        // Second import with the same stem but different fully qualified name
        ImportModel second = new ImportModel();
        second.setClassName("java.awt.List");
        ts.handler.handle(ts.mic, second);

        // The second import should overwrite the first one (the contract of
        // ModelInterpretationContext.addImport is to replace existing entries).
        assertEquals("java.awt.List", ts.mic.getImport("List"));
    }
}
