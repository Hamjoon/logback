package ch.qos.logback.core.joran;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.Context;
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
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.net.*;
import java.util.*;

public class GenericXMLConfiguratorTest {

    /** -------------------------------------------------------------
     *  Minimal concrete implementation of Context needed for the tests.
     *  ------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Object configurationLock = new Object();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return configurationLock; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -------------------------------------------------------------
     *  Test subclass of GenericXMLConfigurator that records calls to
     *  addWarn / addError / addInfo and also records whether sanityCheck
     *  was invoked.
     *  ------------------------------------------------------------- */
    private static class TestConfigurator extends GenericXMLConfigurator {

        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();
        final List<String> infos    = new ArrayList<>();
        boolean sanityChecked = false;

        TestConfigurator(Context ctx) {
            setContext(ctx);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No specific rules needed for the tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules needed.
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // No extra rules.
        }

        @Override
        protected void sanityCheck(Model topModel) {
            sanityChecked = true;
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg);
            super.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg);
            super.addError(msg, ex);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg);
            super.addInfo(msg, ex);
        }
    }

    /** -------------------------------------------------------------
     *  Subclass that forces an empty SaxEvent list.
     *  ------------------------------------------------------------- */
    private static class EmptyEventConfigurator extends TestConfigurator {

        EmptyEventConfigurator(Context ctx) {
            super(ctx);
        }

        @Override
        public SaxEventRecorder populateSaxEventRecorder(InputSource inputSource) throws JoranException {
            // Return a recorder that has never recorded any events.
            return new SaxEventRecorder(getContext());
        }
    }

    /** -------------------------------------------------------------
     *  1. Verify that the static helper correctly registers the URL in the
     *     context's watch list.
     *  ------------------------------------------------------------- */
    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        TestContext ctx = new TestContext();
        URL url = new URL("file:/tmp/dummy.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(ctx, url);
        URL retrieved = ConfigurationWatchListUtil.getMainWatchURL(ctx);
        assertEquals(url, retrieved);
    }

    /** -------------------------------------------------------------
     *  2. When the SaxEventRecorder returns an empty list, the configurator
     *     must emit a warning and return without error.
     *  ------------------------------------------------------------- */
    @Test
    public void testEmptySaxEventListEmitsWarning() throws Exception {
        TestContext ctx = new TestContext();
        EmptyEventConfigurator cfg = new EmptyEventConfigurator(ctx);
        // any well‑formed XML – the overridden recorder will ignore it.
        InputSource src = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        cfg.doConfigure(src);
        assertTrue("Expected a warning about empty sax event list",
                cfg.warnings.stream().anyMatch(m -> m.contains("Empty sax event list")));
    }

    /** -------------------------------------------------------------
     *  3. The sanityCheck hook must be called during a normal configuration
     *     flow.  We trigger the flow with a very small XML file.
     *  ------------------------------------------------------------- */
    @Test
    public void testSanityCheckIsInvoked() throws Exception {
        // create a tiny XML configuration file
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8")) {
            w.write("<configuration></configuration>");
        }

        TestContext ctx = new TestContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        cfg.doConfigure(tmp); // this will go through the full doConfigure chain

        // sanityCheck should have been called (even if the model ends up null)
        assertTrue("sanityCheck should have been invoked", cfg.sanityChecked);
    }

    /** -------------------------------------------------------------
     *  4. registerSafeConfiguration / recallSafeConfiguration round‑trip.
     *  ------------------------------------------------------------- */
    @Test
    public void testRegisterAndRecallSafeConfiguration() {
        TestContext ctx = new TestContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        Model model = new Model(); // simple, empty model
        cfg.registerSafeConfiguration(model);
        Model recalled = cfg.recallSafeConfiguration();
        assertSame("The recalled model must be the one that was registered", model, recalled);
    }

    /** -------------------------------------------------------------
     *  5. Verify that buildSaxEventInterpreter creates a non‑null interpreter.
     *  ------------------------------------------------------------- */
    @Test
    public void testBuildSaxEventInterpreterCreatesInterpreter() throws Exception {
        TestContext ctx = new TestContext();
        TestConfigurator cfg = new TestConfigurator(ctx);

        // Produce a tiny list of SaxEvent objects via a real recorder.
        InputSource src = new InputSource(new ByteArrayInputStream("<root/>".getBytes()));
        SaxEventRecorder recorder = cfg.populateSaxEventRecorder(src);
        List<SaxEvent> events = recorder.getSaxEventList();

        // The recorder will have at least the startDocument / endDocument events.
        assertFalse("Recorder should have produced some events", events.isEmpty());

        cfg.buildSaxEventInterpreter(events);
        assertNotNull("SaxEventInterpreter should have been created", cfg.saxEventInterpreter);
    }

    /** -------------------------------------------------------------
     *  6. doConfigure(File) must wrap IOExceptions in a JoranException.
     *  ------------------------------------------------------------- */
    @Test
    public void testDoConfigureFileNotFoundThrowsJoranException() {
        TestContext ctx = new TestContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        File nonExistent = new File("this_file_does_not_exist_12345.xml");
        try {
            cfg.doConfigure(nonExistent);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue(je.getMessage().contains("Could not open"));
        }
    }

    /** -------------------------------------------------------------
     *  7. The static doConfigure(URL) method should close the stream even when
     *     an exception occurs.  We simulate a URL that throws on getInputStream.
     *  ------------------------------------------------------------- */
    @Test
    public void testDoConfigureUrlHandlesIOException() throws Exception {
        TestContext ctx = new TestContext();
        TestConfigurator cfg = new TestConfigurator(ctx);

        // Create a URL whose connection throws IOException on getInputStream()
        URL faultyUrl = new URL(null, "http://nonexistent.invalid/", new URLStreamHandler() {
            @Override protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {
                    @Override public void connect() { }
                    @Override public InputStream getInputStream() throws IOException {
                        throw new IOException("simulated failure");
                    }
                };
            }
        });

        try {
            cfg.doConfigure(faultyUrl);
            fail("Expected JoranException due to simulated IO failure");
        } catch (JoranException je) {
            assertTrue(je.getMessage().contains("Could not open URL"));
        }
    }
}
