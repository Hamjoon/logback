package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;
import java.io.InputStream;
import java.net.*;
import java.util.List;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.Context;
import java.io.FileNotFoundException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_2_Test {

    private TestConfigurator configurator;

    private MockedStatic<GenericXMLConfigurator> staticMock;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for tests
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = spy(new TestConfigurator());
        // Mock the static method that informs the context about the configuration URL.
        staticMock = Mockito.mockStatic(GenericXMLConfigurator.class);
        staticMock.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(any(), any())).thenAnswer(invocation -> null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        staticMock.close();
    }

    /**
     * When the supplied {@code File} cannot be opened, {@code doConfigure(File)} must
     * add an error to the configurator and throw a {@link JoranException}.
     */
    @Test
    void testDoConfigure_FileNotFound_ThrowsJoranExceptionAndAddsError() {
        // Given: a non‑existent file
        File missingFile = new File("non_existent_file_12345.xml");
        assertFalse(missingFile.exists(), "Test precondition: file must not exist");
        // When / Then
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(missingFile), "Expected JoranException when file cannot be opened");
        // Verify that an error was added with a message containing the file path
        verify(configurator, times(1)).addError(contains(missingFile.getPath()), any(IOException.class));
        // The original cause should be the IOException from FileInputStream
        assertTrue(thrown.getCause() instanceof IOException, "The cause of the JoranException should be an IOException");
    }

    /**
     * When a valid file is supplied, {@code doConfigure(File)} should:
     * <ul>
     *   <li>inform the context of the configuration URL (static method)</li>
     *   <li>open a {@link FileInputStream}</li>
     *   <li>delegate to the final {@code doConfigure(InputStream, String)} method</li>
     *   <li>close the stream (handled in finally block)</li>
     * </ul>
     */
    @Test
    void testDoConfigure_ValidFile_DelegatesToDoConfigureInputStream() throws Exception {
        // Given: a temporary file with minimal (well‑formed) XML content
        Path tempPath = Files.createTempFile("logback-test", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        // Mock the final method doConfigure(InputStream, String) to avoid real parsing
        doNothing().when(configurator).doConfigure(any(FileInputStream.class), anyString());
        // When
        configurator.doConfigure(tempFile);
        // Then
        // Verify the static helper was called with the configurator's context and the file URL
        URL expectedUrl = tempFile.toURI().toURL();
        staticMock.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(configurator.getContext()), eq(expectedUrl)), times(1));
        // Verify delegation to the final overload
        verify(configurator, times(1)).doConfigure(any(FileInputStream.class), eq(expectedUrl.toExternalForm()));
    }

    @Test
    void testDoConfigure_IOExceptionOnClose_ThrowsJoranExceptionAndAddsError() throws Exception {
        // Create a real temporary file (will be opened successfully)
        Path tempPath = Files.createTempFile("logback-close-failure", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        // Mock the construction of FileInputStream so that close() throws IOException
        try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> doThrow(new IOException("mock close failure")).when(mock).close())) {
            // Ensure the overload does nothing (we only care about the finally block)
            doNothing().when(configurator).doConfigure(any(InputStream.class), anyString());
            JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(tempFile), "Expected JoranException because close() fails");
            // Verify that the error was logged with a message containing "Could not close"
            verify(configurator, times(1)).addError(contains("Could not close"), any(IOException.class));
            // The cause of the thrown JoranException must be the IOException from close()
            assertTrue(thrown.getCause() instanceof IOException);
            assertEquals("mock close failure", thrown.getCause().getMessage());
        }
    }

    @Test
    void testDoConfigure_NullFile_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((File) null), "Passing null should result in NPE");
        // No interaction with static helper should have happened
        staticMock.verifyNoInteractions();
    }

    @Test
    void testDoConfigure_DelegatedMethodThrowsJoranException_StreamClosesCleanly() throws Exception {
        Path tempPath = Files.createTempFile("logback-delegate-exception", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        // Mock the constructor to obtain a real FileInputStream we can verify close()
        try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> {
            // let close() behave normally
        })) {
            JoranException delegateException = new JoranException("delegate failure");
            doThrow(delegateException).when(configurator).doConfigure(any(InputStream.class), anyString());
            JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(tempFile), "Delegate exception should propagate");
            assertSame(delegateException, thrown, "The original JoranException must be re‑thrown");
            // Verify that the stream was closed (close() called once)
            FileInputStream created = mocked.constructed().get(0);
            verify(created, times(1)).close();
        }
    }

    @Test
    void testDoConfigure_DelegateThrowsAndCloseFails_ThrowsCloseJoranException() throws Exception {
        Path tempPath = Files.createTempFile("logback-both-failure", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> {
            doThrow(new IOException("close failure")).when(mock).close();
        })) {
            JoranException delegateException = new JoranException("delegate failure");
            doThrow(delegateException).when(configurator).doConfigure(any(InputStream.class), anyString());
            JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(tempFile), "Exception from close() should dominate");
            // Message must contain "Could not close"
            assertTrue(thrown.getMessage().contains("Could not close"));
            // Cause must be the IOException from close()
            assertTrue(thrown.getCause() instanceof IOException);
            assertEquals("close failure", thrown.getCause().getMessage());
            // The original delegate exception is not propagated
            assertNotSame(delegateException, thrown);
        }
    }

    @Test
    void testDoConfigure_FileWithSpecialChars_URLEncodedCorrectly() throws Exception {
        // Create a temp file whose name contains spaces and a percent sign
        Path tempPath = Files.createTempFile("logback space %", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File specialFile = tempPath.toFile();
        specialFile.deleteOnExit();
        doNothing().when(configurator).doConfigure(any(FileInputStream.class), anyString());
        configurator.doConfigure(specialFile);
        // should be correctly encoded
        URL expectedUrl = specialFile.toURI().toURL();
        staticMock.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(configurator.getContext()), eq(expectedUrl)), times(1));
    }

    @Test
    void testDoConfigure_UnreadableFile_ThrowsJoranException() throws Exception {
        Path tempPath = Files.createTempFile("logback-unreadable", ".xml");
        Files.writeString(tempPath, "<configuration></configuration>");
        File unreadable = tempPath.toFile();
        unreadable.deleteOnExit();
        // Remove read permissions (platform dependent)
        unreadable.setReadable(false, false);
        try {
            JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(unreadable), "Expected JoranException for unreadable file");
            assertTrue(thrown.getMessage().contains("Could not open"));
            assertTrue(thrown.getCause() instanceof FileNotFoundException);
            verify(configurator, times(1)).addError(contains(unreadable.getPath()), any(FileNotFoundException.class));
        } finally {
            // Restore permissions for cleanup
            unreadable.setReadable(true, false);
        }
    }

    @Test
    void testDoConfigure_MalformedURLExceptionWrappedInJoranException() throws Exception {
        // Mock a File whose toURI().toURL() throws MalformedURLException
        File mockFile = mock(File.class);
        URI mockUri = mock(URI.class);
        when(mockFile.toURI()).thenReturn(mockUri);
        when(mockUri.toURL()).thenThrow(new MalformedURLException("bad url"));
        // The method will attempt file.getPath() in the catch block; stub it to avoid NPE
        when(mockFile.getPath()).thenReturn("mockedPath");
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(mockFile), "MalformedURLException should be wrapped in JoranException");
        assertTrue(thrown.getMessage().contains("Could not open"));
        assertTrue(thrown.getCause() instanceof MalformedURLException);
        verify(configurator, times(1)).addError(contains("mockedPath"), any(MalformedURLException.class));
    }

    @Test
    void testDoConfigure_SecurityExceptionPropagates() throws Exception {
        File mockFile = mock(File.class);
        // Simulate SecurityException when toURI() is called
        when(mockFile.toURI()).thenThrow(new SecurityException("access denied"));
        // The method should not catch SecurityException, so it propagates
        SecurityException thrown = assertThrows(SecurityException.class, () -> configurator.doConfigure(mockFile), "SecurityException must propagate unchanged");
        assertEquals("access denied", thrown.getMessage());
        // No error should be added because the exception is unchecked
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
        staticMock.verifyNoInteractions();
    }
}
