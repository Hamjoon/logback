package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_Test {

    @Mock
    URL mockUrl;

    @Mock
    URLConnection mockConn;

    @Mock
    InputStream mockIn;

    @Mock
    Context mockContext;

    TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for testing the {@code doConfigure(URL)} method.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule associations needed for these tests
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a spy of the concrete configurator so we can verify protected calls
        configurator = spy(new TestConfigurator());
        configurator.setContext(mockContext);
        // Default stubbing for URL handling – make them lenient so they don't trigger
        // UnnecessaryStubbingException in tests that don't need them.
        lenient().when(mockUrl.openConnection()).thenReturn(mockConn);
        lenient().when(mockConn.getInputStream()).thenReturn(mockIn);
        // Stub the delegate doConfigure(InputStream, String) to do nothing.
        // Use lenient stubbing and match any (including null) second argument
        // to avoid strict‑stubbing failures in tests where the method is not
        // exercised or where the second argument may be null.
        lenient().doNothing().when(configurator).doConfigure(any(InputStream.class), any());
    }

    @Test
    void testDoConfigureSuccessful() throws Exception {
        // Act
        configurator.doConfigure(mockUrl);
        // Assert – verify interaction with URLConnection
        verify(mockConn, times(1)).setUseCaches(false);
        // Verify that the InputStream is closed in the finally block
        verify(mockIn, times(1)).close();
        // No error should have been reported
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void testDoConfigureIOExceptionOnOpenStream() throws Exception {
        // Arrange – make getInputStream throw an IOException
        IOException ioException = new IOException("boom");
        when(mockConn.getInputStream()).thenThrow(ioException);
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        // The message should contain the URL information
        assertTrue(thrown.getMessage().contains("Could not open URL"));
        // Verify that addError was called with the appropriate message and cause
        verify(configurator, times(1)).addError(contains("Could not open URL"), eq(ioException));
        // Since the stream was never obtained, close should not be called
        verifyNoInteractions(mockIn);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureIOExceptionOnClose() throws Exception {
        // Arrange – make close() throw an IOException
        IOException closeException = new IOException("close-failure");
        doThrow(closeException).when(mockIn).close();
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertEquals("Could not close input stream", thrown.getMessage());
        verify(configurator, times(1)).addError(eq("Could not close input stream"), eq(closeException));
        // The delegated configuration should still have been invoked once
        verify(configurator, times(1)).doConfigure(eq(mockIn), any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureNullUrl() {
        // Cast null to URL to disambiguate overload resolution
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((URL) null));
        // No interaction with configurator's error handling
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureIOExceptionFromOpenConnection() throws Exception {
        IOException ioe = new IOException("cannot open connection");
        when(mockUrl.openConnection()).thenThrow(ioe);
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertTrue(thrown.getMessage().contains("Could not open URL"));
        verify(configurator, times(1)).addError(contains("Could not open URL"), eq(ioe));
        // setUseCaches and getInputStream must never be called
        verifyNoMoreInteractions(mockConn);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureNullURLConnection() throws Exception {
        when(mockUrl.openConnection()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> configurator.doConfigure(mockUrl));
        // No error should be logged because the NPE is not caught
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureRuntimeExceptionFromSetUseCaches() throws Exception {
        IllegalStateException runtime = new IllegalStateException("bad caches");
        doThrow(runtime).when(mockConn).setUseCaches(false);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(runtime, thrown);
        // No JoranException or addError should be triggered
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureNullInputStream() throws Exception {
        when(mockConn.getInputStream()).thenReturn(null);
        // Simulate downstream failure when a null InputStream is passed
        lenient().doThrow(new NullPointerException("null stream")).when(configurator).doConfigure(isNull(), any());
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> configurator.doConfigure(mockUrl));
        assertEquals("null stream", thrown.getMessage());
        // The close() call is on a null reference, so it is never invoked
        verify(mockIn, never()).close();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureFileUrlSuccessful() throws Exception {
        // Prepare a file URL (the actual protocol does not matter for the test)
        when(mockUrl.toExternalForm()).thenReturn("file:/tmp/logback-test-config.xml");
        try (MockedStatic<GenericXMLConfigurator> staticMock = mockStatic(GenericXMLConfigurator.class)) {
            // Stub static helper to do nothing
            staticMock.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(mockContext), eq(mockUrl))).thenAnswer(invocation -> null);
            configurator.doConfigure(mockUrl);
            // Verify static helper was called once with the correct arguments
            staticMock.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, mockUrl), times(1));
        }
        // Verify normal interaction with the connection and stream
        verify(mockConn, times(1)).setUseCaches(false);
        verify(mockIn, times(1)).close();
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureSecurityExceptionFromOpenConnection() throws Exception {
        SecurityException secEx = new SecurityException("not allowed");
        when(mockUrl.openConnection()).thenThrow(secEx);
        SecurityException thrown = assertThrows(SecurityException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(secEx, thrown);
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureRuntimeExceptionFromOpenConnection() throws Exception {
        IllegalArgumentException runtime = new IllegalArgumentException("bad URL");
        when(mockUrl.openConnection()).thenThrow(runtime);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(runtime, thrown);
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureRuntimeExceptionFromInformContext() throws Exception {
        RuntimeException runtime = new RuntimeException("inform failed");
        try (MockedStatic<GenericXMLConfigurator> staticMock = mockStatic(GenericXMLConfigurator.class)) {
            staticMock.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(mockContext), eq(mockUrl))).thenThrow(runtime);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.doConfigure(mockUrl));
            assertSame(runtime, thrown);
            // The method should not have logged an error because the exception occurs before any logging
            verify(configurator, never()).addError(anyString(), any(Throwable.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureDelegateThrowsJoranException() throws Exception {
        JoranException delegateEx = new JoranException("delegate failure");
        lenient().doThrow(delegateEx).when(configurator).doConfigure(any(InputStream.class), any());
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        // The same exception should propagate
        assertSame(delegateEx, thrown);
        // The InputStream must still be closed
        verify(mockIn, times(1)).close();
        // No additional error logging should happen (the delegate already reported errors if needed)
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureDelegateThrowsRuntimeException() throws Exception {
        IllegalStateException runtime = new IllegalStateException("delegate runtime");
        lenient().doThrow(runtime).when(configurator).doConfigure(any(InputStream.class), any());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(runtime, thrown);
        // Stream must still be closed despite the unchecked exception
        verify(mockIn, times(1)).close();
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testDoConfigureRuntimeExceptionOnClose() throws Exception {
        IllegalStateException runtime = new IllegalStateException("close runtime");
        doThrow(runtime).when(mockIn).close();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(runtime, thrown);
        // No JoranException should be wrapped, and addError should not be called
        verify(configurator, never()).addError(anyString(), any(Throwable.class));
    }
}
