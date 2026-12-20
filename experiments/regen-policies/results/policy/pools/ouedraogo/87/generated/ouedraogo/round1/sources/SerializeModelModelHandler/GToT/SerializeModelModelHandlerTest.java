package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class SerializeModelModelHandlerTest {

    /*** Helper methods ***/

    /** Delete any files that match the default naming pattern used by the handler. */
    private void deleteDefaultPatternFiles() throws IOException {
        Path cwd = new File(".").toPath().toAbsolutePath().normalize();
        final Pattern p = Pattern.compile("^logback-\\d{4}.*\\Q"
                + CoreConstants.MODEL_CONFIG_FILE_EXTENSION + "\\E$");
        Files.list(cwd)
                .filter(p::matcher)
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                    }
                });
    }

    /** List files matching the default pattern (used to verify that a file was or was not created). */
    private List<Path> listDefaultPatternFiles() throws IOException {
        Path cwd = new File(".").toPath().toAbsolutePath().normalize();
        final Pattern p = Pattern.compile("^logback-\\d{4}.*\\Q"
                + CoreConstants.MODEL_CONFIG_FILE_EXTENSION + "\\E$");
        List<Path> list = new ArrayList<>();
        Files.list(cwd)
                .filter(p::matcher)
                .forEach(list::add);
        return list;
    }

    /*** Test fixtures ***/

    @Before
    public void setUp() throws IOException {
        deleteDefaultPatternFiles();
    }

    @After
    public void tearDown() throws IOException {
        deleteDefaultPatternFiles();
    }

    /*** 1. Normal serialization – explicit file name ***/
    @Test
    public void testHandleSerializesToExplicitFile() throws Exception {
        // Arrange
        Context ctx = null; // Context not needed for the logic under test
        SerializeModelModelHandler handler = new SerializeModelModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretContextStub();

        // top model to be serialized
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // model that tells the handler where to write the file
        SerializeModelModel serializeModel = new SerializeModelModel();
        File tmpFile = File.createTempFile("serialize-test", ".tmp");
        tmpFile.deleteOnExit();
        serializeModel.setFile(tmpFile.getAbsolutePath());

        // Act
        handler.handle(mic, serializeModel);

        // Assert
        assertTrue("Serialized file should exist", tmpFile.exists());

        // Verify that the content can be deserialized and is of type Model
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(tmpFile))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
            // The default Model implementation does not override equals, so we just check class
            assertEquals("Deserialized model class should match", Model.class, obj.getClass());
        }
    }

    /*** 2. Default file name generation when file attribute is null ***/
    @Test
    public void testHandleGeneratesDefaultFileNameWhenFileIsNull() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretContextStub();

        Model topModel = new Model();
        mic.setTopModel(topModel);

        SerializeModelModel serializeModel = new SerializeModelModel(); // file stays null

        // Act
        handler.handle(mic, serializeModel);

        // Assert
        List<Path> created = listDefaultPatternFiles();
        assertEquals("Exactly one default‑named file should be created", 1, created.size());

        Path createdFile = created.get(0);
        assertTrue("Created file must exist", Files.exists(createdFile));
        assertTrue("File name should start with 'logback-'", createdFile.getFileName().toString().startsWith("logback-"));
        assertTrue("File name should end with the model config extension",
                createdFile.getFileName().toString().endsWith(CoreConstants.MODEL_CONFIG_FILE_EXTENSION));
    }

    /*** 3. Early return when configurator hint indicates a model‑based configurator ***/
    @Test
    public void testHandleSkipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretContextStub();

        // set the special configurator hint
        mic.setConfiguratorHint(new ch.qos.logback.classic.joran.SerializedModelConfigurator());

        // Even though we provide a proper top model and a file name, the handler must skip.
        Model topModel = new Model();
        mic.setTopModel(topModel);

        SerializeModelModel serializeModel = new SerializeModelModel();
        File tmpFile = File.createTempFile("should-not-write", ".tmp");
        tmpFile.deleteOnExit();
        serializeModel.setFile(tmpFile.getAbsolutePath());

        // Act
        handler.handle(mic, serializeModel);

        // Assert
        assertFalse("File must not be created because of early return", tmpFile.exists());
        // Also verify that no default‑named file was created
        assertTrue("No default‑named file should appear", listDefaultPatternFiles().isEmpty());
    }

    /*** 4. Handler skips when the supplied model is not a SerializeModelModel ***/
    @Test
    public void testHandleSkipsWhenModelIsWrongType() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretContextStub();

        Model topModel = new Model();
        mic.setTopModel(topModel);

        // Pass a plain Model (not SerializeModelModel)
        Model wrongModel = new Model();

        // Act
        handler.handle(mic, wrongModel);

        // Assert
        // No file should be produced
        assertTrue("No default‑named file must be created", listDefaultPatternFiles().isEmpty());
    }

    /*** 5. Handler skips when top model is missing ***/
    @Test
    public void testHandleSkipsWhenTopModelIsNull() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretContextStub(); // top model stays null

        SerializeModelModel serializeModel = new SerializeModelModel();
        File tmpFile = File.createTempFile("no-top-model", ".tmp");
        tmpFile.deleteOnExit();
        serializeModel.setFile(tmpFile.getAbsolutePath());

        // Act
        handler.handle(mic, serializeModel);

        // Assert
        assertFalse("File must not be created because top model is null", tmpFile.exists());
        assertTrue("No default‑named file must be created", listDefaultPatternFiles().isEmpty());
    }

    /*** 6. IOException path – trying to write to a directory instead of a file ***/
    @Test
    public void testHandleHandlesIOExceptionGracefully() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretContextStub();

        Model topModel = new Model();
        mic.setTopModel(topModel);

        SerializeModelModel serializeModel = new SerializeModelModel();

        // Use a directory path – opening a FileOutputStream on a directory throws IOException
        File dir = Files.createTempDirectory("serialize-dir").toFile();
        dir.deleteOnExit();
        serializeModel.setFile(dir.getAbsolutePath());

        // Act – should not throw
        handler.handle(mic, serializeModel);

        // Assert – the directory still exists and no file was created inside it
        assertTrue("Directory must still exist", dir.isDirectory());
        assertEquals("Directory should contain no regular files", 0,
                dir.listFiles(File::isFile).length);
    }

    /*** Minimal stub for ModelInterpretationContext – only the methods used by the handler ***/
    private static class ModelInterpretContextStub extends ModelInterpretationContext {
        public ModelInterpretContextStub() {
            super((Context) null);
        }

        // All other methods inherit default behaviour from ModelInterpretationContext.
        // No additional logic is required for the tests.
    }
}

/** Dummy class whose fully‑qualified name matches the configurator hint the handler checks for.
 *  It lives in the expected package so that `instance.getClass().getName()` returns the exact string.
 */
package ch.qos.logback.classic.joran;
public class SerializedModelConfigurator {
    // Empty – only the class name matters.
}
