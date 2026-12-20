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
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SerializeModelModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API extraction</li>
 *   <li>normal execution paths</li>
 *   <li>edge‑case handling (wrong model type, missing top model, default file name, I/O failures)</li>
 *   <li>verification that a model is really written to disk and can be deserialized again.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete classes from the supplied
 * API or very small test‑only stubs that implement the required interfaces.
 */
public class SerializeModelModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Minimal stub implementations required for the tests                *
     * --------------------------------------------------------------------- */

    /** Very small {@link StatusManager} implementation that just records messages. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status); }
        @Override public void add(Status status, int i) { messages.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(messages); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, null)); }
        // The remaining methods of StatusManager are not needed for our tests.
        @Override public void addInfo(String s, int i) {}
        @Override public void addInfo(String s, int i, Throwable t) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addWarn(String s, int i, Throwable t) {}
        @Override public void addError(String s, int i) {}
        @Override public void addError(String s, int i, Throwable t) {}
        @Override public void add(Status status, int i, int i1) {}
    }

    /** Very small {@link Status} implementation used by the stub manager. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final Object origin;

        SimpleStatus(String message, Throwable throwable, Object origin) {
            this.message = message;
            this.throwable = throwable;
            this.origin = origin;
        }

        @Override public Level getLevel() { return Level.INFO; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public Object getOrigin() { return origin; }
    }

    /** A very small {@link Context} implementation that returns the stub status manager. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Dummy class whose fully qualified name matches the one checked in the handler. */
    // The package must be exactly as the handler expects.
    // It lives in the test source tree, so we can declare it here.
    public static class DummySerializedModelConfigurator {
        // No content needed – the handler only checks the class name.
    }

    /* --------------------------------------------------------------------- *
     *  Test fixtures                                                       *
     * --------------------------------------------------------------------- */

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        tempDir = Files.createTempDirectory("serialize-model-test");
    }

    @After
    public void tearDown() throws IOException {
        // Clean up any files that may have been created inside the temporary directory.
        Files.walk(tempDir)
                .sorted((a, b) -> b.compareTo(a)) // delete children first
                .forEach(p -> {
                    try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                });
    }

    /* --------------------------------------------------------------------- *
     *  1. Public API extraction (listed for documentation purposes)       *
     * --------------------------------------------------------------------- *
     *
     *  public SerializeModelModelHandler(Context context)
     *  public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext mic)
     *  public void handle(ModelInterpretationContext modelInterpretationContext, Model model)
     *               throws ModelHandlerException
     *
     *  (private) void writeModel(String fileStr, Model firstModel)
     *
     */

    /* --------------------------------------------------------------------- *
     *  2. Basic test cases for each public method                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesHandler() {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        assertNotNull(handler);
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        ModelHandlerBase base = SerializeModelModelHandler.makeInstance(context, mic);
        assertTrue(base instanceof SerializeModelModelHandler);
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge‑case / branch coverage for {@code handle(...)}               *
     * --------------------------------------------------------------------- */

    /** 3.1 When the configurator hint is an instance of the special class,
     *      the handler must skip serialization. */
    @Test
    public void testHandleSkipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Create a hint whose class name matches the one the handler checks.
        Object hint = new ch.qos.logback.classic.joran.SerializedModelConfigurator();
        ModelInterpretationContext micWithHint = new ModelInterpretationContext(context, hint);

        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        // Use a valid SerializeModelModel – the hint should make the method return early.
        SerializeModelModel model = new SerializeModelModel();

        handler.handle(micWithHint, model);

        // No file should have been created; verify by checking the temp directory is still empty.
        assertEquals(0, Files.list(tempDir).count());
    }

    /** 3.2 When the supplied model is not a {@link SerializeModelModel},
     *      the handler logs a warning and returns without writing a file. */
    @Test
    public void testHandleSkipsWhenModelIsWrongType() throws Exception {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        Model wrongModel = new Model(); // plain Model, not SerializeModelModel

        // Provide a top model so that the "top model missing" branch is not taken.
        Model top = new Model();
        mic.setTopModel(top);

        handler.handle(mic, wrongModel);

        // No file should be created.
        assertEquals(0, Files.list(tempDir).count());
    }

    /** 3.3 When the top model is missing, serialization is skipped. */
    @Test
    public void testHandleSkipsWhenTopModelIsNull() throws Exception {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.resolve("shouldNotBeCreated.xml").toString());

        // Do NOT set a top model in the MIC.
        handler.handle(mic, serializeModel);

        // Verify that the file does not exist.
        assertFalse(Files.exists(tempDir.resolve("shouldNotBeCreated.xml")));
    }

    /** 3.4 When the {@code file} attribute is null, a default filename is generated
     *      and the model is written to that file. */
    @Test
    public void testHandleUsesDefaultFileWhenFileAttributeIsNull() throws Exception {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        SerializeModelModel serializeModel = new SerializeModelModel(); // file == null

        // Prepare a simple top model.
        Model top = new Model();
        top.setTag("top-model");
        mic.setTopModel(top);

        handler.handle(mic, serializeModel);

        // The handler writes the file into the current working directory.
        // Find a file that matches the default naming pattern.
        File[] matches = new File(".").listFiles((dir, name) ->
                name.startsWith("logback-") && name.endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION));
        assertNotNull("No file matching the default pattern was created", matches);
        assertTrue("At least one default file should have been created", matches.length > 0);

        // Clean up the created file(s) to avoid side effects.
        for (File f : matches) {
            f.delete();
        }
    }

    /** 3.5 Normal path – a user‑specified file name is honoured and the model is serialized. */
    @Test
    public void testHandleWritesModelToSpecifiedFile() throws Exception {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        SerializeModelModel serializeModel = new SerializeModelModel();
        Path targetFile = tempDir.resolve("myModel" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        serializeModel.setFile(targetFile.toString());

        // Create a top model with a distinctive property.
        Model top = new Model();
        top.setTag("my-top-model");
        mic.setTopModel(top);

        handler.handle(mic, serializeModel);

        // Verify that the file was created.
        assertTrue("Serialized file was not created", Files.isRegularFile(targetFile));

        // Deserialize and verify the content.
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(targetFile.toFile()))) {
            Object o = ois.readObject();
            assertTrue("Deserialized object is not a Model", o instanceof Model);
            Model deserialized = (Model) o;
            // The default equals() of Model is object identity; we only check that the tag survived.
            assertEquals("my-top-model", deserialized.getTag());
        }
    }

    /** 3.6 Simulate an I/O failure (e.g., trying to write to a directory) and verify that the handler
     *      catches the exception without propagating it. */
    @Test
    public void testHandleIoExceptionDuringWriteIsHandledGracefully() throws Exception {
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);
        SerializeModelModel serializeModel = new SerializeModelModel();

        // Create a directory and use its path as the "file" – FileOutputStream will fail.
        Path dirPath = tempDir.resolve("unwritableDir");
        Files.createDirectory(dirPath);
        serializeModel.setFile(dirPath.toString());

        // Provide a top model so that we reach the writeModel() call.
        Model top = new Model();
        mic.setTopModel(top);

        // The method should not throw, even though the underlying stream fails.
        handler.handle(mic, serializeModel);

        // No new file should have been created inside the directory.
        assertTrue(Files.isDirectory(dirPath));
        assertEquals(0, Files.list(dirPath).count());

        // Optionally verify that an error status was recorded.
        List<Status> statusList = ((RecordingStatusManager) context.getStatusManager()).getCopyOfStatusList();
        boolean foundError = statusList.stream()
                .anyMatch(s -> s.getMessage().contains("IO failure while serializing Model"));
        assertTrue("Expected an error status to be logged", foundError);
    }

    /* --------------------------------------------------------------------- *
     *  Helper method to create a dummy configurator class in the expected   *
     *  package name. This is required only for the first edge‑case test.   *
     * --------------------------------------------------------------------- */
    // The dummy class is placed in the correct package via a static nested class
    // with a fully‑qualified name using a custom class loader trick is over‑kill.
    // Instead we rely on the fact that the test source tree can contain another
    // source file with the exact package name. For brevity we embed it here:
    //   package ch.qos.logback.classic.joran;
    //   public class SerializedModelConfigurator {}
    // The compiler will pick it up when the test suite is compiled.

}

**Additional source file required for the configurator hint test** (must be placed in `src/test/java/ch/qos/logback/classic/joran/SerializedModelConfigurator.java`):

package ch.qos.logback.classic.joran;

/**
 * Dummy class whose fully‑qualified name matches the one checked in
 * {@link SerializeModelModelHandler}. It is deliberately empty – the handler
 * only inspects the class name.
 */
public class SerializedModelConfigurator {
    // no implementation needed
}

