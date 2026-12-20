package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class SerializeModelModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException, IOException {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getConfiguratorHint()).thenReturn(null);
        Model topModel = mock(Model.class);
        when(mic.getTopModel()).thenReturn(topModel);
        // subst is only used when a file name is supplied; we return the same string
        when(mic.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the SerializeModelModel (the model passed to the handler)
        SerializeModelModel serializeModel = mock(SerializeModelModel.class);
        // No file attribute -> default file name generation path
        when(serializeModel.getFile()).thenReturn(null);

        // Mock Context required by the handler's constructor
        Context context = mock(Context.class);

        // Create the handler
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);

        // ----- Act -----------------------------------------------------------
        // Run the handler in a temporary directory so we can safely inspect the generated file
        Path tempDir = Files.createTempDirectory("logback-test-");
        String originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toString());
        try {
            handler.handle(mic, serializeModel);
        } finally {
            // Restore original working directory
            System.setProperty("user.dir", originalUserDir);
        }

        // ----- Assert --------------------------------------------------------
        // Find the file that was created
        List<Path> generatedFiles = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir, "logback-*.xml")) {
            for (Path p : stream) {
                generatedFiles.add(p);
            }
        }

        // Exactly one file should have been generated
        assertEquals("Exactly one logback file should be generated", 1, generatedFiles.size());

        String generatedFileName = generatedFiles.get(0).getFileName().toString();

        // The default file name must start with "logback-" and end with ".xml"
        assertThat(generatedFileName,
                allOf(startsWith("logback-"), endsWith(".xml")));

        // Clean up the temporary file
        Files.deleteIfExists(generatedFiles.get(0));
        Files.deleteIfExists(tempDir);
    }
}
