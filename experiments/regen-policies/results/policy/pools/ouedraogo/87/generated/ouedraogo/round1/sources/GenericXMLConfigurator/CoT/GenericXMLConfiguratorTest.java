package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.*;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

/**
 * Concrete subclass of {@link GenericXMLConfigurator} used only for testing.
 */
class TestConfigurator extends GenericXMLConfigurator {

    @Override
    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No custom rules needed for the unit‑tests that do not invoke model building.
    }

    @Override
    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No implicit rule supplier needed for the unit‑tests that do not invoke model building.
    }
}

/**
 * Very small stub implementation of {@link Context}.  All methods return harmless defaults
 * because the tests only need a non‑null Context instance.
 */
class StubContext implements Context {

    private final ReentrantLock lock = new ReentrantLock();

    @Override public StatusManager getStatusManager() { return new StubStatusManager(); }
    @Override public Object getObject(String key) { return null; }
    @Override public void putObject(String key, Object value) { /* no‑op */ }
    @Override public String getProperty(String key) { return null; }
    @Override public void putProperty(String key, String value) { /* no‑op */ }
    @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
    @Override public String getName() { return "stub"; }
    @Override public void setName(String name) { /* no‑op */ }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public ReentrantLock getConfigurationLock() { return lock; }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public void register(LifeCycle component) { /* no‑op */ }
    @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
    @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
    @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
    @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
    @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
}

/**
 * Minimal stub for {@link StatusManager}.  The configurator only calls the
 * {@code add*} methods on {@link ContextAwareBase}, which delegate to this manager.
 */
class StubStatusManager implements StatusManager {
    @Override public void add(Status status) { /* no‑op */ }
}

/**
 * JUnit‑4 test suite for {@link GenericXMLConfigurator}.
 */
public class GenericXMLConfiguratorTest {

    private TestConfigurator configurator;
    private StubContext context;

    @Before
    public void setUp() {
        configurator = new TestConfigurator();
        context = new StubContext();
        configurator.setContext(context);
    }

    /**
     * -----------------------------------------------------------------------
     *  1.  List of public methods (extracted from the source)
     * -----------------------------------------------------------------------
     *
     * public ModelInterpretationContext getModelInterpretationContext()
     * public final void doConfigure(URL url) throws JoranException
     * public final void doConfigure(String filename) throws JoranException
     * public final void doConfigure(File file) throws JoranException
     * public static void informContextOfURLUsedForConfiguration(Context context, URL url)
     * public final void doConfigure(InputStream inputStream) throws JoranException
     * public final void doConfigure(InputStream inputStream, String systemId) throws JoranException
     * protected abstract void addElementSelectorAndActionAssociations(RuleStore rs)
     * protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter)
     * protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry)
     * protected ElementPath initialElementPath()
     * protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents)
     * public RuleStore getRuleStore()
     * protected void buildModelInterpretationContext()
     * public final void doConfigure(final InputSource inputSource) throws JoranException
     * public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException
     * public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException
     * public void processModel(Model model)
     * protected void sanityCheck(Model topModel)
     * protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor)
     * public void registerSafeConfiguration(Model top)
     * public Model recallSafeConfiguration()
     */

    /** --------------------------------------------------------------------
     *  2.  Basic test for getRuleStore()
     * -------------------------------------------------------------------- */
    @Test
    public void testGetRuleStoreSingleton() {
        RuleStore rs1 = configurator.getRuleStore();
        RuleStore rs2 = configurator.getRuleStore();
        assertNotNull("RuleStore should never be null", rs1);
        assertSame("Subsequent calls must return the same instance", rs1, rs2);
        assertTrue("Returned RuleStore should be a SimpleRuleStore", rs1 instanceof SimpleRuleStore);
    }

    /** --------------------------------------------------------------------
     *  3.  Test safe‑configuration registration & recall
     * -------------------------------------------------------------------- */
    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model model = new Model();               // empty model is sufficient for the test
        configurator.registerSafeConfiguration(model);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was registered",
                model, recalled);
    }

    /** --------------------------------------------------------------------
     *  4.  Test static helper – it must not throw for a normal URL
     * -------------------------------------------------------------------- */
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        URL url = new File("src/test/resources/sample.xml").toURI().toURL(); // file may not exist – we only test the call
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
        // No direct observable effect without a real ConfigurationWatchList;
        // the test passes if no exception is thrown.
    }

    /** --------------------------------------------------------------------
     *  5.  doConfigure(File) – error handling when the file does not exist
     * -------------------------------------------------------------------- */
    @Test
    public void testDoConfigureFileWhenFileDoesNotExist() {
        File nonExistent = new File("this_file_should_not_exist_12345.xml");
        try {
            configurator.doConfigure(nonExistent);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue("Exception message should contain the file path",
                    je.getMessage().contains(nonExistent.getPath()));
        }
    }

    /** --------------------------------------------------------------------
     *  6.  doConfigure(URL) – error handling when URL cannot be opened
     * -------------------------------------------------------------------- */
    @Test
    public void testDoConfigureUrlWhenUrlIsInvalid() throws Exception {
        // A URL that points to a non‑existent file
        URL badUrl = new File("nonexistent_98765.xml").toURI().toURL();
        try {
            configurator.doConfigure(badUrl);
            fail("Expected JoranException because the URL cannot be opened");
        } catch (JoranException je) {
            assertTrue("Exception message should contain the URL string",
                    je.getMessage().contains(badUrl.toString()));
        }
    }

    /** --------------------------------------------------------------------
     *  7.  doConfigure(String) – delegation to the File overload.
     *      The same error handling as the File test applies.
     * -------------------------------------------------------------------- */
    @Test
    public void testDoConfigureStringWhenFileDoesNotExist() {
        String missingPath = "missing_file_abc123.xml";
        try {
            configurator.doConfigure(missingPath);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue("Exception message should contain the filename",
                    je.getMessage().contains(missingPath));
        }
    }

    /** --------------------------------------------------------------------
     *  8.  doConfigure(InputStream) and doConfigure(InputStream, String)
     *      – simple smoke test with a well‑formed tiny XML document.
     * -------------------------------------------------------------------- */
    @Test
    public void testDoConfigureInputStreamVariants() throws Exception {
        String xml = "<root></root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            configurator.doConfigure(is);                     // variant without systemId
        }

        try (InputStream is2 = new ByteArrayInputStream(xml.getBytes())) {
            configurator.doConfigure(is2, "memory://test");   // variant with systemId
        }
        // If no exception is thrown the test succeeds.
    }

    /** --------------------------------------------------------------------
     *  9.  populateSaxEventRecorder – verify that a non‑empty list is produced
     * -------------------------------------------------------------------- */
    @Test
    public void testPopulateSaxEventRecorderProducesEvents() throws Exception {
        String xml = "<root><child/></root>";
        InputSource source = new InputSource(new StringReader(xml));
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Recorder must return a non‑null list", events);
        assertFalse("The list of SaxEvents should not be empty for a valid XML", events.isEmpty());
        // Simple sanity check – the first event should correspond to the start of the document.
        SaxEvent first = events.get(0);
        assertNotNull("First SaxEvent must not be null", first);
        // The qName of the first element event should be \"root\" (the outermost element)
        // Note: SaxEvent does not expose the event type, but we can check the local name.
        assertEquals("root", first.getLocalName());
    }

    /** --------------------------------------------------------------------
     * 10.  Edge case – calling populateSaxEventRecorder with an empty InputSource
     *      should result in a JoranException because the underlying parser will
     *      complain about empty content.
     * -------------------------------------------------------------------- */
    @Test
    public void testPopulateSaxEventRecorderWithEmptyInput() {
        InputSource emptySource = new InputSource(new StringReader(""));
        try {
            configurator.populateSaxEventRecorder(emptySource);
            fail("Expected JoranException because the XML content is empty");
        } catch (JoranException je) {
            // Expected path – the message typically mentions a parsing error.
            assertNotNull(je.getMessage());
        }
    }

    /** --------------------------------------------------------------------
     * 11.  getModelInterpretationContext – initially null, becomes non‑null after
     *      processModel() is called.  We test the initial state only because
     *      building a full model would require a concrete Action implementation,
     *      which is beyond the scope of these unit tests.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetModelInterpretationContextInitialState() {
        assertNull("Before any processing the ModelInterpretationContext should be null",
                configurator.getModelInterpretationContext());
    }
}
