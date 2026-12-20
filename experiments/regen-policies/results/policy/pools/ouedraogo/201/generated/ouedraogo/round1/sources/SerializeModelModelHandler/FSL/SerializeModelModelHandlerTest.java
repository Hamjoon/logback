package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.FILE_TIMESTAMP_PATTERN;
import static ch.qos.logback.core.CoreConstants.MODEL_CONFIG_FILE_EXTENSION;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SerializeModelModelHandlerTest {

    private Context mockContext;
    private StatusManager mockStatusManager;
    private SerializeModelModelHandler handler;
    private ModelInterpretationContext mic;
    private File tempDir;

    @Before
    public void setUp() throws Exception {
        // Mock Context and its StatusManager
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Handler under test
        handler = new SerializeModelModelHandler(mockContext);

        // MIC using the mocked context
        mic = new ModelInterpretationContext(mockContext);

        // Temporary directory for file‑system related tests
        tempDir = Files.createTempDirectory("smmhTest").toFile();
        tempDir.deleteOnExit();
    }

    @After
    public void tearDown() throws Exception {
        // Clean up any files that may have been created
        for (File f : tempDir.listFiles()) {
            f.delete();
        }
        tempDir.delete();
    }

    /**
     * Helper to capture the messages that were sent to the StatusManager.
     */
    private List<Status> captureStatusMessages() {
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(captor.capture());
        return captor.getAllValues();
    }

    @Test
    public void testHandleWhenModelIsNotSerializeModelModel_ShouldWarnAndReturn() throws Exception {
        Model notSupported = new Model(); // plain Model, not a SerializeModelModel
        mic.setTopModel(new Model());   // a non‑null top model to isolate the branch

        handler.handle(mic, notSupported);

        List<Status> msgs = captureStatusMessages();
        boolean warned = msgs.stream().anyMatch(s -> s.getMessage().contains("Model parameter is not of type SerializeModelModel"));
        assertTrue("Expected a warning about unsupported model type", warned);
    }

    @Test
    public void testHandleWhenTopModelIsNull_ShouldWarnAndReturn() throws Exception {
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null); // force default‑file path logic but top model is missing
        mic.setTopModel(null);        // simulate missing top model

        handler.handle(mic, serializeModel);

        List<Status> msgs = captureStatusMessages();
        boolean warned = msgs.stream().anyMatch(s -> s.getMessage().contains("Could not find top most model"));
        assertTrue("Expected a warning about missing top model", warned);
    }

    @Test
    public void testHandleWithNullFileUsesDefaultFileName() throws Exception {
        // Prepare a simple top model
        Model topModel = new Model();
        topModel.setTag("top");
        mic.setTopModel(topModel);

        // SerializeModelModel with a null file (default naming)
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(null);

        handler.handle(mic, serializeModel);

        // Verify that an informational message about default file name was emitted
        List<Status> msgs = captureStatusMessages();
        boolean infoFound = msgs.stream().anyMatch(s -> s.getMessage().contains("using default file destination"));
        assertTrue("Expected an info message about default file destination", infoFound);

        // Determine the file name that should have been used
        ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
        // The first info message contains the file name – extract it via regex
        String defaultFileName = null;
        for (Status s : msgs) {
            String msg = s.getMessage();
            if (msg != null && msg.contains("using default file destination")) {
                int start = msg.indexOf('[');
                int end = msg.indexOf(']');
                if (start >= 0 && end > start) {
                    defaultFileName = msg.substring(start + 1, end);
                }
                break;
            }
        }
        assertNotNull("Default file name should have been captured from the log", defaultFileName);
        File generatedFile = new File(defaultFileName);
        assertTrue("Generated file should exist", generatedFile.isFile());

        // Read back the serialized object and verify it is a Model instance
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(generatedFile))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag should survive serialization", "top", deserialized.getTag());
        } finally {
            generatedFile.delete();
        }
    }

    @Test
    public void testHandleWithExplicitFilePath() throws Exception {
        // Prepare a simple top model
        Model topModel = new Model();
        topModel.setTag("explicit");
        mic.setTopModel(topModel);

        // Create a temporary file path (no substitution needed)
        File targetFile = File.createTempFile("explicit-", MODEL_CONFIG_FILE_EXTENSION, tempDir);
        targetFile.delete(); // we want the handler to create it

        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(targetFile.getAbsolutePath());

        handler.handle(mic, serializeModel);

        // Verify that serialization info message mentions our file
        List<Status> msgs = captureStatusMessages();
        boolean infoFound = msgs.stream().anyMatch(s -> s.getMessage().contains("Serializing model to file [" + targetFile.getAbsolutePath() + "]"));
        assertTrue("Expected info message about serializing to the explicit file", infoFound);

        // Verify file existence and content
        assertTrue("Target file should have been created", targetFile.isFile());
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(targetFile))) {
            Object obj = ois.readObject();
            assertTrue("Deserialized object should be a Model", obj instanceof Model);
            Model deserialized = (Model) obj;
            assertEquals("Tag should be preserved", "explicit", deserialized.getTag());
        } finally {
            targetFile.delete();
        }
    }

    @Test
    public void testWriteModelIOExceptionIsHandledAndLoggedAsError() throws Exception {
        // Prepare a simple top model
        Model topModel = new Model();
        mic.setTopModel(topModel);

        // Use a directory path instead of a file – this will cause FileOutputStream to throw IOException
        File dirAsFile = tempDir; // tempDir is a directory
        SerializeModelModel serializeModel = new SerializeModelModel();
        serializeModel.setFile(dirAsFile.getAbsolutePath());

        handler.handle(mic, serializeModel);

        // Verify that an error status was added
        List<Status> msgs = captureStatusMessages();
        boolean errorFound = msgs.stream().anyMatch(s -> s.getMessage().contains("IO failure while serializing Model"));
        assertTrue("Expected an error status due to IOException", errorFound);
    }

    @Test
    public void testMakeInstanceFactoryMethodReturnsCorrectHandler() {
        SerializeModelModelHandler instance = (SerializeModelModelHandler) SerializeModelModelHandler.makeInstance(mockContext, mic);
        assertNotNull("Factory method should return a non‑null instance", instance);
        assertTrue("Returned instance should be of type SerializeModelModelHandler", instance instanceof SerializeModelModelHandler);
    }
}
