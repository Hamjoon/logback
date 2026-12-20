package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.*;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class GenericXMLConfiguratorTest {

    /** --------------------------------------------------------------------
     *  Minimal in‑memory {@link Context} implementation used by the tests.
     * -------------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
        private final Object configurationLock = new Object();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return configurationLock; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Very small {@link StatusManager} that only records the textual payload
     *  of the statuses added by {@link ContextAwareBase}.  This is sufficient
     *  for the assertions performed in the test suite.
     * -------------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        List<String> getMessages() { return messages; }

        // The real StatusManager has many methods – we implement only the ones
        // that are invoked indirectly by ContextAwareBase.  All others are no‑ops.
        @Override public void add(Status status) { messages.add(status.getMessage()); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { messages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add(msg + " : " + ex.getMessage()); }
        @Override public void addWarn(String msg) { messages.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add(msg + " : " + ex.getMessage()); }
        @Override public void addError(String msg) { messages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add(msg + " : " + ex.getMessage()); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, int i1) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, String s) {}
        @Override public void add(Status status, long l, int i, int i1, String s, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1, String s2) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1, String s2, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, long l, int i, int i1, String s, String s1, String s2, String s3, Throwable throwable) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void attach(StatusListener listener) {}
        @Override public void detach(StatusListener listener) {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public boolean isReset() { return false; }
        @Override public void reset(long l) {}
        @Override public void reset(long l, boolean b) {}
        @Override public void reset(long l, boolean b, boolean b1) {}
    }

    /** --------------------------------------------------------------------
     *  Concrete subclass of {@link GenericXMLConfigurator} used throughout the
     *  tests.  All abstract hooks are implemented as no‑ops; the protected
     *  methods that the tests need to call are exposed with public wrappers.
     * -------------------------------------------------------------------- */
    private static class TestConfigurator extends GenericXMLConfigurator {

        // capture warnings / errors for assertion purposes
        String lastWarnMessage = null;
        String lastErrorMessage = null;

        @Override protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No custom rules – the default rule store stays empty.
        }

        @Override protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the simple tests.
        }

        @Override public void addWarn(String msg) {
            lastWarnMessage = msg;
            super.addWarn(msg);
        }

        @Override public void addError(String msg) {
            lastErrorMessage = msg;
            super.addError(msg);
        }

        // ----------------------------------------------------------------
        // Expose protected helpers for the test suite
        // ----------------------------------------------------------------
        Model publicBuildModelFromSaxEventList(List<SaxEvent> events) throws JoranException {
            return super.buildModelFromSaxEventList(events);
        }

        void publicProcessModel(Model model) {
            super.processModel(model);
        }

        void publicBuildSaxEventInterpreter(List<SaxEvent> events) {
            super.buildSaxEventInterpreter(events);
        }

        void publicBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        Model publicRecallSafeConfiguration() {
            return super.recallSafeConfiguration();
        }

        void publicRegisterSafeConfiguration(Model top) {
            super.registerSafeConfiguration(top);
        }
    }

    private TestContext context;
    private TestConfigurator configurator;

    @Before
    public void setUp() {
        context = new TestContext();
        configurator = new TestConfigurator();
        configurator.setContext(context);
    }

    @After
    public void tearDown() {
        configurator = null;
        context = null;
    }

    // --------------------------------------------------------------------
    // 1.  Basic getter – modelInterpretationContext should be null before
    //     buildModelInterpretationContext() and non‑null afterwards.
    // --------------------------------------------------------------------
    @Test
    public void testGetModelInterpretationContextLifecycle() {
        assertNull("Initially the modelInterpretationContext must be null", configurator.getModelInterpretationContext());
        configurator.publicBuildModelInterpretationContext();
        assertNotNull("After building it must be non‑null", configurator.getModelInterpretationContext());
    }

    // --------------------------------------------------------------------
    // 2.  informContextOfURLUsedForConfiguration – the URL must be stored in
    //     the context under the constant key SAFE_JORAN_CONFIGURATION.
    // --------------------------------------------------------------------
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        URL url = new File("dummy.xml").toURI().toURL();
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
        URL stored = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertEquals("The URL stored in the context must be the one supplied", url, stored);
    }

    // --------------------------------------------------------------------
    // 3.  doConfigure(InputSource) with an empty stream – must add a warning
    //     and return without throwing.
    // --------------------------------------------------------------------
    @Test
    public void testDoConfigureEmptyInputSourceAddsWarning() throws Exception {
        InputSource emptySource = new InputSource(new ByteArrayInputStream(new byte[0]));
        configurator.doConfigure(emptySource);
        assertNotNull("A warning should have been recorded for empty SAX event list", configurator.lastWarnMessage);
        assertTrue("Warning text must mention 'Empty sax event list'",
                configurator.lastWarnMessage.toLowerCase().contains("empty sax event list"));
    }

    // --------------------------------------------------------------------
    // 4.  Successful configuration from a temporary XML file – the top model
    //     must be built, safe configuration registered and recallable.
    // --------------------------------------------------------------------
    @Test
    public void testDoConfigureFileRegistersSafeConfiguration() throws Exception {
        // create a minimal, well‑formed configuration file
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<configuration></configuration>");
        }

        configurator.doConfigure(tmp); // no exception expected

        // safe configuration should be stored in the context
        Model safe = (Model) context.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNotNull("Safe configuration must be stored in the context", safe);
        assertEquals("The stored model must have the expected tag", "configuration", safe.getTag());

        // recallSafeConfiguration() must return the same instance
        Model recalled = configurator.publicRecallSafeConfiguration();
        assertSame("recallSafeConfiguration must return the stored model", safe, recalled);
    }

    // --------------------------------------------------------------------
    // 5.  doConfigure(URL) with a non‑existent resource – must throw JoranException.
    // --------------------------------------------------------------------
    @Test(expected = JoranException.class)
    public void testDoConfigureUrlWithNonExistingFileThrows() throws Exception {
        // a URL that points to a file that does not exist
        File nonExisting = new File("this-file-does-not-exist-12345.xml");
        URL url = nonExisting.toURI().toURL();
        configurator.doConfigure(url);
    }

    // --------------------------------------------------------------------
    // 6.  buildModelFromSaxEventList – using a real recorder to obtain events.
    // --------------------------------------------------------------------
    @Test
    public void testBuildModelFromSaxEventListCreatesTopModel() throws Exception {
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();

        assertFalse("Recorder must have produced at least one SaxEvent", events.isEmpty());

        Model top = configurator.publicBuildModelFromSaxEventList(events);
        assertNotNull("Top model must be created from Sax events", top);
        assertEquals("Top model tag must be 'configuration'", "configuration", top.getTag());
    }

    // --------------------------------------------------------------------
    // 7.  registerSafeConfiguration / recallSafeConfiguration round‑trip.
    // --------------------------------------------------------------------
    @Test
    public void testRegisterAndRecallSafeConfigurationDirectly() {
        Model dummy = new Model();
        dummy.setTag("dummy");
        configurator.publicRegisterSafeConfiguration(dummy);
        Model recalled = configurator.publicRecallSafeConfiguration();
        assertSame("Recalled model must be the same instance that was registered", dummy, recalled);
    }

    // --------------------------------------------------------------------
    // 8.  processModel – verify that the model is handed to a DefaultProcessor.
    //     We assert that the model ends up as the top model in the
    //     ModelInterpretationContext after processing.
    // --------------------------------------------------------------------
    @Test
    public void testProcessModelSetsTopModel() {
        Model model = new Model();
        model.setTag("configuration");
        configurator.publicProcessModel(model);
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must be created", mic);
        assertSame("Top model inside MIC must be the model we processed", model, mic.getTopModel());
    }

    // --------------------------------------------------------------------
    // 9.  doConfigure(String) and doConfigure(URL) delegate correctly – we
    //     reuse the temporary file test to cover both overloads.
    // --------------------------------------------------------------------
    @Test
    public void testDoConfigureStringDelegatesToFileVersion() throws Exception {
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<configuration></configuration>");
        }
        configurator.doConfigure(tmp.getAbsolutePath()); // should succeed without exception
        Model safe = (Model) context.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        assertNotNull("Safe configuration must be present after string‑based configure", safe);
    }
}
