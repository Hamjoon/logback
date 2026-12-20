package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelHandlerTest {

    private Context mockContext;
    private StatusManager mockStatusManager;
    private ModelInterpretationContext mic;
    private Path tempDir;

    @Before
    public void setUp() throws IOException {
        // a mock Context that returns a mock StatusManager – this satisfies ContextAwareBase
        mockContext = Mockito.mock(Context.class);
        mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        mic = new ModelInterpretationContext(mockContext);
        tempDir = Files.createTempDirectory("smmhTest");
    }

    @After
    public void tearDown() throws IOException {
        // clean up any files that might have been created during the tests
        Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(java.io.File::delete);
    }

    /** -----------------------------------------------------------------------
     *  1.  Public API extraction & basic sanity test
     * ----------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsHandler() {
        ModelHandlerBase handler = SerializeModelModelHandler.makeInstance(mockContext, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof SerializeModelModelHandler);
    }

    /** -----------------------------------------------------------------------
     *  2.  handle() – model is NOT a SerializeModelModel
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenModelIsNotSerializeModelModel() throws Exception {
        Model genericModel = new Model();               // not a SerializeModelModel
        mic.setTopModel(new Model());                  // a non‑null top model

        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        handler.handle(mic, genericModel);             // should return early, no exception

        // No file should be created in the temporary directory
        assertTrue("No files should be written", Files.list(tempDir).count() == 0);
    }

    /** -----------------------------------------------------------------------
     *  3.  handle() – top model is null
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleSkipsWhenTopModelIsNull() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.resolve("unused.xml").toString());

        // top model is deliberately left null
        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        handler.handle(mic, serializeModel);          // should log a warning and return

        // No file should be created
        assertTrue("No files should be written", Files.list(tempDir).count() == 0);
    }

    /** -----------------------------------------------------------------------
     *  4.  handle() – explicit file name, no substitution
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleWritesFileWithExplicitPath() throws Exception {
        // Prepare a top model that will be serialized
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // Prepare SerializeModelModel with an explicit, absolute file name
        Path targetFile = tempDir.resolve("explicit-model.ser");
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(targetFile.toString());

        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        handler.handle(mic, serializeModel);

        // Verify that the file has been created
        assertTrue("Serialized file should exist", Files.exists(targetFile));

        // Verify that the file is not empty (the Model object was written)
        assertThat(Files.size(targetFile), greaterThan(0L));
    }

    /** -----------------------------------------------------------------------
     *  5.  handle() – file name requires property substitution
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleWritesFileWithSubstitutedName() throws Exception {
        // Set a substitution property that will be used in the file attribute
        mic.addSubstitutionProperty("name", "substituted");

        // Top model
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // SerializeModelModel with a placeholder
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.resolve("model-${name}.ser").toString());

        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        handler.handle(mic, serializeModel);

        // Expected file name after substitution
        Path expectedFile = tempDir.resolve("model-substituted.ser");
        assertTrue("File with substituted name should exist", Files.exists(expectedFile));
    }

    /** -----------------------------------------------------------------------
     *  6.  handle() – IOException path (write to a directory) – error handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleWhenIoExceptionOccurs() throws Exception {
        // Top model
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // Use a directory path instead of a file – this will cause FileOutputStream to fail
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(tempDir.toString());   // directory, not a file

        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        handler.handle(mic, serializeModel);

        // No exception should be propagated; the error is logged internally.
        // Ensure that the directory is still a directory and no new file appeared.
        assertTrue("Target should remain a directory", Files.isDirectory(tempDir));
        assertEquals("No new files should be created inside the directory",
                0L, Files.list(tempDir).count());
    }

    /** -----------------------------------------------------------------------
     *  7.  handle() – null file attribute triggers default file creation
     * ----------------------------------------------------------------------- */
    @Test
    public void testHandleUsesDefaultFileWhenFileIsNull() throws Exception {
        // Top model
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // SerializeModelModel with file == null
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null);    // explicitly null

        // Change the working directory to the temporary folder for the duration of the test
        Path originalUserDir = Paths.get(System.getProperty("user.dir"));
        System.setProperty("user.dir", tempDir.toString());

        try {
            SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
            handler.handle(mic, serializeModel);

            // After handling, exactly one new file should appear in the temp directory
            List<Path> files = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    files.add(p);
                }
            }
            assertEquals("One default file should be created", 1, files.size());

            Path createdFile = files.get(0);
            String fileName = createdFile.getFileName().toString();
            assertThat(fileName, startsWith("logback-"));
            assertThat(fileName, endsWith(".xml"));
            assertTrue("Created default file should not be empty", Files.size(createdFile) > 0);
        } finally {
            // Restore original user.dir
            System.setProperty("user.dir", originalUserDir.toString());
        }
    }
}
