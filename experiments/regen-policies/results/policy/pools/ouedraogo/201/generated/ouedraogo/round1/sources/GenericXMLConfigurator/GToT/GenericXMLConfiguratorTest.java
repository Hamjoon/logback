package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Concrete subclass of {@link GenericXMLConfigurator} used for testing.
 * All abstract hooks are implemented as no‑ops – the purpose of the tests
 * is to validate the behaviour of the concrete methods in {@code GenericXMLConfigurator}
 * (rule‑store handling, safe‑configuration registration, etc.).
 */
public class GenericXMLConfiguratorTest {

    /** Simple {@link Context} implementation that stores objects/properties in maps. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new ConcurrentHashMap<>();
        private final Map<String, String> propertyMap = new ConcurrentHashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
    }

    /** Minimal {@link StatusManager} – all methods are no‑ops. */
    static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable throwable) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(Object o, String s) {}
        @Override public void addWarn(Object o, String s) {}
        @Override public void addError(Object o, String s, Throwable t) {}
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(String s, int i) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addError(String s, int i) {}
    }

    /** Concrete configurator used throughout the test suite. */
    static class TestConfigurator extends GenericXMLConfigurator {
        @Override protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules – we only need a functional RuleStore for the tests.
        }
        @Override protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the simple tests.
        }
        @Override protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No extra model handlers.
        }
        // All other protected hooks keep the default implementation (no‑op).
    }

    /** Helper to create a configurator with a fresh context. */
    private TestConfigurator newConfigurator() {
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(new SimpleContext());
        return cfg;
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted for documentation purposes)   */
    /* ---------------------------------------------------------------------- */
    // The list below is for reference – the actual tests follow.
    // public ModelInterpretationContext getModelInterpretationContext()
    // public final void doConfigure(URL url) throws JoranException
    // public final void doConfigure(String filename) throws JoranException
    // public final void doConfigure(File file) throws JoranException
    // public static void informContextOfURLUsedForConfiguration(Context context, URL url)
    // public final void doConfigure(InputStream inputStream) throws JoranException
    // public final void doConfigure(InputStream inputStream, String systemId) throws JoranException
    // protected abstract void addElementSelectorAndActionAssociations(RuleStore rs)
    // protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter)
    // protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry)
    // protected ElementPath initialElementPath()
    // protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents)
    // public RuleStore getRuleStore()
    // protected void buildModelInterpretationContext()
    // public final void doConfigure(final InputSource inputSource) throws JoranException
    // public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException
    // public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException
    // public void processModel(Model model)
    // protected void sanityCheck(Model topModel)
    // protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor)
    // public void registerSafeConfiguration(Model top)
    // public Model recallSafeConfiguration()

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRuleStoreReturnsSameInstance() {
        TestConfigurator cfg = newConfigurator();
        RuleStore rs1 = cfg.getRuleStore();
        RuleStore rs2 = cfg.getRuleStore();
        assertSame("RuleStore should be cached and identical on successive calls", rs1, rs2);
        assertTrue("Returned RuleStore should be a SimpleRuleStore", rs1 instanceof SimpleRuleStore);
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        TestConfigurator cfg = newConfigurator();
        Model model = new Model(); // empty model is sufficient for the test
        cfg.registerSafeConfiguration(model);
        Model recalled = cfg.recallSafeConfiguration();
        assertSame("Recalled model must be the same instance that was registered", model, recalled);
    }

    @Test
    public void testInitialElementPathIsNotNullAndEmpty() {
        TestConfigurator cfg = newConfigurator();
        ElementPath path = cfg.initialElementPath();
        assertNotNull("initialElementPath() must never return null", path);
        assertEquals("A freshly created ElementPath should be empty", 0, path.size());
    }

    @Test
    public void testInformContextOfURLUsedForConfigurationStoresURL() throws Exception {
        SimpleContext ctx = new SimpleContext();
        URL url = new URL("file:/tmp/nonexistent.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, url);
        URL stored = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals("The URL stored in the context must be equal to the one supplied", url, stored);
    }

    @Test(expected = NullPointerException.class)
    public void testInformContextOfURLUsedForConfigurationRejectsNullContext() throws Exception {
        // The method does not guard against a null context – a NPE is expected.
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(null, new URL("file:/tmp/foo.xml"));
    }

    @Test(expected = NullPointerException.class)
    public void testInformContextOfURLUsedForConfigurationRejectsNullURL() throws Exception {
        // The method does not guard against a null URL – a NPE is expected.
        SimpleContext ctx = new SimpleContext();
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case / exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureWithNonExistingFileThrowsJoranException() {
        TestConfigurator cfg = newConfigurator();
        File missing = new File("nonexistent-file-" + System.nanoTime() + ".xml");
        assertFalse("File must not exist before the test", missing.exists());
        try {
            cfg.doConfigure(missing);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue("Exception message should contain the file path",
                    je.getMessage().contains(missing.getPath()));
        }
    }

    @Test
    public void testDoConfigureWithInvalidURLThrowsJoranException() throws MalformedURLException {
        TestConfigurator cfg = newConfigurator();
        // Use a URL that points to a non‑existent file.
        URL badUrl = new File("nonexistent-" + System.nanoTime() + ".xml").toURI().toURL();
        try {
            cfg.doConfigure(badUrl);
            fail("Expected JoranException because the URL cannot be opened");
        } catch (JoranException je) {
            assertTrue("Exception message should mention the URL", je.getMessage().contains(badUrl.toString()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testDoConfigureInputStreamNullThrowsNPE() throws JoranException {
        // The implementation forwards the null InputStream to InputSource,
        // which will later cause a NPE when the recorder tries to read.
        TestConfigurator cfg = newConfigurator();
        cfg.doConfigure((InputStream) null);
    }

    @Test
    public void testDoConfigureStringDelegatesToFile() throws Exception {
        // Create a temporary, empty XML file – the configurator will attempt to read it.
        File tmp = File.createTempFile("cfgTest", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<configuration></configuration>");
        }

        TestConfigurator cfg = newConfigurator();
        // The method should not throw any exception for a well‑formed tiny file.
        cfg.doConfigure(tmp.getAbsolutePath());
        // No assertion needed – the absence of an exception is the success criterion.
    }

    @Test
    public void testPopulateSaxEventRecorderProducesNonEmptyListForSimpleXML() throws Exception {
        TestConfigurator cfg = newConfigurator();
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        source.setSystemId("test-xml");
        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertFalse("Recorder should produce at least one SaxEvent for a non‑empty XML", events.isEmpty());
        // The first event should correspond to the root element "configuration".
        SaxEvent first = events.get(0);
        assertEquals("First element should be 'configuration'", "configuration", first.getLocalName());
    }

    @Test
    public void testBuildModelFromSaxEventListCreatesModel() throws Exception {
        TestConfigurator cfg = newConfigurator();
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        source.setSystemId("test-xml");
        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(source);
        Model model = cfg.buildModelFromSaxEventList(recorder.getSaxEventList());
        assertNotNull("Model built from SAX events must not be null", model);
        // The top model's tag should be the root element name.
        assertEquals("Top model tag should be 'configuration'", "configuration", model.getTag());
    }

    @Test
    public void testProcessModelDoesNotThrowWhenModelIsSimple() throws Exception {
        TestConfigurator cfg = newConfigurator();
        Model simpleModel = new Model();
        simpleModel.setTag("configuration");
        // The DefaultProcessor will attempt to process the model; with no handlers it should be a no‑op.
        cfg.processModel(simpleModel);
        // Success is defined by the lack of an exception.
    }

    @Test
    public void testSanityCheckIsNoOpByDefault() {
        TestConfigurator cfg = newConfigurator();
        Model model = new Model();
        // The default implementation does nothing – we just ensure it does not throw.
        cfg.sanityCheck(model);
    }
}
