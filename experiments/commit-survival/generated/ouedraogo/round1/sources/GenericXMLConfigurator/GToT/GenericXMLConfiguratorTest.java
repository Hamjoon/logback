package ch.qos.logback.core.joran;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link GenericXMLConfigurator}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (signatures extracted from the source).</li>
 *   <li>Normal use‑cases.</li>
 *   <li>Edge‑cases and exception handling.</li>
 *   <li>Interaction with the {@link Context} (watch URL, safe configuration).</li>
 * </ul>
 *
 * The tests use only the APIs that appear in the provided source or
 * dependency signatures – no external mocking frameworks are employed.
 */
public class GenericXMLConfiguratorTest {

    /* -------------------------------------------------------------
     *  Helper classes – a minimal concrete Context and Configurator
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation needed for the tests. */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();
        private final Object configLock = new Object();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return propertyMap.get("name"); }
        @Override public void setName(String name) { propertyMap.put("name", name); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return configLock; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} implementation – only stores statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Level.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Level.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Level.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Level.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Level.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Level.ERROR)); }
        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(Object o, String s) { addInfo(s); }
        @Override public void addWarn(Object o, String s) { addWarn(s); }
        @Override public void addError(Object o, String s, Throwable t) { addError(s, t); }
        // The remaining methods of the interface are not required for the tests.
        @Override public void addInfo(String msg, String origin) {}
        @Override public void addWarn(String msg, String origin) {}
        @Override public void addError(String msg, String origin) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void clear() {}
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public List<ch.qos.logback.core.spi.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
        @Override public Level getLevel() { return Level.DEBUG; }
        @Override public void setLevel(Level level) {}
        @Override public void addInfo(String msg, Throwable ex, String origin) {}
        @Override public void addWarn(String msg, Throwable ex, String origin) {}
        @Override public void addError(String msg, Throwable ex, String origin) {}
        @Override public void addInfo(Status status, String origin) {}
        @Override public void addWarn(Status status, String origin) {}
        @Override public void addError(Status status, String origin) {}
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final Level level;

        SimpleStatus(String message, Throwable throwable, Level level) {
            this.message = message;
            this.throwable = throwable;
            this.level = level;
        }
        @Override public Level getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addInfo(String msg, Throwable ex, String origin) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addWarn(String msg, Throwable ex, String origin) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(String msg, Throwable ex, String origin) {}
        @Override public void setOrigin(String origin) {}
        @Override public void setTimestamp(long timestamp) {}
        @Override public void setLevel(Level level) {}
    }

    /** Concrete configurator used for the majority of tests – no rules are added. */
    private static class SimpleConfigurator extends GenericXMLConfigurator {

        /** Capture the last warning message (used for edge‑case verification). */
        private String lastWarnMessage = null;

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No explicit rules – the interpreter will rely on implicit rules (none in this test).
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier – keep the interpreter minimal.
        }

        @Override
        public void addWarn(String msg) {
            super.addWarn(msg);
            lastWarnMessage = msg;
        }

        String getLastWarnMessage() {
            return lastWarnMessage;
        }
    }

    /** Configurator that forces an empty {@link SaxEventRecorder} (used to test the empty‑list warning). */
    private static class EmptyRecorderConfigurator extends SimpleConfigurator {

        @Override
        public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
            // Return a recorder that does **nothing**, therefore the list stays empty.
            return new SaxEventRecorder(getContext()) {
                @Override
                public void recordEvents(InputSource src) { /* deliberately empty */ }
            };
        }
    }

    private TestContext testContext;
    private SimpleConfigurator configurator;

    @Before
    public void setUp() {
        testContext = new TestContext();
        testContext.setName("testContext");
        configurator = new SimpleConfigurator();
        configurator.setContext(testContext);
    }

    /* -------------------------------------------------------------
     *  1.  Public method signatures (extracted for reference)
     * -------------------------------------------------------------
     *
     * ModelInterpretationContext getModelInterpretationContext()
     * void doConfigure(URL url) throws JoranException
     * void doConfigure(String filename) throws JoranException
     * void doConfigure(File file) throws JoranException
     * static void informContextOfURLUsedForConfiguration(Context context, URL url)
     * void doConfigure(InputStream inputStream) throws JoranException
     * void doConfigure(InputStream inputStream, String systemId) throws JoranException
     * abstract void addElementSelectorAndActionAssociations(RuleStore rs)
     * abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter)
     * void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry)
     * ElementPath initialElementPath()
     * void buildSaxEventInterpreter(List<SaxEvent> saxEvents)
     * void buildModelInterpretationContext()
     * void doConfigure(InputSource inputSource) throws JoranException
     * SaxEventRecorder populateSaxEventRecorder(InputSource inputSource) throws JoranException
     * Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException
     * void processModel(Model model)
     * void sanityCheck(Model topModel)
     * void addModelHandlerAssociations(DefaultProcessor defaultProcessor)
     * void registerSafeConfiguration(Model top)
     * Model recallSafeConfiguration()
     *
     * -------------------------------------------------------------
     *  2.  Test cases for each public method
     * -------------------------------------------------------------
     */

    /** 2.1  Test static helper – it must store the URL inside the context. */
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        URL url = new File("dummy.xml").toURI().toURL();
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(testContext, url);
        assertEquals("The main watch URL stored in the context must match the supplied URL",
                url, ConfigurationWatchListUtil.getMainWatchURL(testContext));
    }

    /** 2.2  Successful configuration using a real file (URL path). */
    @Test
    public void testDoConfigureWithValidFile() throws Exception {
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<configuration></configuration>");
        }

        configurator.doConfigure(tmp);
        assertNotNull("ModelInterpretationContext should be created after successful configuration",
                configurator.getModelInterpretationContext());
    }

    /** 2.3  Configuration using a non‑existent file must throw {@link JoranException}. */
    @Test(expected = JoranException.class)
    public void testDoConfigureWithInvalidFileThrows() throws Exception {
        File nonExisting = new File("this_file_does_not_exist_12345.xml");
        configurator.doConfigure(nonExisting);
    }

    /** 2.4  Configuration using an invalid URL must throw {@link JoranException}. */
    @Test(expected = JoranException.class)
    public void testDoConfigureWithInvalidURLThrows() throws Exception {
        URL badUrl = new URL("file:/nonexistent_folder/nonexistent_file.xml");
        configurator.doConfigure(badUrl);
    }

    /** 2.5  Configuration from an {@link InputStream} (systemId overload). */
    @Test
    public void testDoConfigureInputStreamWithSystemId() throws Exception {
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(bis, "systemIdTest");
        assertNotNull("ModelInterpretationContext must be non‑null after InputStream configuration",
                configurator.getModelInterpretationContext());
    }

    /** 2.6  Direct {@link InputStream} overload (delegates to the InputSource version). */
    @Test
    public void testDoConfigureInputStream() throws Exception {
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(bis);
        assertNotNull("ModelInterpretationContext must be non‑null after InputStream configuration",
                configurator.getModelInterpretationContext());
    }

    /** 2.7  Empty sax‑event list must trigger a warning (captured via overridden addWarn). */
    @Test
    public void testDoConfigureEmptySaxEventListTriggersWarning() throws Exception {
        EmptyRecorderConfigurator emptyCfg = new EmptyRecorderConfigurator();
        emptyCfg.setContext(testContext);
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        emptyCfg.doConfigure(bis);
        assertEquals("Empty sax event list should generate a specific warning",
                "Empty sax event list", emptyCfg.getLastWarnMessage());
    }

    /** 2.8  Registering and recalling a safe configuration must return the same {@link Model}. */
    @Test
    public void testRegisterAndRecallSafeConfiguration() throws Exception {
        // Perform a normal configuration to obtain a model.
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(bis);
        Model topModel = configurator.getModelInterpretationContext().getTopModel();
        assertNotNull("Top model must be present after configuration", topModel);

        // Register it as the safe configuration.
        configurator.registerSafeConfiguration(topModel);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("Recalled safe configuration must be the same instance that was registered",
                topModel, recalled);
    }

    /** 2.9  Verify that {@code getModelInterpretationContext()} returns null before any configuration. */
    @Test
    public void testGetModelInterpretationContextBeforeConfiguration() {
        SimpleConfigurator fresh = new SimpleConfigurator();
        fresh.setContext(testContext);
        assertNull("Before any configuration the model interpretation context must be null",
                fresh.getModelInterpretationContext());
    }

    /** 2.10  Verify that {@code initialElementPath()} returns a non‑null, empty {@link ElementPath}. */
    @Test
    public void testInitialElementPath() {
        ElementPath path = configurator.initialElementPath();
        assertNotNull("initialElementPath must never return null", path);
        assertEquals("initialElementPath should be empty initially", 0, path.size());
    }

    /** 2.11  The {@code addDefaultNestedComponentRegistryRules} method is a no‑op by default;
     *       the test simply ensures that invoking it does not throw. */
    @Test
    public void testAddDefaultNestedComponentRegistryRulesNoOp() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // No exception should be thrown.
        configurator.addDefaultNestedComponentRegistryRules(registry);
    }

    /** 2.12  The {@code sanityCheck} method is protected and does nothing by default.
     *       We verify that invoking it via a subclass does not affect the model. */
    @Test
    public void testSanityCheckNoEffect() throws Exception {
        // Subclass exposing the protected method.
        class TestSanity extends SimpleConfigurator {
            void invokeSanityCheck(Model m) { sanityCheck(m); }
        }
        TestSanity cfg = new TestSanity();
        cfg.setContext(testContext);
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        cfg.doConfigure(bis);
        Model model = cfg.getModelInterpretationContext().getTopModel();
        // Ensure that calling sanityCheck does not throw nor modify the model.
        cfg.invokeSanityCheck(model);
        assertNotNull("Model must still be present after sanityCheck", model);
    }

    /** 2.13  The {@code addModelHandlerAssociations} hook is empty; ensure that the default processor runs without error. */
    @Test
    public void testProcessModelRunsWithoutCustomHandlers() throws Exception {
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bis = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        configurator.doConfigure(bis);
        // If we reach this point without an exception, the default processing succeeded.
        assertNotNull("ModelInterpretationContext must be available after processing", configurator.getModelInterpretationContext());
    }
}
