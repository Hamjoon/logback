package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.FileUtil;
import java.util.function.Supplier;
import org.xml.sax.Attributes;
// import ch.qos.logback.core.joran.action.ActionBase;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_2_Test {

    /**
     * Concrete configurator used for the tests.
     */
    private TestableConfigurator configurator;

    /**
     * Mocked Logback context.
     */
    @Mock
    private Context mockContext;

    /**
     * Holds the temporary file used by the successful‑path test.
     */
    private Path tempFilePath;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}.
     * All abstract methods are given no‑op bodies because the tests only
     * exercise {@code doConfigure(File)}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {

        /**
         * Supply a no‑op {@link ActionBase} for implicit actions.
         */
//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             Supplier<Action> noOpSupplier = () -> new ActionBase() {
// 
//                 @Override
//                 public void begin(InterpretationContext ic, String name, Attributes attributes) {
//                     // no‑op
//                 }
// 
//                 @Override
//                 public void end(InterpretationContext ic, String name) {
//                     // no‑op
//                 }
//             };
//             interpreter.setImplicitActionSupplier(noOpSupplier);
//         }

        /**
         * No rule selectors are needed for the tests.
         */
//         @Override
//         protected void addElementSelectorAndActionAssociations(RuleStore rs) {
//             // no‑op
//         }
        // No override of doConfigure(File) – the method in GenericXMLConfigurator
        // is final and already implements the required semantics.
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        configurator = spy(new TestableConfigurator());
        configurator.setContext(mockContext);
        tempFilePath = Files.createTempFile("logback-test", ".xml");
        Files.writeString(tempFilePath, "<configuration></configuration>");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (tempFilePath != null && Files.exists(tempFilePath)) {
            Files.delete(tempFilePath);
        }
    }

    /**
     * Verifies the happy‑path behaviour:
     * <ul>
     *   <li>The static helper {@code informContextOfURLUsedForConfiguration}
     *       is called with the configurator's context and the file URL.</li>
     *   <li>The {@code doConfigure(InputStream, String)} overload is invoked
     *       with the opened stream and the URL's external form.</li>
     * </ul>
     */
    @Test
    void doConfigure_validFile_delegatesCorrectly() throws Exception {
        File file = tempFilePath.toFile();
        try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
            configurator.doConfigure(file);
            URL expectedUrl = file.toURI().toURL();
            mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl), times(1));
            ArgumentCaptor<InputStream> isCaptor = ArgumentCaptor.forClass(InputStream.class);
            ArgumentCaptor<String> idCaptor = ArgumentCaptor.forClass(String.class);
            verify(configurator, times(1)).doConfigure(isCaptor.capture(), idCaptor.capture());
            try (InputStream is = isCaptor.getValue()) {
                assertTrue(is instanceof FileInputStream);
                assertEquals(expectedUrl.toExternalForm(), idCaptor.getValue());
            }
        }
    }

    /**
     * Verifies that an {@link IOException} while opening the file is wrapped
     * in a {@link JoranException} and that an error is reported via {@code addError}.
     */
//     @Test
//     void doConfigure_nonExistingFile_throwsJoranExceptionAndAddsError() {
//         File missingFile = new File("non‑existent‑file‑" + System.nanoTime() + ".xml");
//         assertFalse(missingFile.exists());
//         JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(missingFile));
//         assertTrue(thrown.getMessage().contains(missingFile.getPath()));
//         verify(configurator, times(1)).addError(contains(missingFile.getPath()), any(IOException.class));
//     }

//     @Test
//     void doConfigure_directoryFile_throwsJoranException() throws IOException {
//         Path dir = Files.createTempDirectory("logback-dir");
//         File dirFile = dir.toFile();
//         JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(dirFile));
//         assertTrue(thrown.getMessage().contains(dirFile.getPath()));
//         verify(configurator, times(1)).addError(contains(dirFile.getPath()), any(IOException.class));
//         Files.delete(dir);
//     }

//     @Test
//     void doConfigure_unreadableFile_throwsJoranException() throws IOException {
//         Path unreadable = Files.createTempFile("unreadable", ".xml");
//         Files.writeString(unreadable, "<configuration/>");
//         unreadable.toFile().setReadable(false);
//         JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(unreadable.toFile()));
//         assertTrue(thrown.getMessage().contains(unreadable.toString()));
//         verify(configurator, times(1)).addError(contains(unreadable.toString()), any(IOException.class));
//         unreadable.toFile().setReadable(true);
//         Files.delete(unreadable);
//     }

    /* --------------------------------------------------------------
     *  Null argument
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_nullFile_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((File) null));
    }

    /* --------------------------------------------------------------
     *  Exception thrown by the delegated overload
     * -------------------------------------------------------------- */
//     @Test
//     void doConfigure_delegateThrowsJoranException_streamClosed() throws Exception {
//         File file = tempFilePath.toFile();
//         doThrow(new JoranException("delegate failure")).when(configurator).doConfigure(any(InputStream.class), anyString());
//         JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(file));
//         assertEquals("delegate failure", thrown.getMessage());
//         ArgumentCaptor<InputStream> isCaptor = ArgumentCaptor.forClass(InputStream.class);
//         verify(configurator).doConfigure(isCaptor.capture(), anyString());
//         InputStream is = isCaptor.getValue();
//         assertThrows(IOException.class, is::read);
//     }

//     @Test
//     void doConfigure_delegateThrowsAndCloseFails_closeExceptionPrecedes() throws Exception {
//         File file = tempFilePath.toFile();
//         doThrow(new JoranException("delegate failure")).when(configurator).doConfigure(any(InputStream.class), anyString());
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> {
//             doThrow(new IOException("close error")).when(mock).close();
//         })) {
//             JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(file));
//             assertEquals("delegate failure", thrown.getMessage());
//             // the close‑error must be suppressed, not the cause
//             assertNull(thrown.getCause());
//             assertTrue(thrown.getSuppressed().length > 0);
//             assertEquals("close error", thrown.getSuppressed()[0].getMessage());
//         }
//     }

    /* --------------------------------------------------------------
     *  IOException on close (no delegate exception)
     * -------------------------------------------------------------- */
//     @Test
//     void doConfigure_closeThrowsIOException_isWrappedInJoranException() throws Exception {
//         File file = tempFilePath.toFile();
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> {
//             doThrow(new IOException("close error")).when(mock).close();
//         })) {
//             JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(file));
//             assertTrue(thrown.getMessage().contains("Could not close"));
//             assertTrue(thrown.getMessage().contains(file.getName()));
//             verify(configurator, times(1)).addError(contains(file.getName()), any(IOException.class));
//         }
//     }

    /* --------------------------------------------------------------
     *  SecurityException during URL conversion (propagated)
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_securityExceptionDuringUrlConversion_propagates() throws Exception {
        File file = tempFilePath.toFile();
        try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
            mockedStatic.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(any(), any())).thenThrow(new SecurityException("security denied"));
            SecurityException thrown = assertThrows(SecurityException.class, () -> configurator.doConfigure(file));
            assertEquals("security denied", thrown.getMessage());
        }
    }
}