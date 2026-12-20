package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  --------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
    }

    /**
     *  Subclass of the handler that records messages instead of delegating to a
     *  {@link StatusManager}. This makes it easy to assert that the correct
     *  messages are produced for each execution path.
     */
    private static class RecordingHandler extends SerializeModelModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        RecordingHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private RecordingHandler handler;
    private File tempFile;          // file used for successful serialization
    private File tempDir;           // directory used to provoke an IO error

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new RecordingHandler(context);

        // a temporary file that will be used as a destination for the serialized model
        tempFile = File.createTempFile("model", ".ser");
        // delete it now – the handler will create it again
        assertTrue(tempFile.delete());

        // a temporary directory – using it as the destination file causes an IOException
        tempDir = Files.createTempDirectory("modelDir").toFile();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            tempDir.delete();
        }
    }

    /** --------------------------------------------------------------------
     *  1.  The supplied model is NOT a {@link SerializeModelModel}.
     *  --------------------------------------------------------------------
     */
    @Test
    public void handle_wrongModelType_warnsAndDoesNothing() throws Exception {
        Model genericModel = new Model();          // not a SerializeModelModel
        mic.setTopModel(new Model());              // a valid top model (won’t be used)

        handler.handle(mic, genericModel);

        assertTrue("A warning about the wrong model type must be recorded",
                handler.warns.stream().anyMatch(s -> s.contains("Model parameter is not of type SerializeModelModel")));
        assertTrue("No file must have been created", !tempFile.exists());
    }

    /** --------------------------------------------------------------------
     *  2.  The top model is missing – the handler must warn and stop.
     *  --------------------------------------------------------------------
     */
    @Test
    public void handle_missingTopModel_warnsAndDoesNothing() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.getAbsolutePath());

        // do NOT set a top model on the MIC
        handler.handle(mic, serializeModel);

        assertTrue("A warning about missing top model must be recorded",
                handler.warns.stream().anyMatch(s -> s.contains("Could not find top most model")));
        assertTrue("No file must have been created", !tempFile.exists());
    }

    /** --------------------------------------------------------------------
     *  3.  Normal path – explicit file name, model is serialized correctly.
     *  --------------------------------------------------------------------
     */
    @Test
    public void handle_validModel_serializesToFile() throws Exception {
        // Prepare the model that will be written
        Model topModel = new Model();
        topModel.setTag("top");
        mic.setTopModel(topModel);

        // Prepare the SerializeModelModel that tells the handler where to write
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.getAbsolutePath());

        handler.handle(mic, serializeModel);

        // Verify that the file now exists
        assertTrue("The serialization file must have been created", tempFile.isFile());

        // Verify that the file contains a serialized Model instance
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tempFile))) {
            Object obj = ois.readObject();
            assertNotNull("Deserialized object must not be null", obj);
            assertTrue("Deserialized object must be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            // The deserialized model should have the same tag we set on the top model
            assertEquals("Tag must be preserved through serialization", "top", deserialized.getTag());
        }

        // An informational message about the file destination should have been recorded
        assertTrue("An info message about the destination file must be present",
                handler.infos.stream().anyMatch(s -> s.contains(tempFile.getAbsolutePath())));
    }

    /** --------------------------------------------------------------------
     *  4.  The destination is a directory – writing must fail and an error logged.
     *  --------------------------------------------------------------------
     */
    @Test
    public void writeModel_directoryPath_logsError() throws Exception {
        Model topModel = new Model();
        mic.setTopModel(topModel);

        SerializeModelModel serializeModel = new SerializeModelModel();
        // point to a directory (tempDir) – this will cause FileOutputStream to throw an IOException
        serializeModel.setFile(tempDir.getAbsolutePath());

        handler.handle(mic, serializeModel);

        // Expect an error message about IO failure
        assertTrue("An error about IO failure must be logged",
                handler.errors.stream().anyMatch(s -> s.contains("IO failure while serializing Model")));

        // No new file should have been created inside the directory
        File[] filesInsideDir = tempDir.listFiles();
        assertNotNull(filesInsideDir);
        assertEquals("Directory should remain empty (no file created)", 0, filesInsideDir.length);
    }

    /** --------------------------------------------------------------------
     *  5.  When no explicit file name is supplied the handler must generate a default
     *     name that follows the pattern “logback‑<timestamp><extension>”.
     *  --------------------------------------------------------------------
     */
    @Test
    public void handle_nullFile_generatesDefaultFileName() throws Exception {
        Model topModel = new Model();
        mic.setTopModel(topModel);

        SerializeModelModel serializeModel = new SerializeModelModel(); // file stays null

        handler.handle(mic, serializeModel);

        // Find the info message that contains the generated file name
        Optional<String> optMsg = handler.infos.stream()
                .filter(s -> s.contains("using default file destination"))
                .findFirst();

        assertTrue("An info message with the generated file name must be present", optMsg.isPresent());

        // Extract the file name from the message
        String generatedFileName = optMsg.get().replaceAll(".*\\[([^\\]]+)\\].*", "$1");
        File generatedFile = new File(generatedFileName);
        try {
            assertTrue("Generated file must exist after handling", generatedFile.isFile());

            // Basic sanity check on the name pattern
            assertTrue("File name must start with 'logback-'", generatedFileName.startsWith("logback-"));
            assertTrue("File name must end with the model config extension",
                    generatedFileName.endsWith(ch.qos.logback.core.CoreConstants.MODEL_CONFIG_FILE_EXTENSION));
        } finally {
            // Clean up the generated file
            if (generatedFile.exists()) {
                generatedFile.delete();
            }
        }
    }
}
