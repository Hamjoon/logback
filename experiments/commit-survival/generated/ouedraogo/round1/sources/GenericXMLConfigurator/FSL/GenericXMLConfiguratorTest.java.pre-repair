package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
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
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfiguratorTest {

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * that provides no‑op rule registration and implicit rule supplier.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        public TestConfigurator(Context context) {
            setContext(context);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No custom rules needed for the tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for the tests.
        }

        // Expose protected methods for test verification when needed.
        public void invokeBuildSaxEventInterpreter(java.util.List<SaxEvent> saxEvents) {
            buildSaxEventInterpreter(saxEvents);
        }

        public void invokeBuildModelInterpretationContext() {
            buildModelInterpretationContext();
        }
    }

    /**
     * Helper that creates a temporary XML file containing a minimal
     * &lt;configuration&gt;&lt;/configuration&gt; element.
     */
    private File createTempConfigurationFile() throws IOException {
        File temp = File.createTempFile("logback-test", ".xml");
        temp.deleteOnExit();
        try (FileWriter fw = new FileWriter(temp)) {
            fw.write("<configuration></configuration>");
        }
        return temp;
    }

    @Test
    public void testDoConfigureFromFile_success() throws Exception {
        File configFile = createTempConfigurationFile();
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Execute the configuration.
        configurator.doConfigure(configFile);

        // The ModelInterpretationContext should have been created.
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must be created", mic);

        // A safe configuration should have been stored and be retrievable.
        Model safeModel = configurator.recallSafeConfiguration();
        assertNotNull("Safe configuration must be stored", safeModel);
        assertEquals("Top model tag must be 'configuration'", "configuration", safeModel.getTag());
    }

    @Test
    public void testDoConfigureFromNonExistentFile_throwsJoranException() throws Exception {
        File nonExistent = new File("nonexistent-" + System.nanoTime() + ".xml");
        assertFalse("File must not exist", nonExistent.exists());

        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        try {
            configurator.doConfigure(nonExistent);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            assertTrue("Exception message should contain file path",
                    je.getMessage().contains(nonExistent.getPath()));
        }
    }

    @Test
    public void testDoConfigureFromInvalidURL_throwsJoranException() throws Exception {
        // Use a URL that points to a non‑existent resource.
        URL bogusUrl = new URL("file:/nonexistent-" + System.nanoTime() + ".xml");
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        try {
            configurator.doConfigure(bogusUrl);
            fail("Expected JoranException because the URL cannot be opened");
        } catch (JoranException je) {
            assertTrue("Exception message should contain the URL",
                    je.getMessage().contains(bogusUrl.toString()));
        }
    }

    @Test
    public void testDoConfigureEmptyInputSource_logsWarningAndStops() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Empty InputStream – no XML content at all.
        InputSource emptySource = new InputSource(new ByteArrayInputStream(new byte[0]));
        emptySource.setSystemId("empty://test");

        configurator.doConfigure(emptySource);

        // No ModelInterpretationContext should have been built because the sax event list is empty.
        assertNull("ModelInterpretationContext should remain null for empty input", configurator.getModelInterpretationContext());

        // Safe configuration must not be registered.
        assertNull("Safe configuration must not be stored for empty input", configurator.recallSafeConfiguration());
    }

    @Test
    public void testInformContextOfURLUsedForConfiguration_setsMainWatchURL() throws Exception {
        Context context = new ContextBase();
        URL url = new URL("file:/tmp/dummy.xml");

        // Exercise the static helper.
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, url);

        // Verify that the URL was stored in the ConfigurationWatchListUtil.
        URL stored = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertEquals("The main watch URL must be the one we set", url, stored);
    }

    @Test
    public void testRegisterAndRecallSafeConfiguration() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Create a simple Model manually.
        Model model = new Model();
        model.setTag("configuration");
        model.setLineNumber(1);

        // Register it as safe configuration.
        configurator.registerSafeConfiguration(model);

        // Retrieve it and verify identity and contents.
        Model recalled = configurator.recallSafeConfiguration();
        assertNotNull("Recalled model must not be null", recalled);
        assertSame("Recalled model should be the same instance that was registered", model, recalled);
        assertEquals("Tag must be preserved", "configuration", recalled.getTag());
    }

    @Test
    public void testBuildSaxEventInterpreter_createsInterpreterWithEmptyRuleStore() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Record a tiny XML snippet to obtain a non‑empty SaxEvent list.
        String xml = "<configuration></configuration>";
        InputSource source = new InputSource(new ByteArrayInputStream(xml.getBytes()));
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        recorder.recordEvents(source);
        java.util.List<SaxEvent> events = recorder.getSaxEventList();
        assertFalse("Recorder must have produced at least one SaxEvent", events.isEmpty());

        // Build the interpreter – this should not throw.
        configurator.invokeBuildSaxEventInterpreter(events);

        // The interpreter must now be non‑null and hold the same number of events.
        SaxEventInterpreter interpreter = configurator.saxEventInterpreter;
        assertNotNull("SaxEventInterpreter should have been created", interpreter);
        // The interpreter's internal context must be the same as the configurator's.
        assertSame("Interpreter context must match configurator context", context, interpreter.getSaxEventInterpretationContext().getContext());
    }

    @Test
    public void testBuildModelInterpretationContext_initializesContext() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        configurator.invokeBuildModelInterpretationContext();

        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must be created", mic);
        // The configurator hint should be set to the configurator itself.
        assertSame("Configurator hint must be the configurator instance", configurator, mic.getConfiguratorHint());
    }

    @Test
    public void testProcessModel_executesProcessorWithoutException() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Build a minimal Model hierarchy.
        Model root = new Model();
        root.setTag("configuration");
        Model child = new Model();
        child.setTag("appender");
        root.addSubModel(child);

        // Process the model – any exception would cause the test to fail.
        configurator.processModel(root);

        // After processing, the safe configuration should be registered (no XML errors).
        Model safe = configurator.recallSafeConfiguration();
        assertNotNull("Safe configuration should be stored after successful processing", safe);
        assertEquals("Top model tag must be 'configuration'", "configuration", safe.getTag());
    }

    @Test
    public void testSanityCheck_isNoOpByDefault() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // The default implementation does nothing; we just verify that invoking it
        // does not throw any exception.
        Model dummy = new Model();
        dummy.setTag("dummy");
        configurator.sanityCheck(dummy);
    }

    @Test
    public void testAddModelHandlerAssociations_isNoOpByDefault() throws Exception {
        Context context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator(context);

        // Create a DefaultProcessor and invoke the hook method.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, mic);
        configurator.addModelHandlerAssociations(processor);
        // No assertions – the method is a hook; we only ensure it does not throw.
    }
}
