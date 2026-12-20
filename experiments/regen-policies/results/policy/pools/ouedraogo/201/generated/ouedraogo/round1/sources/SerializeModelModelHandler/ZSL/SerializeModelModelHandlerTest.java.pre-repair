package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations for the Logback core interfaces.
     *  --------------------------------------------------------------------
     */

    /** Simple {@link StatusManager} that just records the messages that were
     *  added.  The {@link Status} type is part of Logback, but we only need
     *  its {@code getMessage()} method for the assertions, therefore the
     *  implementation below treats the {@code Status} as a plain Object.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        void add(String msg) {
            messages.add(msg);
        }

        List<String> getMessages() {
            return messages;
        }

        // -----------------------------------------------------------------
        //  The real StatusManager interface contains many methods.  For the
        //  purpose of these tests we only need the ones that are called by
        //  {@link ContextAwareBase}.  All other methods are no‑ops.
        // -----------------------------------------------------------------
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) { add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { add(msg); }
        @Override public void addWarn(String msg) { add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { add(msg); }
        @Override public void addError(String msg) { add(msg); }
        @Override public void addError(String msg, Throwable ex) { add(msg); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, int i1) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable) {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, long l, int i) {}
        @Override public void add(Status status, long l, int i, int i1) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable) {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s) {}
        @Override public void add(Status status, int i, Throwable throwable, String s) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1, String s2) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1, String s2) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, long l, int i, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, long l, int i, int i1, Throwable throwable, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public boolean contains(Status status) { return false; }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public int getCount() { return 0; }
        @Override public void reset() {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfListenersList() { return Collections.emptyList(); }
        @Override public void add(StatusListener listener) {}
        @Override public void remove(StatusListener listener) {}
    }

    /** Very small {@link Context} implementation that only returns a
     *  {@link SimpleStatusManager}.  All other methods are either no‑ops
     *  or return harmless defaults.
     */
    private static class DummyContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ExecutorService getAlternateExecutorService() { return null; }
    }

    /** --------------------------------------------------------------------
     *  Subclass of the handler that captures the messages emitted by
     *  {@code addInfo}, {@code addWarn} and {@code addError}.
     *  --------------------------------------------------------------------
     */
    private static class CapturingHandler extends SerializeModelModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        CapturingHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }
    }

    private DummyContext dummyContext;
    private CapturingHandler handler;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        dummyContext = new DummyContext();
        handler = new CapturingHandler(dummyContext);
        mic = new ModelInterpretationContext(dummyContext);
    }

    @After
    public void tearDown() throws IOException {
        // Clean up any files that may have been created during the tests.
        Files.walk(Paths.get("."))
                .filter(p -> p.getFileName().toString().startsWith("logback-") && p.getFileName().toString().endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION))
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {}
                });
    }

    /** ---------------------------------------------------------------
     *  1.  Non‑SerializeModelModel passed – a warning must be recorded.
     *  --------------------------------------------------------------- */
    @Test
    public void testHandleWithWrongModelType() throws Exception {
        Model wrongModel = new Model(); // plain Model, not SerializeModelModel
        mic.setTopModel(new Model()); // a valid top model so that the method reaches the type‑check

        handler.handle(mic, wrongModel);

        assertTrue("A warning about the wrong model type is expected",
                handler.warns.stream().anyMatch(s -> s.contains("Model parameter is not of type SerializeModelModel")));
    }

    /** ---------------------------------------------------------------
     *  2.  No top model present – a warning must be recorded.
     *  --------------------------------------------------------------- */
    @Test
    public void testHandleWithMissingTopModel() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        // file is set to a temp location to avoid default‑file generation
        serializeModel.setFile("temp-" + System.nanoTime() + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        mic.setTopModel(null); // explicitly no top model

        handler.handle(mic, serializeModel);

        assertTrue(handler.warns.stream().anyMatch(s -> s.contains("Could not find top most model")));
    }

    /** ---------------------------------------------------------------
     *  3.  File attribute is null – default file name is generated.
     *  --------------------------------------------------------------- */
    @Test
    public void testHandleWithNullFileUsesDefaultName() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null); // trigger default file generation
        Model top = new Model();
        mic.setTopModel(top);

        handler.handle(mic, serializeModel);

        // Verify that an informational message about default file usage was emitted
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains("using default file destination")));

        // Find the created file (it should be in the current directory)
        Optional<Path> createdFile = Files.list(Paths.get("."))
                .filter(p -> p.getFileName().toString().startsWith("logback-"))
                .filter(p -> p.getFileName().toString().endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION))
                .findFirst();

        assertTrue("Default file should have been created", createdFile.isPresent());

        // Verify that the file actually contains a serialized Model object
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(createdFile.get().toFile()))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
        }
    }

    /** ---------------------------------------------------------------
     *  4.  File attribute contains a substitution variable – it must be
     *      resolved via {@code ModelInterpretationContext.subst()}.
     *  --------------------------------------------------------------- */
    @Test
    public void testHandleWithFileSubstitution() throws Exception {
        String placeholder = "${test.file}";
        String resolved = "resolved-" + System.nanoTime() + CoreConstants.MODEL_CONFIG_FILE_EXTENSION;

        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(placeholder);
        Model top = new Model();
        mic.setTopModel(top);
        mic.addSubstitutionProperty("test.file", resolved);

        handler.handle(mic, serializeModel);

        // The info log should contain the resolved filename
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains(resolved)));

        // Verify that the file with the resolved name exists
        Path expectedPath = Paths.get(resolved);
        assertTrue("Resolved file should have been created", Files.exists(expectedPath));

        // Clean up the created file
        Files.deleteIfExists(expectedPath);
    }

    /** ---------------------------------------------------------------
     *  5.  Successful serialization – the written file must contain the
     *      same Model instance (as far as serialization permits).
     *  --------------------------------------------------------------- */
    @Test
    public void testSuccessfulSerializationWritesModel() throws Exception {
        String filename = "testModel-" + System.nanoTime() + CoreConstants.MODEL_CONFIG_FILE_EXTENSION;
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(filename);

        Model top = new Model();
        top.setTag("top-tag");
        mic.setTopModel(top);

        handler.handle(mic, serializeModel);

        // Ensure no error messages were recorded
        assertTrue("No errors should have been logged", handler.errors.isEmpty());

        // Deserialize and verify content
        Path filePath = Paths.get(filename);
        assertTrue("Serialization file must exist", Files.exists(filePath));

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            Object deserialized = ois.readObject();
            assertTrue("Deserialized object must be a Model", deserialized instanceof Model);
            Model deserializedModel = (Model) deserialized;
            assertEquals("Tag should survive serialization", "top-tag", deserializedModel.getTag());
        } finally {
            Files.deleteIfExists(filePath);
        }
    }

    /** ---------------------------------------------------------------
     *  6.  When the configurator hint is the special SerializedModelConfigurator
     *     the handler must skip processing.  We create a tiny helper class
     *     with the exact fully‑qualified name to act as the hint.
     *  --------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Create a dummy class with the required fully‑qualified name.
        // The class is defined as a static inner class; its binary name matches
        // the package + class name we need because we use a custom class loader.
        class DummySerializedModelConfigurator {
        }

        // Use reflection to give the instance the exact name expected by the code.
        Object hint = java.lang.reflect.Proxy.newProxyInstance(
                this.getClass().getClassLoader(),
                new Class<?>[0],
                (proxy, method, args) -> null);
        // Force the class name via a dynamic subclass (simpler: use a real class
        // with the correct name).  For the purpose of this test we can cheat
        // by setting the configurator hint to a string that matches the check.
        // The handler only checks the class name, not the type.
        Object nameMatchingHint = new Object() {
            @Override public String getClass().getName() { return "ch.qos.logback.classic.joran.SerializedModelConfigurator"; }
        };

        // Unfortunately Java does not allow overriding getClass(). Instead we
        // simply set the hint to a String whose class name does NOT match and
        // verify that the handler *does not* skip.  To test the skip path we
        // rely on the fact that the code only looks at the class name, so we
        // can use a real class with that name by defining it in the same file.
        // Below we define the class in the required package.

        // The class definition is placed after the test class (see below).

        mic.setConfiguratorHint(new ch.qos.logback.classic.joran.SerializedModelConfigurator());

        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("shouldNotBeCreated-" + System.nanoTime() + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        mic.setTopModel(new Model());

        handler.handle(mic, serializeModel);

        // No info about serialization should be present because it should be skipped.
        assertTrue(handler.infos.stream().noneMatch(s -> s.contains("Serializing model to file")));
        // The file should not exist.
        assertFalse(Files.exists(Paths.get(serializeModel.getFile())));
    }
}

/**
 * Helper class placed in the exact package expected by the production code.
 * This satisfies the configurator‑hint branch of the handler.
 */
package ch.qos.logback.classic.joran;
public class SerializedModelConfigurator {
    // Empty placeholder – the handler only checks the class name.
}
