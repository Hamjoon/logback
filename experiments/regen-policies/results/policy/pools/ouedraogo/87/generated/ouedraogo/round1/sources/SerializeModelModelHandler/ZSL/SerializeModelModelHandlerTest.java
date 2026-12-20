package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Simple test implementation of {@link Context}. Only the methods required
     *  for the tests are implemented; everything else returns {@code null}
     *  or a harmless default.
     *  -------------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // --------------------------------------------------------------------
        // The rest of the Context API is not needed for the unit‑tests.
        // --------------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link StatusManager} implementation that records every
     *  {@link Status} object it receives.  The {@link #getMessages()} method
     *  returns the textual representation of each recorded status – this is
     *  enough for the assertions performed in the test suite.
     *  -------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) {
            statusList.add(status);
        }

        // The default implementations of the convenience methods delegate to
        // {@link #add(Status)} – we simply create a tiny {@link SimpleStatus}
        // instance that stores the supplied message.
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }

        // The remaining methods of the interface are not required for the
        // tests – they are supplied with trivial implementations.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void clear() { statusList.clear(); }

        /** Returns the textual messages of all recorded {@link Status} objects. */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statusList) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /** -----------------------------------------------------------------------
     *  Very small {@link Status} implementation used by {@link SimpleStatusManager}.
     *  -------------------------------------------------------------------- */
    private static class SimpleStatus implements Status {

        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public Object getOrigin() { return null; }
        @Override public void setOrigin(Object origin) {}
        @Override public String toString() { return "[" + level + "] " + message; }
    }

    /** -----------------------------------------------------------------------
     *  A concrete subclass of {@link SerializeModelModelHandler} that overrides
     *  {@link SerializeModelModelHandler#writeModel(String, Model)} so that the
     *  method does **not** perform any I/O.  The overridden method simply records
     *  the arguments it receives – this makes it possible to assert the exact
     *  file name that the handler decides to use.
     *  -------------------------------------------------------------------- */
    private static class TestableSerializeModelModelHandler extends SerializeModelModelHandler {

        String capturedFileName = null;
        Model capturedModel = null;

        TestableSerializeModelModelHandler(Context context) {
            super(context);
        }

        @Override
        protected void writeModel(String fileStr, Model firstModel) {
            // Record arguments – no file system activity.
            this.capturedFileName = fileStr;
            this.capturedModel = firstModel;
        }
    }

    private TestContext testContext;
    private ModelInterpretationContext mic;
    private Path tempDir;

    @Before
    public void setUp() throws Exception {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
        tempDir = Files.createTempDirectory("smmh-test");
    }

    @After
    public void tearDown() throws Exception {
        // Clean up any files that may have been created during the tests.
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /** --------------------------------------------------------------
     *  1. The handler must ignore processing when the configurator hint
     *     indicates that the caller is already a serialized‑model
     *     configurator.
     *  -------------------------------------------------------------- */
    @Test
    public void testSkipWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Create a dummy class whose fully‑qualified name matches the one
        // checked by the handler.
        class DummySerializedModelConfigurator {}
        // Place the dummy instance into a MIC that pretends to be created
        // with a configurator hint.
        ModelInterpretationContext micWithHint = new ModelInterpretationContext(testContext, new DummySerializedModelConfigurator());

        SerializeModelModelHandler handler = new SerializeModelModelHandler(testContext);
        // Use a proper SerializeModelModel – the handler would normally try to
        // write a file, but the configurator hint should make it return early.
        SerializeModelModel model = new SerializeModelModel();

        // No top model is required because the early‑return path does not
        // consult it.
        handler.handle(micWithHint, model);

        // Verify that no file was written – the only way to know is that the
        // status manager did **not** receive an "Serializing model to file"
        // info message.  Our SimpleStatusManager records all messages, so we
        // simply assert that the list is empty.
        List<String> msgs = ((SimpleStatusManager) testContext.getStatusManager()).getMessages();
        assertTrue("No status messages should have been recorded when the configurator hint skips processing", msgs.isEmpty());
    }

    /** --------------------------------------------------------------
     *  2. If the supplied model is *not* a {@link SerializeModelModel},
     *     the handler must emit a warning and abort.
     *  -------------------------------------------------------------- */
    @Test
    public void testWarnWhenModelIsNotSerializeModelModel() throws Exception {
        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(testContext);
        // Provide a generic Model instance (not a SerializeModelModel)
        Model genericModel = new Model();
        // Set a top model so that the handler would have been able to write
        // something if the type check had passed.
        mic.setTopModel(new Model());

        handler.handle(mic, genericModel);

        // The overridden writeModel must not have been invoked.
        assertNull("writeModel should not be called when model type is wrong", handler.capturedFileName);
        // Verify that a warning was recorded.
        List<String> msgs = ((SimpleStatusManager) testContext.getStatusManager()).getMessages();
        assertTrue("A warning about the wrong model type must be present",
                msgs.stream().anyMatch(m -> m.contains("Model parameter is not of type SerializeModelModel")));
    }

    /** --------------------------------------------------------------
     *  3. When the top model cannot be located, the handler must warn and
     *     stop processing.
     *  -------------------------------------------------------------- */
    @Test
    public void testWarnWhenTopModelIsNull() throws Exception {
        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(testContext);
        SerializeModelModel model = new SerializeModelModel(); // file = null -> default handling
        // Explicitly leave the top model null
        mic.setTopModel(null);

        handler.handle(mic, model);

        // No writeModel invocation expected
        assertNull("writeModel must not be called when top model is null", handler.capturedFileName);
        // Verify warning
        List<String> msgs = ((SimpleStatusManager) testContext.getStatusManager()).getMessages();
        assertTrue("A warning about missing top model must be present",
                msgs.stream().anyMatch(m -> m.contains("Could not find top most model")));
    }

    /** --------------------------------------------------------------
     *  4. When the {@link SerializeModelModel} does not specify a file,
     *     the handler must generate a default file name that follows the
     *     pattern defined by {@link CoreConstants#FILE_TIMESTAMP_PATTERN}
     *     and {@link CoreConstants#MODEL_CONFIG_FILE_EXTENSION}.
     *  -------------------------------------------------------------- */
    @Test
    public void testDefaultFileNameGeneration() throws Exception {
        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(testContext);
        SerializeModelModel model = new SerializeModelModel(); // file == null
        mic.setTopModel(new Model());

        handler.handle(mic, model);

        assertNotNull("writeModel should have been invoked", handler.capturedFileName);
        // The generated name must start with the prefix "logback-"
        assertTrue("Default file name must start with 'logback-'", handler.capturedFileName.startsWith("logback-"));
        // It must end with the model‑config file extension (e.g. ".xml")
        assertTrue("Default file name must end with the model config extension",
                handler.capturedFileName.endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION));

        // Verify that the timestamp part conforms to the expected pattern.
        // Extract the timestamp between the prefix and the suffix.
        String timestampPart = handler.capturedFileName.substring(
                "logback-".length(),
                handler.capturedFileName.length() - CoreConstants.MODEL_CONFIG_FILE_EXTENSION.length());

        // Attempt to parse the timestamp using the same formatter – if parsing
        // succeeds, the format is correct.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(CoreConstants.FILE_TIMESTAMP_PATTERN);
        // The formatter works with Instant via LocalDateTime; we just check that it
        // does not throw an exception.
        assertNotNull("Timestamp part must be parsable", formatter.parse(timestampPart));
    }

    /** --------------------------------------------------------------
     *  5. When a file name is supplied, the handler must honour it and,
     *     after property substitution, pass the resolved name to
     *     {@code writeModel}.
     *  -------------------------------------------------------------- */
    @Test
    public void testFileNameWithSubstitution() throws Exception {
        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(testContext);
        SerializeModelModel model = new SerializeModelModel();
        // Use a placeholder that will be substituted via the MIC.
        model.setFile("${myFile}");
        mic.addSubstitutionProperty("myFile", "resolvedModel.ser");
        mic.setTopModel(new Model());

        handler.handle(mic, model);

        assertNotNull("writeModel must have been called", handler.capturedFileName);
        assertEquals("The file name after substitution must be the resolved value",
                "resolvedModel.ser", handler.capturedFileName);
    }

    /** --------------------------------------------------------------
     *  6. If an I/O error occurs while writing the model (e.g. the target
     *     path points to a directory), the handler must log an error.
     *  -------------------------------------------------------------- */
    @Test
    public void testWriteModelIoFailureLogsError() throws Exception {
        // Use the real handler (no overriding) so that the actual I/O path is
        // exercised.
        SerializeModelModelHandler handler = new SerializeModelModelHandler(testContext);
        SerializeModelModel model = new SerializeModelModel();
        // Point to the temporary directory itself – attempting to open a
        // FileOutputStream on a directory triggers an IOException.
        model.setFile(tempDir.toString());
        mic.setTopModel(new Model());

        handler.handle(mic, model);

        // The status manager must contain an error message about the I/O
        // failure.
        List<String> msgs = ((SimpleStatusManager) testContext.getStatusManager()).getMessages();
        boolean found = msgs.stream().anyMatch(m -> m.contains("IO failure while serializing Model"));
        assertTrue("An error status about the I/O failure must have been recorded", found);
    }
}
