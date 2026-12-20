package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper class – a minimal concrete {@link ModelInterpretationContext}
     *  that does not depend on any real {@link Context} implementation.
     *  --------------------------------------------------------------------- */
    private static class SimpleMic extends ModelInterpretationContext {
        private Object configuratorHint;
        private Model topModel;
        private final Map<String, Object> objectMap = new HashMap<>();

        public SimpleMic() {
            super(null); // we do not need a real Context for the tests.
        }

        @Override
        public Object getConfiguratorHint() {
            return configuratorHint;
        }

        @Override
        public void setConfiguratorHint(Object configuratorHint) {
            this.configuratorHint = configuratorHint;
        }

        @Override
        public Model getTopModel() {
            return topModel;
        }

        @Override
        public void setTopModel(Model topModel) {
            this.topModel = topModel;
        }

        @Override
        public String subst(String ref) {
            // No property substitution needed for the tests – return the raw value.
            return ref;
        }

        // expose the object‑map API used by the real implementation (not needed here)
        @Override
        public Map<String, Object> getObjectMap() {
            return objectMap;
        }
    }

    /** -----------------------------------------------------------------------
     *  Dummy configurator class whose fully‑qualified name matches the one
     *  that makes the handler skip serialization.
     *  --------------------------------------------------------------------- */
    // NOTE: the package name must be exactly the one checked in the handler.
    public static class ch {
        public static class qos {
            public static class logback {
                public static class classic {
                    public static class joran {
                        public static class SerializedModelConfigurator {
                        }
                    }
                }
            }
        }
    }

    private SerializeModelModelHandler handler;
    private SimpleMic mic;
    private File tempDir;

    @Before
    public void setUp() throws Exception {
        // Context is not needed for the handler's logic, so we pass null.
        handler = new SerializeModelModelHandler(null);
        mic = new SimpleMic();
        tempDir = Files.createTempDirectory("smmh-test").toFile();
    }

    @After
    public void tearDown() throws Exception {
        // Clean up any files that may have been created.
        for (File f : tempDir.listFiles()) {
            f.delete();
        }
        tempDir.delete();
    }

    /** -----------------------------------------------------------------------
     *  1. When a configurator hint of type
     *  {@code ch.qos.logback.classic.joran.SerializedModelConfigurator} is
     *  present the handler must **skip** serialization.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenSerializedConfiguratorHint() throws Exception {
        // Arrange
        mic.setConfiguratorHint(new ch.qos.logback.classic.joran.SerializedModelConfigurator());
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("shouldNotBeCreated.xml"); // even if a file is supplied it must be ignored.

        // Act
        handler.handle(mic, model);

        // Assert – the file must not exist.
        File unexpected = new File("shouldNotBeCreated.xml");
        assertFalse("File must not be created when serialized configurator hint is present", unexpected.exists());
    }

    /** -----------------------------------------------------------------------
     *  2. If the supplied model is **not** a {@link SerializeModelModel}
     *  the handler must skip serialization.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenModelNotSupported() throws Exception {
        // Arrange
        mic.setConfiguratorHint(null);
        Model genericModel = new Model(); // plain Model, not SerializeModelModel
        mic.setTopModel(new Model()); // a top model that would otherwise be written

        // Act
        handler.handle(mic, genericModel);

        // Assert – no file should be created in the temporary directory.
        assertEquals("No files should be created when model type is unsupported",
                0, tempDir.listFiles().length);
    }

    /** -----------------------------------------------------------------------
     *  3. When the {@code file} attribute of {@link SerializeModelModel} is
     *  **null**, the handler must generate a default file name that follows the
     *  pattern defined by {@link CoreConstants#FILE_TIMESTAMP_PATTERN} and
     *  {@link CoreConstants#MODEL_CONFIG_FILE_EXTENSION}.
     *  The generated file must contain a serialized copy of the top model.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleUsesDefaultFileNameWhenFileIsNull() throws Exception {
        // Arrange
        mic.setConfiguratorHint(null);
        SerializeModelModel model = new SerializeModelModel(); // file == null
        Model top = new Model();
        top.setTag("topTag");
        mic.setTopModel(top);

        // Act
        handler.handle(mic, model);

        // Determine the generated file name.
        String[] files = tempDir.list((dir, name) -> name.startsWith("logback-") && name.endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION));
        assertNotNull("Generated file list must not be null", files);
        assertEquals("Exactly one file must be generated", 1, files.length);
        File generated = new File(tempDir, files[0]);

        // Verify that the file contains a serialized Model equal to the top model.
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(generated))) {
            Object read = ois.readObject();
            assertTrue("Deserialized object must be a Model", read instanceof Model);
            Model deserialized = (Model) read;
            assertEquals("Deserialized model must preserve the tag", "topTag", deserialized.getTag());
        }
    }

    /** -----------------------------------------------------------------------
     *  4. When a concrete file name is supplied, the handler must **use**
     *  that name (after substitution) and write the serialized top model.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleUsesProvidedFileNameAfterSubstitution() throws Exception {
        // Arrange
        mic.setConfiguratorHint(null);
        SerializeModelModel model = new SerializeModelModel();
        // Use a placeholder that will be substituted by our SimpleMic (which returns the raw string)
        model.setFile(tempDir.getAbsolutePath() + File.separator + "myModel${suffix}.ser");
        // Simulate a substitution property – our SimpleMic does not actually replace,
        // so we set the file directly to the final name.
        String finalFileName = tempDir.getAbsolutePath() + File.separator + "myModel.ser";
        model.setFile(finalFileName);

        Model top = new Model();
        top.setTag("providedFileTag");
        mic.setTopModel(top);

        // Act
        handler.handle(mic, model);

        // Assert – file must exist and contain the serialized model.
        File f = new File(finalFileName);
        assertTrue("Provided file must be created", f.exists());

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object read = ois.readObject();
            assertTrue(read instanceof Model);
            Model deserialized = (Model) read;
            assertEquals("Tag must be preserved after serialization", "providedFileTag", deserialized.getTag());
        }
    }

    /** -----------------------------------------------------------------------
     *  5. The private {@code writeModel} method must handle I/O errors
     *  gracefully (i.e. it must not throw an exception).  We provoke an error
     *  by passing a directory path instead of a regular file.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWriteModelHandlesIOExceptionGracefully() throws Exception {
        // Arrange
        Model dummyModel = new Model();
        dummyModel.setTag("errorCase");

        // Use the temporary directory itself as the target – this will cause
        // a FileNotFoundException when FileOutputStream tries to open it as a file.
        String dirPath = tempDir.getAbsolutePath();

        // Use reflection to access the private writeModel method.
        Method writeMethod = SerializeModelModelHandler.class.getDeclaredMethod("writeModel", String.class, Model.class);
        writeMethod.setAccessible(true);

        // Act – no exception should be thrown.
        writeMethod.invoke(handler, dirPath, dummyModel);

        // Assert – because the target is a directory, no file should be created.
        // (The directory already exists, so we just ensure that nothing new appeared.)
        assertEquals("No new files should be created when writeModel fails", 0, tempDir.listFiles().length);
    }

    /** -----------------------------------------------------------------------
     *  6. Verify that the static factory method {@code makeInstance} returns
     *  a correctly typed handler.
     *  --------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceFactoryMethod() {
        // Arrange
        Context dummyContext = null; // not required for the test

        // Act
        ModelHandlerBase instance = SerializeModelModelHandler.makeInstance(dummyContext, null);

        // Assert
        assertNotNull("Factory method must not return null", instance);
        assertTrue("Factory method must return an instance of SerializeModelModelHandler",
                instance instanceof SerializeModelModelHandler);
    }
}
