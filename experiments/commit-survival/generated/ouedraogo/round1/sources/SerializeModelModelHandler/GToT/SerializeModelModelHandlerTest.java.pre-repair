package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** A tiny subclass that overrides the logging methods so that we can inspect them without a real Context. */
    private static class TestableSerializeModelModelHandler extends SerializeModelModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableSerializeModelModelHandler() {
            super(null); // no real Context needed for the tests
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

    /** Dummy class whose fully‑qualified name matches the configurator hint check. */
    // package name must be exactly ch.qos.logback.classic.joran
    public static class DummyConfigurator {
    }

    private Path tempDir;
    private TestableSerializeModelModelHandler handler;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() throws Exception {
        tempDir = Files.createTempDirectory("serializeModelTest");
        handler = new TestableSerializeModelModelHandler();
        mic = new ModelInterpretationContext(null);
    }

    @After
    public void tearDown() throws Exception {
        // clean up everything we created under tempDir
        Files.walk(tempDir)
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /** Helper to deserialize the model written by the handler. */
    private Model readModelFromFile(File f) throws Exception {
        try (FileInputStream fis = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Model) ois.readObject();
        }
    }

    @Test
    public void testHandleSkipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // create a hint whose class name matches the check
        Object hint = new ch.qos.logback.classic.joran.SerializedModelConfigurator();
        mic = new ModelInterpretationContext(null, hint);

        // any model – it will be ignored because of the early return
        SerializeModelModel model = new SerializeModelModel();

        handler.handle(mic, model);

        // No file should have been written – we verify by ensuring no info about serialization appears
        assertTrue(handler.infos.isEmpty());
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.warns.isEmpty());
    }

    @Test
    public void testHandleSkipsWhenModelIsNotSerializeModelModel() throws Exception {
        // top model is required for the normal path, but we give a wrong model type
        Model top = new Model();
        mic.setTopModel(top);

        Model wrongModel = new Model(); // not a SerializeModelModel
        handler.handle(mic, wrongModel);

        // Expect a warning about wrong model type
        assertEquals(1, handler.warns.size());
        assertTrue(handler.warns.get(0).contains("Model parameter is not of type SerializeModelModel"));
        // No file should have been created
        assertTrue(handler.infos.isEmpty());
        assertTrue(handler.errors.isEmpty());
    }

    @Test
    public void testHandleSkipsWhenTopModelIsNull() throws Exception {
        // Provide a correct SerializeModelModel but no top model
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.resolve("shouldNotBeCreated.ser").toString());

        // top model is null by default
        handler.handle(mic, serializeModel);

        // Expect a warning about missing top model
        assertEquals(1, handler.warns.size());
        assertTrue(handler.warns.get(0).contains("Could not find top most model"));
        // File must not exist
        File f = new File(serializeModel.getFile());
        assertFalse(f.exists());
    }

    @Test
    public void testHandleWritesModelToProvidedFile() throws Exception {
        // Prepare a simple top model
        Model top = new Model();
        top.setTag("root");
        mic.setTopModel(top);

        // Destination file inside the temporary directory
        Path dest = tempDir.resolve("model.ser");
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(dest.toString());

        handler.handle(mic, serializeModel);

        // Verify that the file was created
        assertTrue("Serialized file should exist", Files.exists(dest));

        // Verify that the content can be deserialized and matches the original model
        Model read = readModelFromFile(dest.toFile());
        assertEquals("root", read.getTag());
    }

    @Test
    public void testHandleUsesDefaultFileWhenNoneProvided() throws Exception {
        // Provide a top model
        Model top = new Model();
        top.setTag("defaultTest");
        mic.setTopModel(top);

        // SerializeModelModel with null file (default will be used)
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null);

        handler.handle(mic, serializeModel);

        // The handler should have logged an info about using the default file
        assertEquals(1, handler.infos.size());
        String info = handler.infos.get(0);
        assertTrue(info.contains("using default file destination"));

        // Extract the generated filename from the log message
        String generatedFile = info.substring(info.indexOf('[') + 1, info.indexOf(']'));

        // Verify that the file now exists
        File f = new File(generatedFile);
        assertTrue("Default generated file should exist", f.exists());

        // Clean up the generated file
        f.delete();
    }

    @Test
    public void testWriteModelHandlesIOExceptionGracefully() throws Exception {
        // Provide a top model
        Model top = new Model();
        mic.setTopModel(top);

        // Use a directory path as the target – this will cause FileOutputStream to throw IOException
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.toString()); // point to the directory itself

        handler.handle(mic, serializeModel);

        // Expect an error message about IO failure
        assertEquals(1, handler.errors.size());
        assertTrue(handler.errors.get(0).contains("IO failure while serializing Model"));
    }
}

/* Dummy class placed in the expected package to satisfy the configurator‑hint check */
package ch.qos.logback.classic.joran;
public class SerializedModelConfigurator {
}
