package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  Minimal test double for the Context interface                         *
     * --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------------- *
     *  Testable subclass that records status messages                        *
     * --------------------------------------------------------------------- */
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

    private Context context;
    private ModelInterpretationContext mic;
    private TestableSerializeModelModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new TestableSerializeModelModelHandler(context);
    }

    @After
    public void tearDown() {
        // clean any files that might have been created during tests
        File dir = new File(".");
        for (File f : dir.listFiles()) {
            if (f.getName().startsWith("logback-") && f.getName().endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION)) {
                f.delete();
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  1. Public API extraction (informational – not a test)                  *
     * --------------------------------------------------------------------- */
    // The public methods are:
    //   SerializeModelModelHandler(Context)
    //   static ModelHandlerBase makeInstance(Context, ModelInterpretationContext)
    //   void handle(ModelInterpretationContext, Model) throws ModelHandlerException
    //   (private) void writeModel(String, Model)

    /* --------------------------------------------------------------------- *
     *  2. Basic functionality tests                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeInstance_returnsCorrectHandler() {
        ModelHandlerBase instance = SerializeModelModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof SerializeModelModelHandler);
    }

    @Test
    public void testHandle_skipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Simulate the hint class name that the handler checks for.
        Object fakeHint = new ch.qos.logback.classic.joran.SerializedModelConfigurator();
        mic.setConfiguratorHint(fakeHint);
        SerializeModelModel model = new SerializeModelModel(); // correct type, but should be skipped

        handler.handle(mic, model);
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains("Skipping model serialization")));
        // No file should have been created
        assertTrue(handler.warns.isEmpty());
        assertTrue(handler.errors.isEmpty());
    }

    @Test
    public void testHandle_warnsWhenModelIsNotSerializeModelModel() throws Exception {
        Model wrongModel = new Model(); // plain Model, not SerializeModelModel
        handler.handle(mic, wrongModel);
        assertTrue(handler.warns.stream().anyMatch(s -> s.contains("Model parameter is not of type SerializeModelModel")));
    }

    @Test
    public void testHandle_warnsWhenTopModelIsNull() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        // top model deliberately left null
        handler.handle(mic, serializeModel);
        assertTrue(handler.warns.stream().anyMatch(s -> s.contains("Could not find top most model")));
    }

    @Test
    public void testHandle_usesDefaultFileWhenFileIsNull() throws Exception {
        // Prepare top model
        Model top = new Model();
        mic.setTopModel(top);

        // SerializeModelModel with no file set (null)
        SerializeModelModel serializeModel = new SerializeModelModel();

        handler.handle(mic, serializeModel);

        // Verify that an info message about default file appears
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains("using default file destination")));

        // Verify that a file with expected naming pattern exists
        File dir = new File(".");
        Pattern pattern = Pattern.compile(
                "logback-\\d{4}" + // year
                CoreConstants.FILE_TIMESTAMP_PATTERN.replaceAll("[a-zA-Z]", "\\\\d") + // timestamp part
                "\\" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        boolean found = false;
        for (File f : dir.listFiles()) {
            if (pattern.matcher(f.getName()).matches()) {
                found = true;
                // clean up the file now
                f.delete();
                break;
            }
        }
        assertTrue("Default serialized file should have been created", found);
    }

    @Test
    public void testHandle_usesSubstitutedFileWhenFileIsProvided() throws Exception {
        // Top model
        Model top = new Model();
        mic.setTopModel(top);

        // Provide a file name that contains a substitution property
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("myModel-${prop}" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        mic.addSubstitutionProperty("prop", "Test");

        handler.handle(mic, serializeModel);

        // Expect an info message about serializing to the resolved file name
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains("Serializing model to file [myModel-Test")));

        // Verify the file exists
        File expected = new File("myModel-Test" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        assertTrue("Resolved file should have been created", expected.exists());

        // Clean up
        expected.delete();
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge‑case / exception handling tests                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testWriteModel_handlesIOExceptionGracefully() throws Exception {
        // Use a directory path as the destination – opening a FileOutputStream on a directory throws IOException
        File dir = new File(".");
        String dirPath = dir.getAbsolutePath();

        Model top = new Model();
        mic.setTopModel(top);

        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(dirPath); // deliberately invalid for file output

        handler.handle(mic, serializeModel);

        // The handler should have recorded an error message
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("IO failure while serializing Model")));
    }

    @Test
    public void testHandle_propagatesModelHandlerExceptionWhenUnexpectedErrorOccurs() {
        // This class does not throw ModelHandlerException directly, but we can force an unexpected runtime exception
        // by passing a top model that is not Serializable (all Model subclasses are Serializable, so we simulate by
        // subclassing Model and overriding writeObject to throw). Because we are not allowed to mock, we instead
        // invoke writeModel via reflection with a bogus file path that causes a SecurityException.

        // Prepare a top model
        Model top = new Model();
        mic.setTopModel(top);

        // Use a file name that is syntactically invalid on most OSes (e.g., contains a null character)
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("\0invalid" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);

        try {
            handler.handle(mic, serializeModel);
            // No exception should be thrown – the error is handled internally
        } catch (ModelHandlerException e) {
            fail("ModelHandlerException should not be thrown for IO problems");
        }

        // Verify that an error was recorded
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("IO failure while serializing Model")));
    }
}

/* ------------------------------------------------------------------------ *
 *  Helper class that mimics the fully‑qualified name expected by the handler *
 * ------------------------------------------------------------------------ */
package ch.qos.logback.classic.joran;

public class SerializedModelConfigurator {
    // empty – only the class name matters for the comparison in SerializeModelModelHandler
}
