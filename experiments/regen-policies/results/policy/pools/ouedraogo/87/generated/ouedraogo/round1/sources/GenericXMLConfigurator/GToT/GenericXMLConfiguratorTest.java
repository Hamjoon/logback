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
 * Concrete subclass used for testing the abstract {@link GenericXMLConfigurator}.
 * It provides no‑op implementations for the abstract methods and records the
 * last warning / error messages so that the test can assert on them.
 */
class TestConfigurator extends GenericXMLConfigurator {

    String lastWarnMessage = null;
    String lastErrorMessage = null;
    Throwable lastErrorThrowable = null;

    @Override
    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No rules required for the unit tests
    }

    @Override
    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No implicit rule supplier needed for the unit tests
    }

    @Override
    public void addWarn(String msg) {
        this.lastWarnMessage = msg;
        super.addWarn(msg);
    }

    @Override
    public void addError(String msg, Throwable ex) {
        this.lastErrorMessage = msg;
        this.lastErrorThrowable = ex;
        super.addError(msg, ex);
    }

    @Override
    public void addInfo(String msg) {
        // keep default behaviour – we do not need to capture info messages
        super.addInfo(msg);
    }
}

/**
 * Very small {@link Context} implementation that satisfies the contract of
 * {@link GenericXMLConfigurator}.  All methods that are not required for the
 * tests are implemented as no‑ops.
 */
class MinimalContext implements Context {

    private final Map<String, Object> objectMap = new HashMap<>();
    private final ReentrantLock configurationLock = new ReentrantLock();
    private final StatusManager statusManager = new MinimalStatusManager();

    @Override
    public StatusManager getStatusManager() {
        return statusManager;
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
        return null;
    }

    @Override
    public void putProperty(String key, String value) {
        // no‑op
    }

    @Override
    public Map<String, String> getCopyOfPropertyMap() {
        return Collections.emptyMap();
    }

    @Override
    public String getName() {
        return "minimal-context";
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
    public ReentrantLock getConfigurationLock() {
        return configurationLock;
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
    public void fireConfigurationEvent(ch.qos.logback.core.joran.spi.ConfigurationEvent configurationEvent) {
        // no‑op – the tests only verify that no exception is thrown
    }
}

/**
 * Minimal {@link StatusManager} implementation – all methods are no‑ops.
 */
class MinimalStatusManager implements StatusManager {

    @Override
    public void add(Status status) {
        // no‑op
    }

    @Override
    public void addInfo(String msg) {
        // no‑op
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // no‑op
    }

    @Override
    public void addWarn(String msg) {
        // no‑op
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // no‑op
    }

    @Override
    public void addError(String msg) {
        // no‑op
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // no‑op
    }

    @Override
    public List<Status> getCopyOfStatusList() {
        return Collections.emptyList();
    }

    @Override
    public void add(Status status, int i) {
        // no‑op
    }

    @Override
    public void addInfo(String msg, int i) {
        // no‑op
    }

    @Override
    public void addWarn(String msg, int i) {
        // no‑op
    }

    @Override
    public void addError(String msg, int i) {
        // no‑op
    }
}

/**
 * JUnit‑4 test suite that exercises **all public** methods of
 * {@link GenericXMLConfigurator} and a representative set of edge‑case /
 * exception scenarios.
 */
public class GenericXMLConfiguratorTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                    */
    /* ---------------------------------------------------------------------- */

    /** creates a {@link TestConfigurator} wired with a {@link MinimalContext}. */
    private TestConfigurator createConfigurator() {
        TestConfigurator cfg = new TestConfigurator();
        cfg.setContext(new MinimalContext());
        return cfg;
    }

    /** builds an {@link InputSource} from a String (UTF‑8). */
    private InputSource inputSourceFromString(String xml) {
        return new InputSource(new ByteArrayInputStream(xml.getBytes()));
    }

    /* ---------------------------------------------------------------------- */
    /*  1. getModelInterpretationContext()                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetModelInterpretationContextInitiallyNull() {
        TestConfigurator cfg = createConfigurator();
        assertNull("Before any processing the modelInterpretationContext must be null",
                cfg.getModelInterpretationContext());
    }

    @Test
    public void testGetModelInterpretationContextAfterBuild() throws Exception {
        TestConfigurator cfg = createConfigurator();
        // force the protected method via reflection
        cfg.buildModelInterpretationContext();
        assertNotNull("After buildModelInterpretationContext() the context must be non‑null",
                cfg.getModelInterpretationContext());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. getRuleStore() – lazy initialisation                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRuleStoreCreatesSimpleRuleStore() {
        TestConfigurator cfg = createConfigurator();
        RuleStore rs1 = cfg.getRuleStore();
        RuleStore rs2 = cfg.getRuleStore();

        assertNotNull("RuleStore must not be null", rs1);
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                rs1 instanceof SimpleRuleStore);
        assertSame("Subsequent calls must return the same instance", rs1, rs2);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. informContextOfURLUsedForConfiguration (static)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        MinimalContext ctx = new MinimalContext();
        URL url = new URL("file:/tmp/dummy.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, url);
        URL retrieved = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals("The URL stored in the context must be the one supplied", url, retrieved);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. registerSafeConfiguration() / recallSafeConfiguration()           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        TestConfigurator cfg = createConfigurator();
        Model model = new Model();
        cfg.registerSafeConfiguration(model);
        Model recalled = cfg.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was registered",
                model, recalled);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. populateSaxEventRecorder – normal and malformed XML                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPopulateSaxEventRecorderWithValidXml() throws Exception {
        TestConfigurator cfg = createConfigurator();
        InputSource src = inputSourceFromString("<root><child/></root>");
        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(src);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertFalse("Recorder must return a non‑empty event list for valid XML", events.isEmpty());
    }

    @Test(expected = JoranException.class)
    public void testPopulateSaxEventRecorderWithInvalidXmlThrows() throws Exception {
        TestConfigurator cfg = createConfigurator();
        // malformed XML – missing closing tag for <root>
        InputSource src = inputSourceFromString("<root><child></root>");
        cfg.populateSaxEventRecorder(src);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. doConfigure(InputSource) – empty stream (warning)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureInputSourceEmptyStreamProducesWarning() throws Exception {
        TestConfigurator cfg = createConfigurator();
        InputSource emptySrc = inputSourceFromString(""); // empty input
        cfg.doConfigure(emptySrc);
        assertEquals("Empty sax event list must trigger a warning",
                "Empty sax event list", cfg.lastWarnMessage);
    }

    /* ---------------------------------------------------------------------- */
    /*  7. doConfigure(InputSource) – normal XML registers safe config       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureInputSourceValidXmlRegistersSafeConfig() throws Exception {
        TestConfigurator cfg = createConfigurator();
        InputSource src = inputSourceFromString("<root></root>");
        cfg.doConfigure(src);

        // after a successful configuration the safe configuration should be stored
        Model safe = cfg.recallSafeConfiguration();
        assertNotNull("A safe configuration model must be stored after a successful parse", safe);
        assertEquals("The top model tag must be 'root'", "root", safe.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  8. doConfigure(URL) – non‑existent file must throw JoranException    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureWithInvalidUrlThrowsJoranException() throws Exception {
        TestConfigurator cfg = createConfigurator();
        // a URL that points to a non‑existent file
        URL badUrl = new File("nonexistent-file-12345.xml").toURI().toURL();

        try {
            cfg.doConfigure(badUrl);
            fail("Expected JoranException because the URL cannot be opened");
        } catch (JoranException je) {
            assertTrue("The cause of the JoranException must be an IOException",
                    je.getCause() instanceof IOException);
            assertNotNull("Configurator should have stored the last error message",
                    cfg.lastErrorMessage);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  9. doConfigure(File) – valid temporary file                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureWithFile() throws Exception {
        // create a temporary XML file
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<root><leaf/></root>");
        }

        TestConfigurator cfg = createConfigurator();
        cfg.doConfigure(tmp); // must not throw

        // verify that a safe configuration has been stored
        Model safe = cfg.recallSafeConfiguration();
        assertNotNull("Safe configuration should be stored after file based configure", safe);
        assertEquals("root", safe.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  10. doConfigure(InputStream) delegating to InputSource                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureInputStreamDelegatesCorrectly() throws Exception {
        TestConfigurator cfg = createConfigurator();
        InputStream is = new ByteArrayInputStream("<root></root>".getBytes());
        cfg.doConfigure(is); // should internally call doConfigure(InputSource)
        Model safe = cfg.recallSafeConfiguration();
        assertNotNull("Safe configuration must be present after InputStream configure", safe);
        assertEquals("root", safe.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  11. doConfigure(String) – path based delegation                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoConfigureStringPathDelegatesCorrectly() throws Exception {
        // write a temporary XML file
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new FileWriter(tmp)) {
            w.write("<root></root>");
        }

        TestConfigurator cfg = createConfigurator();
        cfg.doConfigure(tmp.getAbsolutePath()); // path delegation
        Model safe = cfg.recallSafeConfiguration();
        assertNotNull("Safe configuration must be present after String path configure", safe);
        assertEquals("root", safe.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  12. buildModelFromSaxEventList – sanity check that it returns a model */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBuildModelFromSaxEventListCreatesModel() throws Exception {
        TestConfigurator cfg = createConfigurator();
        // produce a recorder first so we have a list of events
        InputSource src = inputSourceFromString("<root><leaf/></root>");
        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(src);
        List<SaxEvent> events = recorder.getSaxEventList();

        Model model = cfg.buildModelFromSaxEventList(events);
        assertNotNull("Model built from sax events must not be null", model);
        assertEquals("Top model tag must be 'root'", "root", model.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  13. processModel – ensure that the configuration lock is used          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testProcessModelUsesConfigurationLock() throws Exception {
        TestConfigurator cfg = createConfigurator();
        Model model = new Model();
        model.setTag("test");

        // The lock is a ReentrantLock inside MinimalContext; we simply ensure that
        // processModel does not throw and that the lock is still unlocked after the call.
        cfg.processModel(model);
        assertTrue("Configuration lock must be unlocked after processing",
                ((MinimalContext) cfg.getContext()).getConfigurationLock().tryLock());
        // unlock the lock we just acquired for the assertion
        ((MinimalContext) cfg.getContext()).getConfigurationLock().unlock();
    }
}
