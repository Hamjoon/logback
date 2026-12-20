package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context context;

    @Mock
    URL url;

    @Mock
    URLConnection urlConnection;

    @Mock
    InputStream inputStream;

    /**
     * The configurator under test – a spy so that we can stub the final method.
     */
    private GenericXMLConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for testing the {@code doConfigure(URL)} method.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class.
        configurator = spy(new TestConfigurator());
        configurator.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions for a clean state between tests.
        Mockito.reset(context, url, urlConnection, inputStream, configurator);
    }

    @Test
    void doConfigure_successfulExecution_closesInputStream() throws Exception {
        // -------------------------------------------------------------
        // given
        // -------------------------------------------------------------
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/config.xml");
        // Stub the heavy‑weight final method so the test focuses on the URL handling.
        // Requires mockito‑inline (or a similar mechanism that can mock final methods).
        doNothing().when(configurator).doConfigure(any(InputStream.class), any(String.class));
        // -------------------------------------------------------------
        // when
        // -------------------------------------------------------------
        configurator.doConfigure(url);
        // -------------------------------------------------------------
        // then
        // -------------------------------------------------------------
        // The input stream must be closed in the finally block.
        verify(inputStream).close();
        // Verify that the URL connection had caching disabled (as required by the code).
        verify(urlConnection).setUseCaches(false);
    }

    @Test
    void doConfigure_urlOpenFails_throwsJoranException() throws Exception {
        // -------------------------------------------------------------
        // given
        // -------------------------------------------------------------
        when(url.openConnection()).thenThrow(new IOException("network failure"));
        // -------------------------------------------------------------
        // when / then
        // -------------------------------------------------------------
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertTrue(je.getMessage().contains("Could not open URL"), "Exception message should indicate a URL opening problem");
    }

    @Test
    void doConfigure_successfulExecution_closesInputStream_andInvokesDelegate() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/valid-config.xml");
        // stub the heavy‑weight final method
        doNothing().when(configurator).doConfigure(any(InputStream.class), any(String.class));
        // when
        configurator.doConfigure(url);
        // then
        verify(urlConnection).setUseCaches(false);
        verify(inputStream).close();
        verify(configurator).doConfigure(eq(inputStream), eq("http://example.com/valid-config.xml"));
    }

    @Test
    void doConfigure_getInputStreamFails_throwsJoranException() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenThrow(new IOException("stream failure"));
        when(url.toExternalForm()).thenReturn("http://example.com/unreachable.xml");
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertTrue(je.getMessage().contains("Could not open URL"), "Message must contain the URL");
        assertEquals(IOException.class, je.getCause().getClass());
    }

    @Test
    void doConfigure_closeFails_throwsJoranException() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/config-with-close-failure.xml");
        doNothing().when(configurator).doConfigure(any(InputStream.class), any(String.class));
        doThrow(new IOException("close failure")).when(inputStream).close();
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertEquals("Could not close input stream", je.getMessage());
        assertEquals(IOException.class, je.getCause().getClass());
    }

    @Test
    void doConfigure_nullUrl_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((URL) null));
    }

    @Test
    void doConfigure_informContextOfURLUsedForConfiguration_isInvoked() throws Exception {
        // given
        try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
            when(url.openConnection()).thenReturn(urlConnection);
            when(urlConnection.getInputStream()).thenReturn(inputStream);
            when(url.toExternalForm()).thenReturn("http://example.com/valid-config.xml");
            doNothing().when(configurator).doConfigure(any(InputStream.class), any(String.class));
            // when
            configurator.doConfigure(url);
            // then
            mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(context), eq(url)), times(1));
        }
    }

    @Test
    void doConfigure_delegateThrowsJoranException_propagatesAndClosesStream() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/exception-during-config.xml");
        JoranException delegateEx = new JoranException("delegate failure");
        doThrow(delegateEx).when(configurator).doConfigure(eq(inputStream), anyString());
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertSame(delegateEx, je);
        verify(inputStream).close();
    }

    @Test
    void doConfigure_delegateThrowsJoranException_andCloseFails_throwsCloseFailureJoranException() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/exception-and-close-failure.xml");
        JoranException delegateEx = new JoranException("delegate failure");
        doThrow(delegateEx).when(configurator).doConfigure(eq(inputStream), anyString());
        doThrow(new IOException("close failure")).when(inputStream).close();
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertEquals("Could not close input stream", je.getMessage());
        assertEquals(IOException.class, je.getCause().getClass());
    }

    @Test
    void doConfigure_securityExceptionOnOpenConnection_propagates() throws Exception {
        // given
        when(url.openConnection()).thenThrow(new SecurityException("security breach"));
        // when / then
        assertThrows(SecurityException.class, () -> configurator.doConfigure(url));
    }

    @Test
    void doConfigure_securityExceptionOnSetUseCaches_propagates() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        doThrow(new SecurityException("set cache denied")).when(urlConnection).setUseCaches(false);
        // when / then
        assertThrows(SecurityException.class, () -> configurator.doConfigure(url));
    }

    @Test
    void doConfigure_delegateThrowsRuntimeException_propagatesAndClosesStream() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/runtime-exception-delegate.xml");
        RuntimeException runtimeEx = new NullPointerException("runtime failure");
        doThrow(runtimeEx).when(configurator).doConfigure(eq(inputStream), anyString());
        // when / then
        RuntimeException re = assertThrows(RuntimeException.class, () -> configurator.doConfigure(url));
        assertSame(runtimeEx, re);
        verify(inputStream).close();
    }

    @Test
    void doConfigure_delegateThrowsRuntimeException_andCloseFails_throwsCloseFailureJoranException() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(inputStream);
        when(url.toExternalForm()).thenReturn("http://example.com/runtime-exception-and-close-failure.xml");
        RuntimeException runtimeEx = new IllegalStateException("delegate runtime");
        doThrow(runtimeEx).when(configurator).doConfigure(eq(inputStream), anyString());
        doThrow(new IOException("close failure")).when(inputStream).close();
        // when / then
        JoranException je = assertThrows(JoranException.class, () -> configurator.doConfigure(url));
        assertEquals("Could not close input stream", je.getMessage());
        assertEquals(IOException.class, je.getCause().getClass());
    }

    @Test
    void doConfigure_nullInputStreamFromURLConnection_propagatesNPEFromDelegate() throws Exception {
        // given
        when(url.openConnection()).thenReturn(urlConnection);
        when(urlConnection.getInputStream()).thenReturn(null);
        when(url.toExternalForm()).thenReturn("http://example.com/null-inputstream.xml");
        // Simulate that the delegate throws NPE when receiving null
        doThrow(new NullPointerException("null stream")).when(configurator).doConfigure(isNull(), anyString());
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.doConfigure(url));
        assertEquals("null stream", npe.getMessage());
    }

    @Test
    void doConfigure_informContextThrowsRuntimeException_propagates() throws Exception {
        // given
        try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
            mockedStatic.when(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(eq(context), eq(url))).thenThrow(new IllegalStateException("informContext failure"));
            when(url.openConnection()).thenReturn(urlConnection);
            when(urlConnection.getInputStream()).thenReturn(inputStream);
            when(url.toExternalForm()).thenReturn("http://example.com/exception-in-informContext.xml");
            // when / then
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(url));
            assertEquals("informContext failure", ise.getMessage());
        }
    }
}
