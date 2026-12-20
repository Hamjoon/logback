package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.*;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_6_Test {

    /**
     * Concrete subclass used only for testing – it provides no‑op implementations
     * of the abstract methods required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test
        }
    }

    /**
     * InputStream that records whether {@link #close()} has been invoked.
     */
    private static class CloseTrackingInputStream extends InputStream {

        private final InputStream delegate;

        private boolean closed = false;

        CloseTrackingInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * InputStream that throws {@link IOException} on any read operation.
     */
    private static class FailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced read failure");
        }
    }

    /**
     * Supplies the normal / edge‑case matrix described in the JSON spec.
     */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// standard case
        Arguments.of("Standard case – non‑null stream & non‑null systemId", new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)), "http://example.com/config.xml"), // null InputStream
        Arguments.of("Edge case – null InputStream, non‑null systemId", null, "file:/tmp/config.xml"), // null systemId
        Arguments.of("Edge case – non‑null InputStream, null systemId", new ByteArrayInputStream("config".getBytes(StandardCharsets.UTF_8)), null), // empty systemId string
        Arguments.of("Edge case – empty systemId string", new ByteArrayInputStream("empty".getBytes(StandardCharsets.UTF_8)), ""), // zero‑byte InputStream
        Arguments.of("Edge case – zero‑byte InputStream", new ByteArrayInputStream(new byte[0]), "urn:empty"), // both arguments null
        Arguments.of("Both arguments null", null, null), // systemId consisting only of whitespace
        Arguments.of("Whitespace‑only systemId", new ByteArrayInputStream("test".getBytes(StandardCharsets.UTF_8)), "   "), // very long systemId (10,000 characters)
        Arguments.of("Very long systemId", new ByteArrayInputStream("large".getBytes(StandardCharsets.UTF_8)), "a".repeat(10_000)), // Unicode systemId
        Arguments.of("Unicode systemId", new ByteArrayInputStream("unicode".getBytes(StandardCharsets.UTF_8)), "配置.xml"));
    }

    /**
     * Supplies the exception‑propagation matrix from the JSON spec.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// subclass throws for a normal stream
        Arguments.of("Exception propagation – normal stream", new ByteArrayInputStream("valid".getBytes(StandardCharsets.UTF_8)), "http://example.com/config.xml"), // both arguments null
        Arguments.of("Exception propagation – both arguments null", null, null), // InputStream that throws IOException on read (simulated by delegating
        // the exception to the stubbed doConfigure which throws JoranException)
        Arguments.of("Exception propagation – InputStream that fails on read", new FailingInputStream(), "file:/tmp/config.xml"));
    }

    @Test
    void doConfigure_InputStreamAndSystemId_DelegatesWithCorrectInputSource() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        byte[] xml = "<configuration></configuration>".getBytes(StandardCharsets.UTF_8);
        InputStream inputStream = new ByteArrayInputStream(xml);
        String expectedSystemId = "testSystemId";
        // Create a real instance and then spy on it so we can capture the call
        TestConfigurator realConfigurator = new TestConfigurator();
        GenericXMLConfigurator spyConfigurator = spy(realConfigurator);
        // Capture the InputSource passed to the final doConfigure(InputSource) method
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        // Stub the final method – we only want to capture the argument, not execute the real logic
        doNothing().when(spyConfigurator).doConfigure(any(InputSource.class));
        // ----- WHEN ----------------------------------------------------------
        spyConfigurator.doConfigure(inputStream, expectedSystemId);
        // ----- THEN ----------------------------------------------------------
        // Verify that the delegating method was called exactly once with an InputSource
        verify(spyConfigurator, times(1)).doConfigure(captor.capture());
        InputSource capturedSource = captor.getValue();
        assertNotNull(capturedSource, "InputSource should not be null");
        assertEquals(expectedSystemId, capturedSource.getSystemId(), "System ID should be set on the InputSource");
        assertSame(inputStream, capturedSource.getByteStream(), "The original InputStream must be forwarded unchanged");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalCases")
    void doConfigure_DelegatesCorrectly(String description, InputStream inputStream, String systemId) throws Exception {
        // GIVEN
        TestConfigurator real = new TestConfigurator();
        GenericXMLConfigurator spy = spy(real);
        // capture the InputSource passed to the final method
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        doNothing().when(spy).doConfigure(any(InputSource.class));
        // WHEN
        spy.doConfigure(inputStream, systemId);
        // THEN
        verify(spy, times(1)).doConfigure(captor.capture());
        InputSource captured = captor.getValue();
        assertNotNull(captured, "InputSource must not be null");
        assertSame(inputStream, captured.getByteStream(), "The original InputStream must be forwarded unchanged");
        assertEquals(systemId, captured.getSystemId(), "SystemId must be set exactly as supplied");
    }

    @Test
    void doConfigure_DoesNotCloseProvidedStream() throws Exception {
        // GIVEN
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        CloseTrackingInputStream tracking = new CloseTrackingInputStream(data);
        String systemId = "http://example.org/config.xml";
        TestConfigurator real = new TestConfigurator();
        GenericXMLConfigurator spy = spy(real);
        doNothing().when(spy).doConfigure(any(InputSource.class));
        // WHEN
        spy.doConfigure(tracking, systemId);
        // THEN
        assertFalse(tracking.isClosed(), "Configurator must not close the supplied InputStream");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionCases")
    void doConfigure_PropagatesJoranException(String description, InputStream inputStream, String systemId)throws Exception {
        // GIVEN
        TestConfigurator real = new TestConfigurator();
        GenericXMLConfigurator spy = spy(real);
        // make the final delegation throw a JoranException
        doThrow(new JoranException("forced by test")).when(spy).doConfigure(any(InputSource.class));
        // WHEN / THEN
        JoranException thrown = assertThrows(JoranException.class, () -> spy.doConfigure(inputStream, systemId), "JoranException must propagate to the caller");
        assertEquals("forced by test", thrown.getMessage());
        // verify that delegation happened exactly once
        verify(spy, times(1)).doConfigure(any(InputSource.class));
    }
}