package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_populateSaxEventRecorder_Test {

    @Mock
    Context // mock of the Logback Context
    mockContext;

    private TestConfigurator configurator;

    /**
     * a minimal concrete implementation of the abstract class under test
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for this test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase provides setContext(..)
        configurator.setContext(mockContext);
    }

    @Test
    void populateSaxEventRecorder_recordsEventsFromInputSource() throws JoranException {
        // GIVEN – a tiny, well‑formed XML document
        String xml = "<configuration></configuration>";
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        InputSource inputSource = new InputSource(bais);
        inputSource.setSystemId("test-xml");
        // WHEN – the method under test is invoked
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // THEN – a recorder is returned and it contains at least one SAX event
        assertNotNull(recorder, "Recorder should not be null");
        // the concrete type is List<SaxEvent>
        List<?> events = recorder.getSaxEventList();
        assertNotNull(events, "Event list should not be null");
        assertFalse(events.isEmpty(), "Event list should contain at least one event");
    }

    @Test
    void populateSaxEventRecorder_largeWellFormedXml() throws JoranException {
        // GIVEN – a more complex, well‑formed configuration XML
        String xml = "<configuration>" + "<appender name=\"A1\" class=\"ch.qos.logback.core.ConsoleAppender\">" + "<encoder><pattern>%msg%n</pattern></encoder>" + "</appender>" + "<logger name=\"test\" level=\"DEBUG\"/>" + "<root level=\"INFO\"><appender-ref ref=\"A1\"/></root>" + "</configuration>";
        InputSource inputSource = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        // WHEN
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // THEN – the recorder should contain a non‑trivial number of events (>5)
        List<?> events = recorder.getSaxEventList();
        assertNotNull(events, "Event list should not be null");
        assertTrue(events.size() > 5, "Expected more than 5 SAX events for a complex XML, but got " + events.size());
    }

    @Test
    void populateSaxEventRecorder_readerBasedInputSource() throws JoranException {
        // GIVEN – InputSource that supplies a Reader instead of a byte stream
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));
        // WHEN
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // THEN
        List<?> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertFalse(events.isEmpty(), "Events should be recorded from Reader based InputSource");
    }

    @Test
    void populateSaxEventRecorder_systemIdFileUrl() throws Exception {
        // GIVEN – a temporary file containing a valid XML configuration
        File tempFile = Files.createTempFile("valid-config", ".xml").toFile();
        tempFile.deleteOnExit();
        String xml = "<configuration></configuration>";
        Files.writeString(tempFile.toPath(), xml, StandardCharsets.UTF_8);
        String systemId = tempFile.toURI().toURL().toString();
        InputSource inputSource = new InputSource(systemId);
        // WHEN
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // THEN
        List<?> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertFalse(events.isEmpty(), "Events should be recorded from systemId URL");
    }

    @Test
    void populateSaxEventRecorder_contextPropagationVerification() throws JoranException {
        // GIVEN – a simple XML InputSource
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        // WHEN
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);
        // THEN – the recorder should hold the same Context instance that was set on the configurator
        assertSame(mockContext, recorder.getContext(), "Recorder's context must be the same as the configurator's context");
    }

    @Test
    void populateSaxEventRecorder_nullInputSource_throwsException() {
        // GIVEN – a null InputSource
        InputSource inputSource = null;
        // WHEN / THEN – expect a NullPointerException (wrapped in JoranException by the recorder)
        assertThrows(Exception.class, () -> configurator.populateSaxEventRecorder(inputSource), "Calling with null InputSource should result in an exception");
    }

    @Test
    void populateSaxEventRecorder_malformedXml_throwsJoranException() {
        // GIVEN – malformed XML (unclosed tag)
        String xml = "<configuration><unclosedTag></configuration>";
        InputSource inputSource = new InputSource(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Malformed XML should cause a JoranException");
    }

    @Test
    void populateSaxEventRecorder_emptyInputStream_throwsJoranException() {
        // GIVEN – an empty stream
        InputSource inputSource = new InputSource(new ByteArrayInputStream(new byte[0]));
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Empty input should cause a JoranException");
    }

    @Test
    void populateSaxEventRecorder_whitespaceOnlyXml_throwsJoranException() {
        // GIVEN – whitespace only content
        String whitespace = "   \n\t   ";
        InputSource inputSource = new InputSource(new ByteArrayInputStream(whitespace.getBytes(StandardCharsets.UTF_8)));
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Whitespace‑only XML should cause a JoranException");
    }

    @Test
    void populateSaxEventRecorder_nonExistentSystemId_throwsJoranException() {
        // GIVEN – a systemId that points to a non‑existent file
        InputSource inputSource = new InputSource("file:/nonexistent/path/config.xml");
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Non‑existent systemId should cause a JoranException");
    }

    @Test
    void populateSaxEventRecorder_invalidByteEncoding_throwsJoranException() {
        // GIVEN – a byte array that is not valid UTF‑8/UTF‑16 XML
        byte[] invalidBytes = new byte[] { (byte) 0xFF, (byte) 0xFE, (byte) 0x00, (byte) 0x00 };
        InputSource inputSource = new InputSource(new ByteArrayInputStream(invalidBytes));
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "Invalid byte sequence should cause a JoranException");
    }

    @Test
    void populateSaxEventRecorder_inputStreamThrowsIOException_throwsJoranException() {
        // GIVEN – an InputStream that throws IOException on any read attempt
        InputStream faultyStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced read error");
            }
        };
        InputSource inputSource = new InputSource(faultyStream);
        // WHEN / THEN
        assertThrows(JoranException.class, () -> configurator.populateSaxEventRecorder(inputSource), "IOException from InputStream should be wrapped in JoranException");
    }
}
