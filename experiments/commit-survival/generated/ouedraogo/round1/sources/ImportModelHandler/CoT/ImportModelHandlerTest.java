package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ImportModelHandlerTest {

    /*** Minimal stub implementation of the Context interface – only the methods that are
     *   touched by the code under test are given a harmless implementation. ***/
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /*** Very small StatusManager implementation that simply records the last status message. ***/
    private static class SimpleStatusManager implements StatusManager {

        private String lastMessage;

        @Override
        public void add(Status status) {
            this.lastMessage = status.getMessage();
        }

        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }

        // The remaining methods are not needed for the current tests.
        @Override public int getCount() { return 0; }
        @Override public int getCountForLevel(int level) { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void reset() {}
        @Override public boolean contains(Status status) { return false; }

        String getLastMessage() {
            return lastMessage;
        }
    }

    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;

        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }
        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimeStamp() { return 0L; }
        @Override public ch.qos.logback.core.spi.ContextAware getOrigin() { return null; }
        @Override public String getThreadName() { return null; }
    }

    /*** Helper to create a fresh handler together with a fresh MIC for each test. ***/
    private static class TestFixture {
        final SimpleContext context = new SimpleContext();
        final ModelInterpretationContext mic = new ModelInterpretationContext(context);
        final ImportModelHandler handler = new ImportModelHandler(context);
    }

    /* --------------------------------------------------------------
     *  LISTING OF PUBLIC (AND PACKAGE‑PRIVATE) METHODS
     * --------------------------------------------------------------
     *
     * 1. public ImportModelHandler(Context context)
     * 2. public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     * 3. public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     * 4. String extractStem(String className)          // package‑private (accessible from same package)
     */

    /* --------------------------------------------------------------
     *  BASIC TESTS FOR EACH METHOD
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        SimpleContext ctx = new SimpleContext();
        ImportModelHandler handler = new ImportModelHandler(ctx);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsImportModelHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase mhb = ImportModelHandler.makeInstance(ctx, null);
        assertTrue(mhb instanceof ImportModelHandler);
    }

    @Test
    public void testExtractStemNormal() {
        TestFixture f = new TestFixture();
        String stem = f.handler.extractStem("com.example.FooBar");
        assertEquals("FooBar", stem);
    }

    @Test
    public void testExtractStemNull() {
        TestFixture f = new TestFixture();
        assertNull(f.handler.extractStem(null));
    }

    @Test
    public void testExtractStemNoDot() {
        TestFixture f = new TestFixture();
        assertNull(f.handler.extractStem("NoDotClass"));
    }

    @Test
    public void testExtractStemTrailingDot() {
        TestFixture f = new TestFixture();
        assertNull(f.handler.extractStem("org.sample."));
    }

    /* --------------------------------------------------------------
     *  EDGE‑CASE AND EXCEPTION TESTS FOR handle(...)
     * -------------------------------------------------------------- */

    @Test
    public void testHandleWithValidClassNameAddsImport() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel();
        model.setClassName("com.mycompany.project.MyClass");

        f.handler.handle(f.mic, model);

        Map<String, String> imports = f.mic.getImportMapCopy();
        assertEquals(1, imports.size());
        assertEquals("com.mycompany.project.MyClass", imports.get("MyClass"));
    }

    @Test
    public void testHandleWithNullClassNameDoesNotAddImport() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel(); // className defaults to null

        f.handler.handle(f.mic, model);

        assertTrue(f.mic.getImportMapCopy().isEmpty());
        // Verify a warning was issued via the StatusManager
        SimpleStatusManager sm = (SimpleStatusManager) f.context.getStatusManager();
        assertNotNull(sm.getLastMessage());
        assertTrue(sm.getLastMessage().contains("Empty className"));
    }

    @Test
    public void testHandleWithEmptyClassNameDoesNotAddImport() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel();
        model.setClassName("");

        f.handler.handle(f.mic, model);

        assertTrue(f.mic.getImportMapCopy().isEmpty());
        SimpleStatusManager sm = (SimpleStatusManager) f.context.getStatusManager();
        assertNotNull(sm.getLastMessage());
        assertTrue(sm.getLastMessage().contains("Empty className"));
    }

    @Test
    public void testHandleWithNoDotClassNameDoesNotAddImport() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel();
        model.setClassName("JustAClassName");

        f.handler.handle(f.mic, model);

        assertTrue(f.mic.getImportMapCopy().isEmpty());
        SimpleStatusManager sm = (SimpleStatusManager) f.context.getStatusManager();
        assertNotNull(sm.getLastMessage());
        assertTrue(sm.getLastMessage().contains("could not be imported"));
    }

    @Test
    public void testHandleWithTrailingDotClassNameDoesNotAddImport() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel();
        model.setClassName("org.example.");

        f.handler.handle(f.mic, model);

        assertTrue(f.mic.getImportMapCopy().isEmpty());
        SimpleStatusManager sm = (SimpleStatusManager) f.context.getStatusManager();
        assertNotNull(sm.getLastMessage());
        assertTrue(sm.getLastMessage().contains("could not be imported"));
    }

    /* --------------------------------------------------------------
     *  ADDITIONAL TEST: ensure that handle does not throw for null ModelInterpretationContext
     * -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testHandleWithNullInterpretationContextThrowsNPE() throws Exception {
        TestFixture f = new TestFixture();
        ImportModel model = new ImportModel();
        model.setClassName("com.foo.Bar");
        // Passing null for the MIC should lead to a NPE when the handler tries to call addImport
        f.handler.handle(null, model);
    }
}
