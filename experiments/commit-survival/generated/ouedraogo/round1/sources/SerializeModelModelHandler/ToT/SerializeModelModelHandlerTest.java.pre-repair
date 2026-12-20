package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SerializeModelModelHandler}.
 *
 * The tests exercise the various early‑exit conditions of {@code handle(...)} as well
 * as the normal serialization path and the error handling path when the underlying
 * {@code FileOutputStream} cannot be created.
 *
 * A small concrete subclass of {@link SerializeModelModelHandler} is used to capture
 * the messages that would normally be sent to the {@link ch.qos.logback.core.spi.StatusManager}
 * (via {@code addInfo}, {@code addWarn}, {@code addError}).  This avoids the need for a
 * real {@link Context} implementation while still allowing us to verify that the
 * correct log messages are produced.
 */
public class SerializeModelModelHandlerTest {

    /** Temporary file used by the successful‑serialization test. */
    private File tempFile;

    /** Temporary directory used to provoke an {@code IOException}. */
    private File tempDir;

    /** Handler subclass that records log messages instead of delegating to a real Context. */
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

    @Before
    public void setUp() throws IOException {
        // Create a temporary file that will be used as the explicit destination for serialization.
        tempFile = File.createTempFile("serialize-test-", CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
        // Delete it now – the handler is expected to create it.
        assertTrue(tempFile.delete());

        // Create a temporary directory that will be used to trigger an IOException
        // (attempting to open a FileOutputStream on a directory fails).
        tempDir = Files.createTempDirectory("serialize-dir-").toFile();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            // delete recursively
            deleteRecursively(tempDir);
        }
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Verify that a model that is *not* an instance of {@link SerializeModelModel}
     * causes a warning and that no file is created.
     */
    @Test
    public void testHandle_NonSerializeModelModel_ShouldWarnAndSkip() throws Exception {
        RecordingHandler handler = new RecordingHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        // a generic Model (not SerializeModelModel)
        Model genericModel = new Model();

        // set a top model – it should never be consulted because we exit early
        Model top = new Model();
        mic.setTopModel(top);

        handler.handle(mic, genericModel);

        assertTrue("A warning should have been recorded", handler.warns.stream()
                .anyMatch(m -> m.contains("Model parameter is not of type SerializeModelModel")));
        // No error or info messages should be recorded
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.infos.isEmpty());
    }

    /**
     * Verify that when the {@link ModelInterpretationContext} does not contain a
     * top model, the handler logs a warning and does not attempt to write a file.
     */
    @Test
    public void testHandle_NullTopModel_ShouldWarnAndSkip() throws Exception {
        RecordingHandler handler = new RecordingHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.getAbsolutePath());

        // Explicitly leave top model as null
        mic.setTopModel(null);

        handler.handle(mic, serializeModel);

        assertTrue("A warning about missing top model should be recorded",
                handler.warns.stream().anyMatch(m -> m.contains("Could not find top most model")));
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.infos.isEmpty());

        assertFalse("File must not have been created", tempFile.exists());
    }

    /**
     * Normal path: a {@link SerializeModelModel} with an explicit file name.
     * The test checks that the file is created and that the serialized object
     * can be read back and is equal (by class) to the original top model.
     */
    @Test
    public void testHandle_WithExplicitFile_ShouldSerializeSuccessfully() throws Exception {
        RecordingHandler handler = new RecordingHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.getAbsolutePath());

        // Prepare a simple top model with a tag so we can recognise it after deserialization.
        Model topModel = new Model();
        topModel.setTag("TOP-MODEL");
        mic.setTopModel(topModel);

        handler.handle(mic, serializeModel);

        // Verify log messages
        assertTrue(handler.infos.stream().anyMatch(m -> m.contains("Serializing model to file")));
        assertTrue(handler.errors.isEmpty());

        // Verify that the file now exists
        assertTrue("Serialized file should exist", tempFile.isFile());

        // Read the object back and verify its type and tag.
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tempFile))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("TOP-MODEL", deserialized.getTag());
        }
    }

    /**
     * Error path: the destination points to a directory, which makes {@code
     * new FileOutputStream(dir)} throw an {@link IOException}. The handler must
     * catch the exception and log an error message.
     */
    @Test
    public void testHandle_WhenFileOutputFails_ShouldLogError() throws Exception {
        RecordingHandler handler = new RecordingHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        SerializeModelModel serializeModel = new SerializeModelModel();

        // Use the temporary directory (not a regular file) as the target.
        serializeModel.setFile(tempDir.getAbsolutePath());

        // Provide a valid top model – it will be ignored because of the I/O failure.
        Model topModel = new Model();
        mic.setTopModel(topModel);

        handler.handle(mic, serializeModel);

        // Expect an error message about IO failure.
        assertTrue("An error about IO failure should have been logged",
                handler.errors.stream().anyMatch(m -> m.contains("IO failure while serializing Model")));

        // No file should have been created (the directory already exists).
        // The test merely ensures that the handler did not silently succeed.
    }

    /**
     * Verify that when a configurator hint of the exact class name
     * {@code ch.qos.logback.classic.joran.SerializedModelConfigurator} is present,
     * the handler skips serialization and logs an informational message.
     *
     * Because we are not allowed to create a class with that fully‑qualified name,
     * we use a simple proxy object whose class name is set via a custom class loader.
     * The proxy class is created dynamically and its name matches the expected string.
     */
    @Test
    public void testHandle_WithSerializedModelConfiguratorHint_ShouldSkip() throws Exception {
        // Dynamically create a class whose canonical name matches the required hint.
        Class<?> hintClass = new java.net.URLClassLoader(new java.net.URL[0], null) {
            Class<?> define() throws Exception {
                String className = "ch.qos.logback.classic.joran.SerializedModelConfigurator";
                String source = "package ch.qos.logback.classic.joran; public class SerializedModelConfigurator {}";
                java.util.jar.JarOutputStream jos = null; // placeholder – we will use a simple byte‑code trick
                // Instead of generating byte‑code, we use a library‑free approach:
                // Use the built‑in ClassLoader.defineClass via reflection.
                java.lang.reflect.Method defineClassMethod = ClassLoader.class.getDeclaredMethod(
                        "defineClass", String.class, byte[].class, int.class, int.class);
                defineClassMethod.setAccessible(true);
                // An empty class file (minimal bytecode) – generated by the JVM spec.
                byte[] emptyClass = {
                        (byte)0xCA, (byte)0xFE, (byte)0xBA, (byte)0xBE, // magic
                        0, 0, 0, 52, // version
                        0, 0, // constant pool count
                        0, 33, // access flags (public, super)
                        0, 1, // this class
                        0, 2, // super class (java/lang/Object)
                        0, 0, // interfaces count
                        0, 0, // fields count
                        0, 0, // methods count
                        0, 0  // attributes count
                };
                return (Class<?>) defineClassMethod.invoke(this, className, emptyClass, 0, emptyClass.length);
            }
        }.define();

        Object hintInstance = hintClass.getDeclaredConstructor().newInstance();

        RecordingHandler handler = new RecordingHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null, hintInstance);
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempFile.getAbsolutePath());

        // Provide a top model (should be ignored)
        Model topModel = new Model();
        mic.setTopModel(topModel);

        handler.handle(mic, serializeModel);

        // Verify that the handler logged the skip‑message and did not attempt serialization.
        assertTrue(handler.infos.stream().anyMatch(m -> m.contains("Skipping model serialization as calling configurator is already model based")));
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.warns.isEmpty());

        // No file should have been created.
        assertFalse("File must not be created when serialization is skipped", tempFile.exists());
    }
}
