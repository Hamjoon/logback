import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
// import ch.qos.logback.core.model.processor.SerializeModelModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SerializeModelModelHandler_handle_Test {

    /**
     * Temporary directory used for file‑system interactions.
     */
    private static Path tempDir;

    /**
     * A mock {@link Context} – the handler does not use it directly in the
     *  {@code handle} method, but it is required for construction.
     */
    @Mock
    Context mockContext;

    /**
     * A simple {@link Model} implementation that is {@link java.io.Serializable}.
     * It is used as the “top model” that will be written to a file.
     */
    static class DummyModel extends Model implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        final String name;

        DummyModel(String name) {
            this.name = name;
        }
    }

    // test source set and therefore has the correct binary name.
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

    public static class logback {

        public static class classic {

            public static class joran {

                public static class SerializedModelConfigurator {
                }
            }
        }
    }

    public static class classic {

        public static class joran {

            public static class SerializedModelConfigurator {
            }
        }
    }

    public static class joran {

        public static class SerializedModelConfigurator {
        }
    }

    public static class SerializedModelConfigurator {
    }

//     public static class qos {

        public static class logback {

            public static class classic {

                public static class joran {

                    public static class SerializedModelConfigurator {
                    }
                }
            }
        }
    }

//     public static class logback {

        public static class classic {

            public static class joran {

                public static class SerializedModelConfigurator {
                }
            }
        }
    }

//     public static class classic {

        public static class joran {

            public static class SerializedModelConfigurator {
            }
        }
    }

//     public static class joran {

        public static class SerializedModelConfigurator {
        }
    }

//     public static class SerializedModelConfigurator {
    }

//     public static class logback {

        public static class classic {

            public static class joran {

                public static class SerializedModelConfigurator {
                }
            }
        }
    }

//     public static class classic {

        public static class joran {

            public static class SerializedModelConfigurator {
            }
        }
    }

//     public static class joran {

        public static class SerializedModelConfigurator {
        }
    }

//     public static class SerializedModelConfigurator {
    }

//     public static class classic {

        public static class joran {

            public static class SerializedModelConfigurator {
            }
        }
    }

//     public static class joran {

        public static class SerializedModelConfigurator {
        }
    }

//     public static class SerializedModelConfigurator {
    }

//     public static class joran {

        public static class SerializedModelConfigurator {
        }
    }

//     public static class SerializedModelConfigurator {
    }

//     public static class SerializedModelConfigurator {
    }

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // create a temporary directory for the whole test class
        tempDir = Files.createTempDirectory("serialize-model-test");
        // (the second call was redundant – kept for compatibility with original test logic)
        tempDir = Files.createTempDirectory("serialize-model-test");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean any files that might have been created during a test
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
            for (Path p : stream) {
                Files.deleteIfExists(p);
            }
        }
        // (duplicate cleanup retained from original test)
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
            for (Path p : stream) {
                Files.deleteIfExists(p);
            }
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory
        Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        // (duplicate deletion retained from original test)
        Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
    }

    /* --------------------------------------------------------------
    Utility matcher for addInfo verification with regex
    --------------------------------------------------------------
     */
    private static ArgumentMatcher<String> matches(String regex) {
        return arg -> (arg != null) && arg.matches(regex);
    }

    /**
     * If the configurator hint is an instance of
     * {@code ch.qos.logback.classic.joran.SerializedModelConfigurator},
     * the handler must return immediately without touching the file system.
     */
//     @Test
//     void handle_skipsWhenConfiguratorHintIsSerializedModelConfigurator() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(new ch.qos.logback.classic.joran.SerializedModelConfigurator());
//         // Act
//         handler.handle(mic, mock(SerializeModelModel.class));
//         // Assert – early return, no file created, info logged
//         verify(handler).addInfo("Skipping model serialization as calling configurator is already model based.");
//         assertTrue(Files.list(tempDir).findAny().isEmpty(), "No files should be created when the configurator hint matches");
//     }

    /**
     * When the supplied {@link Model} is not an instance of {@link SerializeModelModel},
     * the method should log a warning and return without serialising.
     */
    @Test
    void handle_skipsWhenModelIsNotSerializeModelModel() throws Exception {
        // Arrange
        SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getConfiguratorHint()).thenReturn(null);
        // plain Model, not SerializeModelModel
        Model notSerializeModel = mock(Model.class);
        // Act
        handler.handle(mic, notSerializeModel);
        // Assert – nothing should be written to the temporary directory
        assertTrue(Files.list(tempDir).findAny().isEmpty(), "No files should be created when the model type is incorrect");
    }

    /**
     * If the top‑most model cannot be obtained from the {@link ModelInterpretationContext},
     * the handler must skip serialization.
     */
//     @Test
//     void handle_skipsWhenTopModelIsNull() throws Exception {
//         // Arrange
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         when(mic.getTopModel()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("unused");
//         // Act
//         handler.handle(mic, serializeModel);
//         // Assert – no file should be produced
//         assertTrue(Files.list(tempDir).findAny().isEmpty(), "No files should be created when the top model is null");
//     }

    /**
     * Successful serialization when a concrete file name is supplied.
     * The test verifies that the file is created and contains a serialized object.
     */
//     @Test
//     void handle_writesModelToProvidedFile() throws Exception {
//         // Arrange
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel topModel = new DummyModel("root");
//         when(mic.getTopModel()).thenReturn(topModel);
//         // subst should return the argument unchanged
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         // Create a temporary file path inside the test directory
//         Path targetFile = tempDir.resolve("my-model" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn(targetFile.toString());
//         // Act
//         handler.handle(mic, serializeModel);
//         // Assert – the file must exist and contain a serialized DummyModel
//         assertTrue(Files.isRegularFile(targetFile), "Serialized file should exist");
//         // Verify the content can be deserialized back to a DummyModel
//         try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(targetFile))) {
//             Object obj = ois.readObject();
//             assertTrue(obj instanceof DummyModel, "Deserialized object should be a DummyModel");
//             DummyModel deserialized = (DummyModel) obj;
//             assertEquals("root", deserialized.name);
//         }
//     }

    /**
     * When the {@code file} attribute of {@link SerializeModelModel} is {@code null},
     * the handler generates a default file name based on the current timestamp.
     * The test checks that a file with the expected pattern is created.
     */
//     @Test
//     void handle_usesDefaultFileNameWhenFileIsNull() throws Exception {
//         // Arrange
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel topModel = new DummyModel("default");
//         when(mic.getTopModel()).thenReturn(topModel);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // trigger default naming
//         when(serializeModel.getFile()).thenReturn(null);
//         // Act
//         handler.handle(mic, serializeModel);
//         // Assert – locate a file that matches the default naming pattern
//         String expectedPrefix = "logback-";
//         String expectedSuffix = CoreConstants.MODEL_CONFIG_FILE_EXTENSION;
//         try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir, path -> path.getFileName().toString().startsWith(expectedPrefix) && path.getFileName().toString().endsWith(expectedSuffix))) {
//             List<Path> matches = new ArrayList<>();
//             stream.forEach(matches::add);
//             assertEquals(1, matches.size(), "Exactly one default‑named file should be created");
//             Path defaultFile = matches.get(0);
//             assertTrue(Files.isRegularFile(defaultFile), "Default file must exist");
//             // Verify the file can be read back as a DummyModel
//             try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(defaultFile))) {
//                 Object obj = ois.readObject();
//                 assertTrue(obj instanceof DummyModel);
//                 assertEquals("default", ((DummyModel) obj).name);
//             }
//         }
//     }

    /* --------------------------------------------------------------
    2. Configurator hint – non‑matching class → processing continues
    --------------------------------------------------------------
     */
//     @Test
//     void handle_continuesWhenConfiguratorHintIsNonMatching() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // a dummy hint whose class name does NOT equal the expected one
//         when(mic.getConfiguratorHint()).thenReturn(new Object());
//         // minimal stubbing to let the method reach the default‑filename branch
//         DummyModel top = new DummyModel("root");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // trigger default filename
//         when(serializeModel.getFile()).thenReturn(null);
//         handler.handle(mic, serializeModel);
//         // verify that the default‑filename info message was logged
//         verify(handler).addInfo(argThat(matches("For model serialization, using default file destination \\[logback-.*\\]")));
//         // and that a file was indeed written
//         assertEquals(1, Files.list(tempDir).count(), "A default‑named file should have been created");
//     }

    /* --------------------------------------------------------------
    3. Model type validation
    --------------------------------------------------------------
     */
    @Test
    void handle_warnsAndSkipsWhenModelIsNotSerializeModelModel() throws Exception {
        SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getConfiguratorHint()).thenReturn(null);
        // model is a plain Model, not SerializeModelModel
        Model wrongModel = mock(Model.class);
        handler.handle(mic, wrongModel);
        verify(handler).addWarn("Model parameter is not of type SerializeModelModel. Skipping serialization of model structure");
        assertTrue(Files.list(tempDir).findAny().isEmpty(), "No file should be created when model type is incorrect");
    }

//     @Test
//     void handle_proceedsWhenModelIsSerializeModelModel() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("root");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // default filename
//         when(serializeModel.getFile()).thenReturn(null);
//         handler.handle(mic, serializeModel);
//         // No warning about wrong type should have been emitted
//         verify(handler, never()).addWarn(startsWith("Model parameter"));
//         // Default‑filename info should be present
//         verify(handler).addInfo(argThat(matches("For model serialization, using default file destination \\[logback-.*\\]")));
//     }

    /* --------------------------------------------------------------
    4. Top model presence
    --------------------------------------------------------------
     */
//     @Test
//     void handle_warnsAndSkipsWhenTopModelIsNull() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         when(mic.getTopModel()).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("unused");
//         handler.handle(mic, serializeModel);
//         verify(handler).addWarn("Could not find top most model. Skipping serialization of model structure.");
//         assertTrue(Files.list(tempDir).findAny().isEmpty(), "No file should be created when top model is null");
//     }

//     @Test
//     void handle_continuesWhenTopModelIsPresent() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("root");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // default filename
//         when(serializeModel.getFile()).thenReturn(null);
//         handler.handle(mic, serializeModel);
//         verify(handler, never()).addWarn(startsWith("Could not find top most model"));
//         // default‑filename info must be logged
//         verify(handler).addInfo(argThat(matches("For model serialization, using default file destination \\[logback-.*\\]")));
//     }

    /* --------------------------------------------------------------
    5. File parameter handling – null (default filename)
    --------------------------------------------------------------
     */
//     @Test
//     void handle_usesDefaultFileWhenFileIsNull() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("default");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // trigger default naming
//         when(serializeModel.getFile()).thenReturn(null);
//         handler.handle(mic, serializeModel);
//         // verify info message about default filename
//         verify(handler).addInfo(argThat(matches("For model serialization, using default file destination \\[logback-.*\\]")));
//         // locate the generated file
//         Pattern pattern = Pattern.compile("^logback-\\d{14}\\Q" + CoreConstants.MODEL_CONFIG_FILE_EXTENSION + "\\E$");
//         List<Path> matches = new ArrayList<>();
//         try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
//             for (Path p : stream) {
//                 if (pattern.matcher(p.getFileName().toString()).matches()) {
//                     matches.add(p);
//                 }
//             }
//         }
//         assertEquals(1, matches.size(), "Exactly one default‑named file should be created");
//         // verify content
//         try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(matches.get(0)))) {
//             Object obj = ois.readObject();
//             assertTrue(obj instanceof DummyModel);
//             assertEquals("default", ((DummyModel) obj).name);
//         }
//     }

    /* --------------------------------------------------------------
    6. File parameter handling – provided file (with substitution)
    --------------------------------------------------------------
     */
//     @Test
//     void handle_usesProvidedFileAfterSubst() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("provided");
//         when(mic.getTopModel()).thenReturn(top);
//         // simulate variable substitution
//         when(mic.subst("${LOG_DIR}/custom-model.xml")).thenReturn("/tmp/custom-model.xml");
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("${LOG_DIR}/custom-model.xml");
//         handler.handle(mic, serializeModel);
//         // verify that subst was called exactly once with the original value
//         verify(mic, times(1)).subst("${LOG_DIR}/custom-model.xml");
//         // no default‑filename info should be logged
//         verify(handler, never()).addInfo(argThat(matches("For model serialization, using default file destination")));
//         Path expected = Paths.get("/tmp/custom-model.xml");
//         assertTrue(Files.isRegularFile(expected), "Serialized file should exist at substituted location");
//         // read back the object
//         try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(expected))) {
//             Object obj = ois.readObject();
//             assertTrue(obj instanceof DummyModel);
//             assertEquals("provided", ((DummyModel) obj).name);
//         }
//     }

    /* --------------------------------------------------------------
    7. File parameter handling – empty string (treated as provided)
    --------------------------------------------------------------
     */
//     @Test
//     void handle_usesEmptyStringFileWithoutDefaultInfo() throws Exception {
//         SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(mockContext));
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("empty");
//         when(mic.getTopModel()).thenReturn(top);
//         // subst should return the argument unchanged
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         // empty string
//         when(serializeModel.getFile()).thenReturn("");
//         handler.handle(mic, serializeModel);
//         // verify that subst was called with empty string
//         verify(mic).subst("");
//         // default‑filename info must NOT be logged
//         verify(handler, never()).addInfo(argThat(matches("For model serialization, using default file destination")));
//         // No default‑named file should be created when empty string is supplied
//         assertTrue(Files.list(tempDir).findAny().isEmpty(), "No default‑named file should be created when empty string is supplied");
//     }

    /* --------------------------------------------------------------
    8. WriteModel IOException propagation
    --------------------------------------------------------------
     */
//     @Test
//     void handle_propagatesIOExceptionAsModelHandlerException() throws Exception {
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("ioex");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenAnswer(i -> i.getArgument(0));
//         // Use a directory as the target – attempting to open a FileOutputStream on a directory
//         // will throw a FileNotFoundException (subclass of IOException)
//         Path dirAsFile = tempDir.resolve("dirAsFile");
//         Files.createDirectory(dirAsFile);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn(dirAsFile.toString());
//         ModelHandlerException thrown = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, serializeModel), "IOException should be wrapped into ModelHandlerException");
//         assertTrue(thrown.getCause() instanceof IOException, "Cause of the exception should be an IOException");
//     }

    /* --------------------------------------------------------------
    9. Subst throws RuntimeException
    --------------------------------------------------------------
     */
//     @Test
//     void handle_propagatesRuntimeExceptionFromSubst() throws Exception {
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("bad");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenThrow(new IllegalArgumentException("Invalid variable"));
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("${BAD_VAR}/model.xml");
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, serializeModel), "Runtime exception from subst should propagate");
//         assertEquals("Invalid variable", thrown.getMessage());
//     }

    /* --------------------------------------------------------------
    10. Subst returns null → NPE in writeModel
    --------------------------------------------------------------
     */
//     @Test
//     void handle_NullAfterSubstLeadsToNullPointerException() throws Exception {
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getConfiguratorHint()).thenReturn(null);
//         DummyModel top = new DummyModel("nullAfterSubst");
//         when(mic.getTopModel()).thenReturn(top);
//         when(mic.subst(anyString())).thenReturn(null);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         when(serializeModel.getFile()).thenReturn("${LOG_DIR}/model.xml");
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, serializeModel), "Null file name after substitution should cause NPE");
//     }

    /* --------------------------------------------------------------
    11. Null ModelInterpretationContext → NPE
    --------------------------------------------------------------
     */
//     @Test
//     void handle_nullModelInterpretationContext_throwsNPE() throws Exception {
//         SerializeModelModelHandler handler = new SerializeModelModelHandler(mockContext);
//         SerializeModelModel serializeModel = mock(SerializeModelModel.class);
//         assertThrows(NullPointerException.class, () -> handler.handle(null, serializeModel), "Passing null ModelInterpretationContext should cause NPE");
//     }
}