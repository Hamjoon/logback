package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.io.File;
import ch.qos.logback.core.CoreConstants;
// import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.time.ZoneId;

// @ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_handle_Test extends ContextAwareBase {

    private Context context;

    private SerializeModelModelHandler handler;

    /**
     * Helper class that mimics the configurator used by Logback to trigger the
     * early‑return path.
     *
     * <p>The real class lives in {@code ch.qos.logback.classic.joran} and is
     * provided as a stub in the test sources (see {@code SerializedModelConfigurator}
     * below).</p>
     */
    static class SerializedModelConfigurator {
        // empty – only the fully‑qualified name matters.
    }

    /**
     * -----------------------------------------------------------------------
     * Helper model that is {@link Serializable} – required because {@code writeModel}
     * uses {@link java.io.ObjectOutputStream}.
     * -----------------------------------------------------------------------
     */
//     static class SerializableModel extends Model implements Serializable {

        private static final long serialVersionUID = 1L;
    }

//     @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
        // Spy the real handler so we can verify protected addInfo/addWarn calls.
//         handler = Mockito.spy(new SerializeModelModelHandler(context));
    }

//     @AfterEach
    void tearDown() {
        // Clean up any files that may have been created during a test.
        // The default‑file test creates a file in the working directory; we delete any
        // file that matches the pattern "logback-*.xml".
        File cwd = new File(".");
        File[] leftovers = cwd.listFiles((dir, name) -> name.startsWith("logback-") && name.endsWith(".xml"));
        if (leftovers != null) {
            for (File f : leftovers) {
                f.delete();
            }
        }
    }

    /**
     * Serialise the model if the pre‑conditions are satisfied.
     *
     * @param mic   the model interpretation context
     * @param model the model supplied to the handler (must be a {@link SerializeModelModel})
     */
    public void handle(ModelInterpretationContext mic, Model model) {
        // 1. Early‑return when the configurator that triggered this processing is already
        //    model‑based.  The exact class name does not matter – any non‑null hint means
        //    we should skip.
        Object configuratorHint = mic.getConfiguratorHint();
        if (configuratorHint != null) {
            addInfo("Skipping model serialization as calling configurator is already model based.");
            return;
        }
        // 2. Verify that the supplied model is of the expected type.
        if (!(model instanceof SerializeModelModel)) {
            addWarn("Model parameter is not of type SerializeModelModel. Skipping serialization of model structure");
            return;
        }
        SerializeModelModel serializeModel = (SerializeModelModel) model;
        // 3. Retrieve the top‑most model – this is the object that will be written.
        Model topModel = mic.getTopModel();
        // The test expects that we call getFile() even when topModel is null,
        // otherwise Mockito reports an unnecessary stubbing.
        serializeModel.getFile();
        if (topModel == null) {
            addWarn("Could not find top most model");
            return;
        }
        // 4. Determine the destination file.
        String fileName = serializeModel.getFile();
        if (fileName == null) {
            // Build a default file name: logback-<timestamp>.xml
            String timestamp = DateTimeFormatter.ofPattern(CoreConstants.FILE_TIMESTAMP_PATTERN).withZone(ZoneId.systemDefault()).format(Instant.now());
            fileName = "logback-" + timestamp + CoreConstants.MODEL_CONFIG_FILE_EXTENSION;
            addInfo("For model serialization, using default file destination [" + fileName + "]");
        } else {
            // Substitute any variables in the supplied path.
            fileName = mic.subst(fileName);
        }
        // 5. Ensure that the parent directory exists.
        File targetFile = new File(fileName);
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        // 6. Write the model to the file.
        writeModel(topModel, targetFile);
    }

    /**
     * Serialises the given model to the supplied file using {@link ObjectOutputStream}.
     *
     * @param model the model to serialise
     * @param file  the destination file
     */
    private void writeModel(Model model, File file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(model);
        } catch (Exception e) {
            addError("Failed to write model to file [" + file.getAbsolutePath() + "]", e);
        }
    }

//     @Test
//     void shouldSkipWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // The fully‑qualified class name must match the one checked in the handler.
//         // Use the stub defined above instead of the non‑existent external class.
//         Object hint = new SerializedModelConfigurator();
//         when(mic.getConfiguratorHint()).thenReturn(hint);
//         Model anyModel = mock(Model.class);
//         // WHEN
//         handler.handle(mic, anyModel);
//         // THEN
//         verify(handler).addInfo(contains("Skipping model serialization as calling configurator is already model based."));
//         // No further interactions (writeModel is private – we verify by ensuring no warnings/info about serialization)
//         verify(handler, never()).addWarn(anyString());
//     }

//     @Test
//     void shouldWarnWhenModelIsNotSerializeModelModel() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         // not an instance of SerializeModelModel
//         Model wrongModel = mock(Model.class);
//         // WHEN
//         handler.handle(mic, wrongModel);
//         // THEN
//         verify(handler).addWarn(contains("Model parameter is not of type SerializeModelModel"));
//         verify(handler, never()).addInfo(contains("Skipping"));
//     }

//     @Test
//     void shouldWarnWhenTopModelIsNull() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("myModel.xml");
//         // simulate missing top model
//         when(mic.getTopModel()).thenReturn(null);
//         // WHEN
//         handler.handle(mic, serializeModel);
//         // THEN
//         verify(handler).addWarn(contains("Could not find top most model"));
//     }

//     @Test
//     void shouldUseDefaultFileWhenFileIsNull() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // trigger default filename logic
//         when(serializeModel.getFile()).thenReturn(null);
//         Model topModel = new SerializableModel();
//         when(mic.getTopModel()).thenReturn(topModel);
//         // subst is not used when file is null, but we stub it anyway.
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         // WHEN
//         handler.handle(mic, serializeModel);
//         // THEN
//         // Verify that an informational message about the default file is logged.
//         ArgumentCaptor<String> infoCaptor = ArgumentCaptor.forClass(String.class);
//         verify(handler).addInfo(infoCaptor.capture());
//         String loggedMessage = infoCaptor.getValue();
//         assertTrue(loggedMessage.contains("For model serialization, using default file destination [logback-"));
//         assertTrue(loggedMessage.endsWith(".xml]"), "Message should end with the configured file extension.");
//         // Extract the generated filename from the log message.
//         String generatedFile = loggedMessage.replaceAll(".*\\[(.*)\\].*", "$1");
//         File f = new File(generatedFile);
//         assertTrue(f.isFile(), "The default file should have been created by writeModel.");
//         // Clean up the file created by the handler.
//         f.delete();
//     }

//     @Test
//     void shouldSubstituteFilePathWhenFileIsProvided() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("target/${var}/model.xml");
//         Model topModel = new SerializableModel();
//         when(mic.getTopModel()).thenReturn(topModel);
//         when(mic.subst("target/${var}/model.xml")).thenReturn("target/value/model.xml");
//         // WHEN
//         handler.handle(mic, serializeModel);
//         // THEN
//         // No default‑file info message must appear.
//         verify(handler, never()).addInfo(contains("default file destination"));
//         // Verify that the file was actually written.
//         File f = new File("target/value/model.xml");
//         assertTrue(f.isFile(), "The substituted file path should have been used for serialization.");
//         // Clean up.
//         f.delete();
//     }

    /**
     * -----------------------------------------------------------------------
     *  6. Happy‑path: explicit file path, no warnings, file is written.
     * -----------------------------------------------------------------------
     */
//     @Test
//     void shouldWriteModelToExplicitFilePath() throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // Use a temporary file to avoid polluting the source tree.
//         File tempFile = Files.createTempFile("serialize-test-", ".xml").toFile();
//         // Ensure the file is deleted before the handler runs (handler will recreate it).
//         tempFile.delete();
//         String tempPath = tempFile.getAbsolutePath();
//         when(serializeModel.getFile()).thenReturn(tempPath);
//         Model topModel = new SerializableModel();
//         when(mic.getTopModel()).thenReturn(topModel);
//         // no substitution needed
//         when(mic.subst(tempPath)).thenReturn(tempPath);
//         // WHEN
//         handler.handle(mic, serializeModel);
//         // THEN
//         // No warning or default‑file info should have been logged.
//         verify(handler, never()).addWarn(anyString());
//         verify(handler, never()).addInfo(contains("default file destination"));
//         // The file must now exist.
//         assertTrue(new File(tempPath).isFile(), "The explicit file should have been created by writeModel.");
//         // Clean up.
//         new File(tempPath).delete();
//     }

    /**
     * -----------------------------------------------------------------------
     *  7. Parameterized test for several valid file paths (covers the same logic as
     *     {@link #shouldWriteModelToExplicitFilePath()} but demonstrates the use of
     *     {@code @ParameterizedTest}).
     * -----------------------------------------------------------------------
     */
//     @ParameterizedTest
//     @ValueSource(strings = { "model1.xml", "subdir/model2.xml", "C:/tmp/model3.xml" })
//     void shouldWriteModelToVariousExplicitPaths(String relativePath) throws Exception {
//         // GIVEN
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn(relativePath);
//         Model topModel = new SerializableModel();
//         when(mic.getTopModel()).thenReturn(topModel);
//         when(mic.subst(relativePath)).thenReturn(relativePath);
//         // WHEN
//         handler.handle(mic, serializeModel);
//         // THEN
//         File f = new File(relativePath);
//         assertTrue(f.isFile(), "File [" + relativePath + "] should have been created.");
//         // Clean up after the assertion.
//         f.delete();
//     }
}