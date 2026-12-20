package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_Test {

    @Mock
    private Context mockContext;

    @Mock
    private URL mockUrl;

    @Mock
    private URLConnection mockConnection;

    @Mock
    private InputStream mockInputStream;

    private TestableGenericXMLConfigurator configurator;

    /**
     * Concrete class used only for testing – all abstract methods are given empty bodies.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {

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
        configurator = Mockito.spy(new TestableGenericXMLConfigurator());
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        Mockito.reset(mockContext, mockUrl, mockConnection, mockInputStream);
    }

    @Test
    void doConfigure_successfulPath_callsDoConfigureWithInputStream() throws Exception {
        // Arrange – URL opens a connection that returns a known InputStream.
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        // setUseCaches is a void method – just ensure it does not throw.
        doNothing().when(mockConnection).setUseCaches(false);
        when(mockConnection.getInputStream()).thenReturn(mockInputStream);
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        // Stub the final overload so that we do not execute the real XML parsing logic.
        // Mockito‑inline (or a similar setup) is required for mocking final methods.
        doNothing().when(configurator).doConfigure(eq(mockInputStream), eq("file:/dummy.xml"));
        // Act
        configurator.doConfigure(mockUrl);
        // Assert – the overload was invoked with the expected arguments.
        verify(configurator, times(1)).doConfigure(eq(mockInputStream), eq("file:/dummy.xml"));
        // Verify that the stream was closed (the finally block runs).
        verify(mockInputStream, times(1)).close();
    }

    @Test
    void doConfigure_urlOpenThrowsIOException_throwsJoranException() throws Exception {
        // Arrange – simulate a failure while opening the connection.
        when(mockUrl.openConnection()).thenThrow(new IOException("cannot open"));
        // Act & Assert
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertTrue(je.getMessage().contains("Could not open URL"));
        // The underlying cause should be the original IOException.
        assertTrue(je.getCause() instanceof IOException);
    }

    @Test
    void doConfigure_closeThrowsIOException_throwsJoranException() throws Exception {
        // Arrange – a normal connection/input stream, but closing the stream fails.
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        doNothing().when(mockConnection).setUseCaches(false);
        when(mockConnection.getInputStream()).thenReturn(mockInputStream);
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        // Stub the final overload to do nothing (so we reach the finally block).
        doNothing().when(configurator).doConfigure(eq(mockInputStream), anyString());
        // Make close() throw.
        doThrow(new IOException("close failed")).when(mockInputStream).close();
        // Act & Assert
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertTrue(je.getMessage().contains("Could not close input stream"));
        assertTrue(je.getCause() instanceof IOException);
    }

    @Test
    void doConfigure_getInputStreamThrowsIOException_throwsJoranException() throws Exception {
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        doNothing().when(mockConnection).setUseCaches(false);
        when(mockConnection.getInputStream()).thenThrow(new IOException("stream failed"));
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertTrue(je.getMessage().contains("Could not open URL"));
        assertTrue(je.getCause() instanceof IOException);
    }

    @Test
    void doConfigure_closeThrowsRuntimeException_propagatesUnwrapped() throws Exception {
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        doNothing().when(mockConnection).setUseCaches(false);
        when(mockConnection.getInputStream()).thenReturn(mockInputStream);
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        // Inner configuration succeeds.
        doNothing().when(configurator).doConfigure(eq(mockInputStream), anyString());
        doThrow(new IllegalStateException("stream already closed")).when(mockInputStream).close();
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(mockUrl));
        assertEquals("stream already closed", ise.getMessage());
    }

    /* --------------------------------------------------------------
     *  Null / invalid arguments
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_nullUrl_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((URL) null));
    }

    /* --------------------------------------------------------------
     *  SecurityException handling
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_openConnectionThrowsSecurityException_propagates() throws Exception {
        when(mockUrl.openConnection()).thenThrow(new SecurityException("access denied"));
        SecurityException se = assertThrows(SecurityException.class, () -> configurator.doConfigure(mockUrl));
        assertEquals("access denied", se.getMessage());
    }

    @Test
    void doConfigure_setUseCachesThrowsSecurityException_propagates() throws Exception {
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        doThrow(new SecurityException("caching not allowed")).when(mockConnection).setUseCaches(false);
        SecurityException se = assertThrows(SecurityException.class, () -> configurator.doConfigure(mockUrl));
        assertEquals("caching not allowed", se.getMessage());
    }

    /* --------------------------------------------------------------
     *  verify caching disabled order
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_cachingDisabled_beforeGetInputStream() throws Exception {
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        when(mockConnection.getInputStream()).thenReturn(mockInputStream);
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        doNothing().when(configurator).doConfigure(any(InputStream.class), anyString());
        configurator.doConfigure(mockUrl);
        InOrder inOrder = inOrder(mockConnection);
        inOrder.verify(mockConnection).setUseCaches(false);
        inOrder.verify(mockConnection).getInputStream();
    }

    /* --------------------------------------------------------------
     *  RuntimeException from informContextOfURLUsedForConfiguration
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_informContextThrowsRuntimeException_propagates() throws Exception {
        // Mock the static helper to throw NPE.
        try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
            mockedStatic.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(any(), any())).thenThrow(new NullPointerException("context is null"));
            // The URL itself does not need to be opened because the exception occurs first.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.doConfigure(mockUrl));
            assertEquals("context is null", npe.getMessage());
            // Verify that we never tried to open the connection.
            verifyNoInteractions(mockUrl);
        }
    }

    /* --------------------------------------------------------------
     *  JoranException from delegated configuration
     * -------------------------------------------------------------- */
    @Test
    void doConfigure_delegatedDoConfigureThrowsJoranException_propagatesAndClosesStream() throws Exception {
        when(mockUrl.openConnection()).thenReturn(mockConnection);
        doNothing().when(mockConnection).setUseCaches(false);
        when(mockConnection.getInputStream()).thenReturn(mockInputStream);
        when(mockUrl.toExternalForm()).thenReturn("file:/dummy.xml");
        JoranException inner = new JoranException("configuration failed");
        doThrow(inner).when(configurator).doConfigure(eq(mockInputStream), eq("file:/dummy.xml"));
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(mockUrl));
        assertSame(inner, je);
        // The finally block must still close the stream.
        verify(mockInputStream, times(1)).close();
    }
}