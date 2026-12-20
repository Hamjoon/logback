package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Recorder created for each test method.
     */
    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context that can be reused across tests.
        context = new ContextBase();
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh recorder for every test guarantees isolation.
        recorder = new SaxEventRecorder(context);
        // The real Logback constructor takes a Context.
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // No explicit resources to release; the recorder will be eligible for GC.
        recorder = null;
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static context reference.
        context = null;
        context = null;
    }

    /**
     * Convenience factory for a UTF‑8 {@link InputStream} from a {@link String}.
     */
    private static InputStream stream(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * InputStream that throws an {@link IOException} on any read operation.
     */
    private static InputStream failingInputStream() {
        return new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated read failure");
            }
        };
    }

    /**
     * Builds a large XML document with the requested number of <code>&lt;item&gt;</code> siblings.
     */
    private static InputStream largeXml(int count) {
        String items = IntStream.range(0, count).mapToObj(i -> "<item id='" + i + "'/>").collect(Collectors.joining());
        String xml = "<root>" + items + "</root>";
        return stream(xml);
    }

    /**
     * Combines three byte arrays – useful for injecting malformed UTF‑8 sequences.
     */
    private static byte[] combineBytes(byte[] a, byte[] b, byte[] c) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        baos.write(a);
        baos.write(b);
        baos.write(c);
        return baos.toByteArray();
    }

    /**
     * Supplies the successful‑parsing test data.
     */
    private static Stream<Arguments> successfulParsingProvider() {
        return Stream.of(// Simple XML – four events (StartDocument, StartElement, EndElement, EndDocument)
        Arguments.of("Simple XML <root></root>", stream("<root></root>"), 4, null), // Nested elements with attributes – eight events
        Arguments.of("Nested elements with attributes", stream("<config><app name='test'><property key='k' value='v'/></app></config>"), 8, null), // Whitespace‑only body – no Characters event
        Arguments.of("Whitespace‑only element body", stream("<root>   \n\t   </root>"), 4, null), // XML declaration + processing instruction – five events (incl. PI if supported)
        Arguments.of("XML declaration and processing instruction", stream("<?xml version=\"1.0\" encoding=\"UTF-8\"?><?proc instruction?><root></root>"), 5, null), // Comment ignored, CDATA emitted as Characters
        Arguments.of("Comment and CDATA sections", stream("<root><!-- a comment --><![CDATA[Some <cdata> content]]></root>"), 5, "Some <cdata> content"), // Entity reference expanded
        Arguments.of("Entity reference expansion", stream("<!DOCTYPE root [<!ENTITY hello \"world\">]><root>&hello;</root>"), 5, "world"), // Namespaces – six events (StartDocument, StartElement(root), StartElement(child), EndElement(child), EndElement(root), EndDocument)
        Arguments.of("Namespace‑qualified elements", stream("<ns:root xmlns:ns=\"http://example.com/ns\"><ns:child attr=\"value\"/></ns:root>"), 6, null), // Large XML with 100 sibling <item> elements – 204 events
        Arguments.of("Large XML with 100 sibling items", largeXml(100), 204, null), // Mixed whitespace and text – body should be kept
        Arguments.of("Mixed whitespace and text (not space‑only)", stream("<root>  hello  </root>"), 5, "  hello  "));
    }

    /**
     * Supplies the error‑parsing test data.
     */
    private static Stream<Arguments> errorParsingProvider() throws IOException {
        return Stream.of(// Malformed XML – missing closing tag
        Arguments.of("Malformed XML (unclosed tag)", stream("<root><unclosed></root>")), // Non‑XML content
        Arguments.of("Non‑XML random text", stream("Just some random text, not XML")), // Null InputStream – defensive check
        Arguments.of("Null InputStream", null), // Empty InputStream – not a valid XML document
        Arguments.of("Empty InputStream", new ByteArrayInputStream(new byte[0])), // InputStream that throws IOException on read
        Arguments.of("InputStream that throws IOException", failingInputStream()), // Invalid UTF‑8 byte sequence inside element body
        Arguments.of("Invalid UTF‑8 byte sequence", new ByteArrayInputStream(combineBytes("<root>".getBytes(StandardCharsets.UTF_8), // malformed UTF‑8
        new byte[] { (byte) 0xC3, (byte) 0x28 }, "</root>".getBytes(StandardCharsets.UTF_8)))), // External DTD resolution failure
        Arguments.of("External DTD resolution failure", stream("<!DOCTYPE root SYSTEM \"nonexistent.dtd\"><root></root>")), // Undefined external entity in internal DTD
        Arguments.of("Undefined external entity", stream("<!DOCTYPE root [<!ENTITY unknown SYSTEM \"file://nonexistent\">]><root>&unknown;</root>")), // Illegal control character in content
        Arguments.of("Illegal control character (U+0001)", stream("<root>\u0001</root>")));
    }

    /**
     * Verify that a simple, well‑formed XML document is parsed and that a
     * {@link BodyEvent} containing the expected text is present in the recorded list.
     */
    @Test
    void recordEvents_parsesSimpleXml_success() throws Exception {
        // GIVEN – a minimal XML document
        String xml = "<root><child>hello world</child></root>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes())) {
            // WHEN – the recorder processes the stream
            recorder.recordEvents(is);
            // THEN – a non‑empty list of events is produced
            List<SaxEvent> events = recorder.getSaxEventList();
            assertNotNull(events, "Event list should not be null");
            assertFalse(events.isEmpty(), "Event list should contain at least one event");
            // Find the first BodyEvent and assert its text.
            BodyEvent bodyEvent = events.stream().filter(e -> e instanceof BodyEvent).map(e -> (BodyEvent) e).findFirst().orElseThrow(() -> new AssertionError("No BodyEvent found"));
            assertEquals("hello world", bodyEvent.getText(), "BodyEvent text should match the XML character data");
        }
    }

    /**
     * Verify that a malformed XML document causes {@link SaxEventRecorder#recordEvents(InputStream)}
     * to throw a {@link JoranException}.
     */
    @Test
    void recordEvents_malformedXml_throwsJoranException() throws Exception {
        // GIVEN – an XML document missing a closing tag
        String malformedXml = "<root><unclosed></root>";
        try (InputStream is = new ByteArrayInputStream(malformedXml.getBytes())) {
            // WHEN / THEN – parsing should fail with JoranException
            JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(is), "Expected recordEvents to throw JoranException for malformed XML");
            assertNotNull(thrown.getCause(), "The JoranException should wrap the underlying SAXParseException");
        }
    }

    /**
     * Verify that an empty InputStream results in an empty event list
     * (the parser still creates a start‑document/end‑document pair internally,
     * but {@link SaxEventRecorder} does not expose them as {@link SaxEvent}s).
     */
    @Test
    void recordEvents_emptyStream_resultsInNoUserEvents() throws Exception {
        // GIVEN – an empty stream
        try (InputStream is = new ByteArrayInputStream(new byte[0])) {
            // WHEN
            recorder.recordEvents(is);
            // THEN
            List<SaxEvent> events = recorder.getSaxEventList();
            assertNotNull(events, "Event list should not be null");
            assertTrue(events.isEmpty(), "Event list should be empty for an empty document");
        }
    }

    /**
     * Parameterized test covering all XML inputs that are expected to parse successfully.
     *
     * Each argument supplies:
     * <ul>
     *   <li>the {@link InputStream} to parse,</li>
     *   <li>the expected number of {@link SaxEvent}s recorded,</li>
     *   <li>an optional expected body text (null if not asserted).</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulParsingProvider")
    void recordEvents_successfulParsing(String description, InputStream input, int expectedEventCount, String expectedBodyText) throws Exception {
        // WHEN
        recorder.recordEvents(input);
        // THEN
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events, "Event list must not be null");
        assertEquals(expectedEventCount, events.size(), "Unexpected number of events for case: " + description);
        if (expectedBodyText != null) {
            // Look for a BodyEvent (or CharactersEvent) that contains the expected text.
            boolean found = events.stream().filter(e -> e instanceof BodyEvent).map(e -> (BodyEvent) e).anyMatch(be -> expectedBodyText.equals(be.getText()));
            assertTrue(found, "Expected body text not found: " + expectedBodyText);
        }
    }

    /**
     * Parameterized test for inputs that must cause a {@link JoranException}.
     *
     * Each argument supplies a description and the {@link InputStream} that triggers the error.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorParsingProvider")
    void recordEvents_parsingError_throwsJoranException(String description, InputStream input) {
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(input), "Expected JoranException for case: " + description);
        assertNotNull(ex.getCause(), "JoranException should wrap the underlying cause");
        // The recorder should not have populated any events on failure.
        assertTrue(recorder.getSaxEventList().isEmpty(), "Event list must be empty after a parsing failure");
    }

    @Test
    void recordEvents_nullInputStream_throwsNullPointerException() {
        // Defensive programming: a null argument should be rejected early.
        assertThrows(NullPointerException.class, () -> recorder.recordEvents((InputStream) null), "Null InputStream should cause NullPointerException");
    }

    @Test
    void recordEvents_emptyStream_behavesAccordingToImplementation() throws Exception {
        // Some implementations treat an empty stream as a valid (empty) document.
        try (InputStream is = new ByteArrayInputStream(new byte[0])) {
            recorder.recordEvents(is);
            List<SaxEvent> events = recorder.getSaxEventList();
            // Accept either an empty list or a JoranException – both are defensible.
            // Here we assert that no exception was thrown and the list is empty.
            assertTrue(events.isEmpty(), "Event list should be empty for an empty document");
        }
    }
}
