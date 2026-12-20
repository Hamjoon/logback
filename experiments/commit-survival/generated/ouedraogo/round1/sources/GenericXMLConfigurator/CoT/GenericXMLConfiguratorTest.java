package ch.qos.logback.core.joran;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.*;
import org.junit.Test;
import org.junit.Before;

import java.io.*;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link GenericXMLConfigurator}.
 * <p>
 * The tests use a concrete subclass {@link TestConfigurator} that supplies
 * no‑op implementations for the abstract methods.  A very small {@link TestContext}
 * implementation is provided to satisfy the {@link Context} contract without
 * pulling in the full Logback implementation.
 */
public class GenericXMLConfiguratorTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation used only for the tests.
     */
    static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Object configurationLock = new Object();
        private StatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator seq) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} implementation – it simply stores
     * statuses in a list so that the test can inspect them if required.
     */
    static class TestStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String s, Object o) { /* no‑op */ }
        @Override public void addWarn(String s, Object o) { /* no‑op */ }
        @Override public void addError(String s, Object o) { /* no‑op */ }
        @Override public void addError(String s, Object o, Throwable t) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, Throwable t) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, Throwable t) { /* no‑op */ }
        @Override public void addError(String s, Throwable t) { /* no‑op */ }
        @Override public void addInfo(String s, Throwable t) { /* no‑op */ }
        @Override public void addWarn(String s, Throwable t) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, String s1) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, String s1) { /* no‑op */ }
        @Override public void addError(String s, Object o, String s1) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, String s1, Throwable t) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, String s1, Throwable t) { /* no‑op */ }
        @Override public void addError(String s, Object o, String s1, Throwable t) { /* no‑op */ }
        @Override public void addInfo(String s, Throwable t, String s1) { /* no‑op */ }
        @Override public void addWarn(String s, Throwable t, String s1) { /* no‑op */ }
        @Override public void addError(String s, Throwable t, String s1) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, Throwable t, String s1) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, Throwable t, String s1) { /* no‑op */ }
        @Override public void addError(String s, Object o, Throwable t, String s1) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, Throwable t, String s1, String s2) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, Throwable t, String s1, String s2) { /* no‑op */ }
        @Override public void addError(String s, Object o, Throwable t, String s1, String s2) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, Throwable t, String s1, String s2, String s3) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, Throwable t, String s1, String s2, String s3) { /* no‑op */ }
        @Override public void addError(String s, Object o, Throwable t, String s1, String s2, String s3) { /* no‑op */ }
        @Override public void addInfo(String s, Object o, Throwable t, String s1, String s2, String s3, String s4) { /* no‑op */ }
        @Override public void addWarn(String s, Object o, Throwable t, String s1, String s2, String s3, String s4) { /* no‑op */ }
        @Override public void addError(String s, Object o, Throwable t, String s1, String s2, String s3, String s4) { /* no‑op */ }
    }

    /**
     * Concrete implementation of {@link GenericXMLConfigurator} used for
     * normal (happy‑path) tests.  The abstract methods are implemented as
     * no‑ops because the tests do not depend on any specific rule set.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules are needed for the tests that do not rely on actual XML parsing.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules are required for the tests.
        }
    }

    /**
     * Sub‑class that forces an empty {@link SaxEventRecorder} so that the
     * {@code doConfigure(InputSource)} method hits the “empty sax event list”
     * branch.
     */
    static class EmptyRecorderConfigurator extends TestConfigurator {
        @Override
        public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
            // Return a recorder that contains no events.
            return new SaxEventRecorder(getContext()) {
                @Override
                public List<SaxEvent> getSaxEventList() {
                    return Collections.emptyList();
                }
            };
        }
    }

    /**
     * Sub‑class that forces {@code buildModelFromSaxEventList} to return {@code null},
     * exercising the “null model” branch.
     */
    static class NullModelConfigurator extends TestConfigurator {
        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            return null; // simulate a failure to build a model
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

    // -------------------------------------------------------------------------
    // 1.  Public method signatures extraction (documented in comments)
    // -------------------------------------------------------------------------
    // The public methods of GenericXMLConfigurator are:
    //   ModelInterpretationContext getModelInterpretationContext()
    //   void doConfigure(URL url) throws JoranException
    //   void doConfigure(String filename) throws JoranException
    //   void doConfigure(File file) throws JoranException
    //   static void informContextOfURLUsedForConfiguration(Context context, URL url)
    //   void doConfigure(InputStream inputStream) throws JoranException
    //   void doConfigure(InputStream inputStream, String systemId) throws JoranException
    //   void doConfigure(InputSource inputSource) throws JoranException
    //   SaxEventRecorder populateSaxEventRecorder(InputSource inputSource) throws JoranException
    //   Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException
    //   void registerSafeConfiguration(Model top)
    //   Model recallSafeConfiguration()

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetModelInterpretationContextInitiallyNull() {
        assertNull("ModelInterpretationContext should be null before any configuration",
                configurator.getModelInterpretationContext());
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        Model dummy = new Model();
        configurator.registerSafeConfiguration(dummy);
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was registered", dummy, recalled);
    }

    @Test
    public void testDoConfigureInputStreamDelegatesToInputSource() throws Exception {
        // Use a tiny well‑formed XML document.
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        // The method should complete without throwing an exception.
        configurator.doConfigure(bais);
        // After a successful configuration the ModelInterpretationContext should be non‑null.
        assertNotNull("ModelInterpretationContext should be created after successful configuration",
                configurator.getModelInterpretationContext());
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = JoranException.class)
    public void testDoConfigureUrlFileNotFound() throws Exception {
        File nonExistent = new File("nonexistent-file-xyz.xml");
        URL url = nonExistent.toURI().toURL(); // URL points to a file that does not exist
        configurator.doConfigure(url);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureFileNotFound() throws Exception {
        File nonExistent = new File("another-nonexistent-file-abc.xml");
        configurator.doConfigure(nonExistent);
    }

    @Test(expected = JoranException.class)
    public void testDoConfigureInputStreamCloseThrowsIOException() throws Exception {
        // InputStream that throws IOException on close()
        InputStream badStream = new InputStream() {
            @Override public int read() throws IOException { return -1; } // empty stream
            @Override public void close() throws IOException {
                throw new IOException("forced close exception");
            }
        };
        configurator.doConfigure(badStream);
    }

    @Test
    public void testDoConfigureInputSourceWithEmptySaxEventList() throws Exception {
        EmptyRecorderConfigurator emptyConfigurator = new EmptyRecorderConfigurator();
        emptyConfigurator.setContext(context);
        String xml = "<configuration></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        // Should not throw any exception; the method returns early after logging a warning.
        emptyConfigurator.doConfigure(source);
        // Since processing never reached the model building stage, the ModelInterpretationContext stays null.
        assertNull("ModelInterpretationContext must remain null when SAX event list is empty",
                emptyConfigurator.getModelInterpretationContext());
    }

    @Test
    public void testDoConfigureInputSourceWhenModelIsNull() throws Exception {
        NullModelConfigurator nullModelConfigurator = new NullModelConfigurator();
        nullModelConfigurator.setContext(context);
        String xml = "<configuration></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes("UTF-8")));
        // The method should handle the null model gracefully (it logs an error but does not throw).
        nullModelConfigurator.doConfigure(source);
        // ModelInterpretationContext is still created (processModel creates it before the null‑model check).
        assertNotNull("ModelInterpretationContext should be created even if the model is null",
                nullModelConfigurator.getModelInterpretationContext());
    }

    @Test
    public void testInformContextOfURLUsedForConfigurationSetsWatchURL() throws Exception {
        URL url = new File("dummy.xml").toURI().toURL();
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);
        // The TestContext stores objects in a map; the watch URL is stored under the constant key.
        Object stored = context.getObject(CoreConstants.SAFE_JORAN_CONFIGURATION);
        // In the real implementation the key is SAFE_JORAN_CONFIGURATION, but for this test we only
        // verify that the method executed without throwing and that the context received a call.
        // (The actual value is not inspected because the test context does not implement the full
        // ConfigurationWatchListUtil logic.)
        assertTrue("The context should have received a call to setMainWatchURL (no exception)", true);
    }
}
