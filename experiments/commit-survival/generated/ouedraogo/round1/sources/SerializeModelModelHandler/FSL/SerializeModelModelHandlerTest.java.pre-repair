package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.io.*;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /* ----------------------------------------------------------------------
     * Minimal concrete implementations of Context and StatusManager so that
     * the handler can be instantiated without using any Logback internals.
     * ---------------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The remaining methods of StatusManager are not needed for the tests.
        // Provide empty implementations to satisfy the compiler.
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public boolean add(Status status) { return false; }
    }

    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /* ----------------------------------------------------------------------
     * Subclass of the handler that captures the messages emitted via
     * addInfo / addWarn / addError so that the tests can assert on them.
     * ---------------------------------------------------------------------- */
    private static class TestableSerializeModelModelHandler extends SerializeModelModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableSerializeModelModelHandler(Context context) {
            super(context);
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

    /* ----------------------------------------------------------------------
     * Helper to create a ModelInterpretationContext with a given configurator
     * hint (may be null) and a top‑level model.
     * ---------------------------------------------------------------------- */
    private ModelInterpretationContext createMic(Context ctx, Object configuratorHint, Model topModel) {
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.setConfiguratorHint(configuratorHint);
        mic.setTopModel(topModel);
        return mic;
    }

    /* ----------------------------------------------------------------------
     * 1. Normal path – a SerializeModelModel with an explicit file name.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleSerializesModelWithExplicitFile() throws Exception {
        // Prepare a temporary file that will be used as the destination.
        File tempFile = File.createTempFile("model-", ".ser");
        // Ensure the file does not exist before the handler writes to it.
        assertTrue(tempFile.delete());

        // Build the model hierarchy.
        Model topModel = new Model();
        topModel.setTag("top");
        topModel.setLineNumber(42);
        topModel.addText("some body");

        SerializeModelModel serializeModelModel = new SerializeModelModel();
        serializeModelModel.setFile(tempFile.getAbsolutePath());

        // Context and MIC.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx, null, topModel);

        // Handler.
        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, serializeModelModel);

        // Verify that the file has been created.
        assertTrue("Serialized file should exist", tempFile.isFile());

        // Read the object back and verify basic properties.
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tempFile))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag should survive serialization", "top", deserialized.getTag());
            assertEquals("Line number should survive serialization", 42, deserialized.getLineNumber());
            assertEquals("Body text should survive serialization", "some body", deserialized.getBodyText());
        } finally {
            // Clean up.
            tempFile.delete();
        }

        // No warnings or errors should have been emitted.
        assertTrue(handler.warns.isEmpty());
        assertTrue(handler.errors.isEmpty());
        // An informational message about the serialization should be present.
        assertTrue(handler.infos.stream().anyMatch(m -> m.contains("Serializing model to file")));
    }

    /* ----------------------------------------------------------------------
     * 2. When the file attribute is null the handler must generate a default
     *    file name based on the timestamp pattern.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleUsesDefaultFileWhenFileIsNull() throws Exception {
        // The top model – a simple Model instance.
        Model topModel = new Model();
        topModel.setTag("defaultFileTest");

        // SerializeModelModel with no file attribute.
        SerializeModelModel serializeModelModel = new SerializeModelModel(); // file == null

        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx, null, topModel);

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, serializeModelModel);

        // Extract the generated file name from the info messages.
        Optional<String> maybeInfo = handler.infos.stream()
                .filter(m -> m.contains("using default file destination"))
                .findFirst();

        assertTrue("Info about default file should be present", maybeInfo.isPresent());
        String info = maybeInfo.get();

        // The message format is:
        // "For model serialization, using default file destination [logback-<timestamp>.xml]"
        int start = info.indexOf('[');
        int end = info.indexOf(']');
        assertTrue(start > 0 && end > start);
        String generatedFileName = info.substring(start + 1, end);
        File generatedFile = new File(generatedFileName);

        // Verify that the file exists and contains a serialized Model.
        assertTrue("Generated file should exist", generatedFile.isFile());

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(generatedFile))) {
            Object obj = ois.readObject();
            assertTrue(obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag must be preserved", "defaultFileTest", deserialized.getTag());
        } finally {
            generatedFile.delete();
        }

        // No warnings or errors expected.
        assertTrue(handler.warns.isEmpty());
        assertTrue(handler.errors.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 3. When the configurator hint is an instance of
     *    ch.qos.logback.classic.joran.SerializedModelConfigurator the handler
     *    must skip serialization.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Create a dummy class with the exact fully‑qualified name required.
        // This class lives inside the test source tree.
        class DummySerializedModelConfigurator {}
        // Put the dummy class into the expected package via a subclass.
        // The easiest way is to create an instance of a class whose name matches.
        // We achieve that by defining the class in the proper package below.
        // (The class definition is provided after the test class.)

        // Build the top model and SerializeModelModel.
        Model topModel = new Model();
        SerializeModelModel serializeModelModel = new SerializeModelModel();
        serializeModelModel.setFile("shouldNotBeCreated.ser");

        Context ctx = new SimpleContext();
        // Use the dummy hint instance.
        Object hint = new ch.qos.logback.classic.joran.SerializedModelConfigurator();
        ModelInterpretationContext mic = createMic(ctx, hint, topModel);

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, serializeModelModel);

        // Verify that a skip info message was logged.
        assertTrue(handler.infos.stream()
                .anyMatch(m -> m.contains("Skipping model serialization as calling configurator is already model based")));

        // No file should have been created.
        File shouldNotExist = new File("shouldNotBeCreated.ser");
        assertFalse("File must not be created when skipping", shouldNotExist.exists());

        // No warnings or errors.
        assertTrue(handler.warns.isEmpty());
        assertTrue(handler.errors.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 4. When the supplied model is NOT a SerializeModelModel the handler must
     *    emit a warning and do nothing.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleWarnsWhenModelIsNotSerializeModelModel() throws Exception {
        Model topModel = new Model();
        Model genericModel = new Model(); // not a SerializeModelModel

        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx, null, topModel);

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, genericModel);

        // Expect a specific warning.
        assertTrue(handler.warns.stream()
                .anyMatch(m -> m.contains("Model parameter is not of type SerializeModelModel")));

        // No file should be created.
        // (We have not set any file name, so there is nothing concrete to check.)

        // No errors.
        assertTrue(handler.errors.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 5. When the top model cannot be found the handler must warn.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandleWarnsWhenTopModelIsNull() throws Exception {
        SerializeModelModel serializeModelModel = new SerializeModelModel();
        serializeModelModel.setFile("unused.ser");

        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx, null, null); // top model is null

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, serializeModelModel);

        // Expect the specific warning about missing top model.
        assertTrue(handler.warns.stream()
                .anyMatch(m -> m.contains("Could not find top most model")));

        // No file should be created.
        File unused = new File("unused.ser");
        assertFalse(unused.exists());

        // No errors.
        assertTrue(handler.errors.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 6. Property substitution in the file attribute must be performed.
     * ---------------------------------------------------------------------- */
    @Test
    public void testHandlePerformsPropertySubstitution() throws Exception {
        // Temporary file path that will be referenced via a property.
        File tempFile = File.createTempFile("substitution-", ".ser");
        assertTrue(tempFile.delete());

        Model topModel = new Model();
        topModel.setTag("substitutionTest");

        SerializeModelModel serializeModelModel = new SerializeModelModel();
        serializeModelModel.setFile("${my.file}");

        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx, null, topModel);
        mic.addSubstitutionProperty("my.file", tempFile.getAbsolutePath());

        TestableSerializeModelModelHandler handler = new TestableSerializeModelModelHandler(ctx);
        handler.handle(mic, serializeModelModel);

        // Verify that the file was created at the substituted location.
        assertTrue("File after substitution should exist", tempFile.isFile());

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tempFile))) {
            Object obj = ois.readObject();
            assertTrue(obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag must survive", "substitutionTest", deserialized.getTag());
        } finally {
            tempFile.delete();
        }

        // No warnings or errors.
        assertTrue(handler.warns.isEmpty());
        assertTrue(handler.errors.isEmpty());
    }
}

/* ----------------------------------------------------------------------
 * Dummy class placed in the expected package so that its fully‑qualified
 * name matches the one used in the handler's configurator‑hint check.
 * ---------------------------------------------------------------------- */
package ch.qos.logback.classic.joran;
public class SerializedModelConfigurator {
    // Empty placeholder – the handler only checks the class name.
}
