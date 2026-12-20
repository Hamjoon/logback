package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}. Only the methods that
     *  are required by the code under test are implemented.
     * -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private Context context;
    private ModelInterpretationContext mic;
    private SerializeModelModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new SerializeModelModelHandler(context);
    }

    @After
    public void tearDown() {
        // clean any files that might have been created during a test
        File cwd = new File(".");
        for (File f : cwd.listFiles()) {
            if (f.getName().startsWith("logback-") && f.getName().endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION)) {
                f.delete();
            }
            if (f.getName().endsWith(".ser")) {
                f.delete();
            }
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Verify that a model that is **not** an instance of
     *      {@link SerializeModelModel} is ignored.
     * -------------------------------------------------------------------- */
    @Test
    public void handle_nonSerializeModel_ignored() throws Exception {
        Model notSerializeModel = new Model();   // plain Model, not SerializeModelModel
        mic.setTopModel(new Model());            // a valid top model, should not be used
        handler.handle(mic, notSerializeModel);
        // Nothing to assert besides the fact that no exception is thrown.
        // The method should simply return after issuing a warning.
    }

    /** --------------------------------------------------------------------
     *  2.  When the top model is missing, the handler must skip serialization.
     * -------------------------------------------------------------------- */
    @Test
    public void handle_missingTopModel_ignored() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("shouldNotBeCreated.ser");
        // intentionally do **not** call mic.setTopModel(...)
        handler.handle(mic, serializeModel);
        File f = new File("shouldNotBeCreated.ser");
        assertFalse("File must not be created when top model is null", f.exists());
    }

    /** --------------------------------------------------------------------
     *  3.  Normal path – a file name is supplied and variable substitution is
     *      performed before serialization.
     * -------------------------------------------------------------------- */
    @Test
    public void handle_fileWithSubstitution_successfulSerialization() throws Exception {
        // prepare the model that tells the handler which file to use
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("${dest}.ser");

        // define the substitution property
        mic.addSubstitutionProperty("dest", "tempModelFile");

        // set a simple top model that will be serialized
        Model topModel = new Model();
        topModel.setTag("top");
        mic.setTopModel(topModel);

        // invoke the handler
        handler.handle(mic, serializeModel);

        // verify that the expected file exists
        File expected = new File("tempModelFile.ser");
        assertTrue("Serialized file should exist", expected.exists());

        // read the object back and verify it is the same (tag equality is enough)
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(expected))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object must be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag must survive the serialization round‑trip", "top", deserialized.getTag());
        }
    }

    /** --------------------------------------------------------------------
     *  4.  When the file attribute is **null**, the handler generates a default
     *      name based on the current timestamp.  The test verifies that a file
     *      matching the expected pattern is created and can be deserialized.
     * -------------------------------------------------------------------- */
    @Test
    public void handle_nullFile_usesDefaultFileName() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null);   // trigger default‑file logic

        Model topModel = new Model();
        topModel.setTag("defaultFileTest");
        mic.setTopModel(topModel);

        // capture the current timestamp pattern to locate the file later
        DateTimeFormatter dft = DateTimeFormatter.ofPattern(CoreConstants.FILE_TIMESTAMP_PATTERN);
        String nowStamp = dft.format(Instant.now());

        // invoke handler – it will write to a file named like
        // "logback-<timestamp>.xml" (the extension is defined in CoreConstants)
        handler.handle(mic, serializeModel);

        // locate the created file (there should be exactly one matching file)
        Pattern pattern = Pattern.compile("^logback-.*\\" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION + "$");
        File cwd = new File(".");
        File[] matches = cwd.listFiles((dir, name) -> pattern.matcher(name).matches());

        assertNotNull("File list must not be null", matches);
        assertEquals("Exactly one default file should have been created", 1, matches.length);
        File generated = matches[0];
        assertTrue("Generated file must exist", generated.isFile());

        // deserialize and verify contents
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(generated))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object must be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag must survive serialization", "defaultFileTest", deserialized.getTag());
        }
    }

    /** --------------------------------------------------------------------
     *  5.  Edge case – a configurator hint of the exact class name that the
     *      handler checks for should cause an early return (no file written).
     *      We emulate the class name by using a custom class whose fully‑qualified
     *      name equals the expected string.
     * -------------------------------------------------------------------- */
    @Test
    public void handle_configuratorHintSkipsSerialization() throws Exception {
        // Create a dummy class whose name matches the expected fully‑qualified name.
        // Because we cannot define a class with that package name here, we use a
        // proxy object and rely on getClass().getName() returning the required string.
        Object fakeHint = new Object() {
            @Override public Class<?> getClass() {
                // Return a synthetic Class object whose name matches the constant.
                return new Class<Object>() {
                    @Override public String getName() {
                        return "ch.qos.logback.classic.joran.SerializedModelConfigurator";
                    }
                };
            }
        };
        // set the hint in the MIC
        mic = new ModelInterpretationContext(context, fakeHint);
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile("shouldNotBeWritten.ser");
        mic.setTopModel(new Model()); // even though top model exists, it must be ignored

        handler.handle(mic, serializeModel);

        File f = new File("shouldNotBeWritten.ser");
        assertFalse("File must not be created when configurator hint matches", f.exists());
    }

    /** --------------------------------------------------------------------
     *  6.  Verify that the static factory method returns a correctly typed instance.
     * -------------------------------------------------------------------- */
    @Test
    public void makeInstance_returnsHandler() {
        ModelHandlerBase instance = SerializeModelModelHandler.makeInstance(context, mic);
        assertNotNull("Factory must not return null", instance);
        assertTrue("Factory must return a SerializeModelModelHandler", instance instanceof SerializeModelModelHandler);
    }
}
