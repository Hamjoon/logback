package ch.qos.logback.core.joran.event.stax;

import java.io.FileInputStream;
import java.util.List;
import javax.xml.stream.events.Attribute;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.StartElement;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class StaxEventRecorder_recordEvents_Test {

    // -----------------------------------------------------------------------
    private static Context context;

    private static StatusChecker statusChecker;

    /**
     * Minimal replacement for the original {@code StatusChecker} test utility.
     * It inspects the {@link StatusManager} attached to the supplied {@link Context}
     * and reports the highest status level that has been recorded.
     */
    private static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Returns the highest status level currently stored in the context's
         * {@link StatusManager}.  The argument is ignored; it exists solely to
         * keep compatibility with the original test utility signature.
         *
         * @param ignored ignored parameter kept for API compatibility
         * @return the highest {@link Status} level, or {@link Status#INFO} if none are present
         */
        int getHighestLevel(int ignored) {
            StatusManager sm = context.getStatusManager();
            if (sm == null) {
                return Status.INFO;
            }
            List<Status> list = sm.getCopyOfStatusList();
            int highest = Status.INFO;
            for (Status s : list) {
                if (s.getLevel() > highest) {
                    highest = s.getLevel();
                }
            }
            return highest;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test guarantees isolation.
        context = new ContextBase();
        statusChecker = new StatusChecker(context);
    }

    /**
     * Utility that creates a {@link StaxEventRecorder}, feeds it the XML file
     * located under {@code CoreTestConstants.TEST_SRC_PREFIX + "input/joran/"},
     * and returns the recorded events.
     *
     * @param filename name of the XML file under the test resources directory
     * @return the list of {@link StaxEvent}s recorded from the file
     * @throws Exception if an I/O or parsing error occurs
     */
    private List<StaxEvent> doTest(String filename) throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        try (FileInputStream fis = new FileInputStream(CoreTestConstants.TEST_SRC_PREFIX + "input/joran/" + filename)) {
            recorder.recordEvents(fis);
        }
        return recorder.getEventList();
    }

    /**
     * Creates a {@link StaxEventRecorder}, feeds it the supplied {@link InputStream}
     * and returns the recorded events.
     *
     * @param is the XML input stream
     * @return the list of {@link StaxEvent}s recorded
     * @throws Exception if parsing fails
     */
    private List<StaxEvent> recordAndReturnEvents(InputStream is) throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        return recorder.getEventList();
    }

    /**
     * Convenience wrapper that builds a recorder, records events and returns the
     * last event.
     *
     * @param is the XML input stream
     * @return the last {@link StaxEvent} after parsing
     * @throws Exception if parsing fails
     */
    private StaxEvent recordAndGetLastEvent(InputStream is) throws Exception {
        StaxEventRecorder recorder = new StaxEventRecorder(context);
        recorder.recordEvents(is);
        return recorder.getLastEvent();
    }

    @Test
    void testParsingOfXMLWithAttributesAndBodyText() throws Exception {
        List<StaxEvent> seList = doTest("event1.xml");
        Assertions.assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        Assertions.assertEquals(11, seList.size());
        // Verify element names
        Assertions.assertEquals("test", seList.get(0).getName());
        Assertions.assertEquals("badBegin", seList.get(1).getName());
        // Verify attribute handling on a StartEvent
        StartEvent startEvent = (StartEvent) seList.get(7);
        Assertions.assertEquals("John Doe", startEvent.getAttributeByName("name").getValue());
        // Verify body text handling (including an escaped ampersand)
        BodyEvent bodyEvent = (BodyEvent) seList.get(8);
        Assertions.assertEquals("XXX&", bodyEvent.getText());
    }

    @Test
    void testProcessingOfTextWithEntityCharacters() throws Exception {
        List<StaxEvent> seList = doTest("ampEvent.xml");
        Assertions.assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        Assertions.assertEquals(3, seList.size());
        BodyEvent be = (BodyEvent) seList.get(1);
        Assertions.assertEquals("xxx & yyy", be.getText());
    }

    @Test
    void testAttributeProcessing() throws Exception {
        List<StaxEvent> seList = doTest("inc.xml");
        Assertions.assertEquals(Status.INFO, statusChecker.getHighestLevel(0));
        Assertions.assertEquals(4, seList.size());
        StartEvent start = (StartEvent) seList.get(1);
        Attribute attr = start.getAttributeByName("increment");
        Assertions.assertNotNull(attr);
        Assertions.assertEquals("1", attr.getValue());
    }

    @Test
    void bodyWithSpacesAndQuotes() throws Exception {
        List<StaxEvent> seList = doTest("spacesAndQuotes.xml");
        Assertions.assertEquals(3, seList.size());
        BodyEvent be = (BodyEvent) seList.get(1);
        Assertions.assertEquals("[x][x] \"xyz\"%n", be.getText());
    }

    @Test
    void testSuccessfulParsingOfWellFormedXML() throws Exception {
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
            List<StaxEvent> events = recordAndReturnEvents(is);
            // No exception means success; we expect at least a start and an end element.
            assertFalse(events.isEmpty(), "Event list should not be empty for well‑formed XML");
            // The first event should be a StartEvent for <configuration>
            assertTrue(events.get(0) instanceof StartEvent, "First event must be a StartEvent");
            assertEquals("configuration", ((StartEvent) events.get(0)).getName());
        }
    }

    @Test
    void testParsingErrorHandling_MalformedXML() {
        // missing closing tag for <appender>
        String malformed = "<configuration><appender></configuration>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        JoranException ex = assertThrows(JoranException.class, () -> new StaxEventRecorder(context).recordEvents(is), "Malformed XML should cause a JoranException");
        assertTrue(ex.getCause() instanceof XMLStreamException, "Cause of JoranException must be XMLStreamException");
        assertTrue(ex.getMessage().contains("Problem parsing XML document"), "Exception message should contain the expected text");
    }

    @Test
    void testNullInputStreamHandling() {
        InputStream is = null;
        JoranException ex = assertThrows(JoranException.class, () -> new StaxEventRecorder(context).recordEvents(is), "Null InputStream should be wrapped in JoranException");
        // The underlying cause may be NullPointerException wrapped as XMLStreamException
        Throwable cause = ex.getCause();
        assertNotNull(cause, "Cause must not be null");
        assertTrue(cause instanceof XMLStreamException || cause instanceof NullPointerException, "Cause should be XMLStreamException or NullPointerException");
    }

    @Test
    void testEmptyInputStreamHandling() {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        JoranException ex = assertThrows(JoranException.class, () -> new StaxEventRecorder(context).recordEvents(is), "Empty stream should result in a JoranException");
        assertTrue(ex.getCause() instanceof XMLStreamException, "Cause must be XMLStreamException for empty input");
    }

    @Test
    void testWhitespaceOnlyInputStream() {
        String ws = "   \n\t  ";
        InputStream is = new ByteArrayInputStream(ws.getBytes(StandardCharsets.UTF_8));
        JoranException ex = assertThrows(JoranException.class, () -> new StaxEventRecorder(context).recordEvents(is), "Whitespace‑only input should cause a JoranException");
        assertTrue(ex.getCause() instanceof XMLStreamException, "Cause must be XMLStreamException when no start element is found");
    }

    @Test
    void testXmlWithNamespaceDeclarations() throws Exception {
        String xml = "<ns:configuration xmlns:ns=\"http://example.com/ns\">" + "<ns:appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>" + "</ns:configuration>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
            List<StaxEvent> events = recordAndReturnEvents(is);
            // Verify qualified names are preserved.
            StartEvent root = (StartEvent) events.get(0);
            assertEquals("ns:configuration", root.getName());
            StartEvent appender = (StartEvent) events.get(1);
            assertEquals("ns:appender", appender.getName());
        }
    }

//     @Test
//     void testXmlContainingCdataAndComments() throws Exception {
//         String xml = "<configuration><!-- comment --><property name=\"msg\"><![CDATA[Hello <world>]]></property></configuration>";
//         try (InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
//             List<StaxEvent> events = recordAndReturnEvents(is);
//             // Expect a CommentEvent followed by a BodyEvent with CDATA content.
//             boolean commentFound = events.stream().anyMatch(e -> e instanceof CommentEvent);
//             assertTrue(commentFound, "A CommentEvent should be recorded");
//             BodyEvent body = events.stream().filter(e -> e instanceof BodyEvent).map(e -> (BodyEvent) e).findFirst().orElseThrow(() -> new AssertionError("BodyEvent with CDATA not found"));
//             assertEquals("Hello <world>", body.getText(), "CDATA content should be captured as plain text");
//         }
//     }

//     @Test
//     void testXmlWithProcessingInstruction() throws Exception {
//         String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + "<!DOCTYPE configuration SYSTEM \"logback.dtd\">\n" + "<configuration></configuration>";
//         try (InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
//             List<StaxEvent> events = recordAndReturnEvents(is);
//             // The first event after the DOCTYPE should be a StartEvent for <configuration>.
//             // Logback records a ProcessingInstructionEvent for the DOCTYPE.
//             boolean piFound = events.stream().anyMatch(e -> e instanceof ProcessingInstructionEvent);
//             assertTrue(piFound, "ProcessingInstructionEvent (DOCTYPE) should be present");
//             StartEvent root = (StartEvent) events.stream().filter(e -> e instanceof StartEvent).findFirst().orElseThrow(() -> new AssertionError("Root StartEvent not found"));
//             assertEquals("configuration", root.getName());
//         }
//     }

    @Test
    void testLargeXmlDocumentStress() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<configuration>");
        for (int i = 0; i < 1000; i++) {
            sb.append("<item index=\"").append(i).append("\"/>");
        }
        sb.append("</configuration>");
        try (InputStream is = new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8))) {
            List<StaxEvent> events = recordAndReturnEvents(is);
            // Each <item/> generates a StartEvent and an EndEvent (2 events) plus root start/end.
            assertTrue(events.size() >= 2001, "Event list size should be at least 2001 for 1000 items + root");
        }
    }

    @Test
    void testInputStreamThatThrowsIOExceptionDuringRead() {
        InputStream flaky = new InputStream() {

            private int count = 0;

            @Override
            public int read() throws IOException {
                if (count++ > 0) {
                    throw new IOException("forced read error");
                }
                // Return '<' to allow the parser to start, then fail on the next read.
                return '<';
            }
        };
        JoranException ex = assertThrows(JoranException.class, () -> new StaxEventRecorder(context).recordEvents(flaky), "IOException during read should be wrapped in JoranException");
        Throwable cause = ex.getCause();
        assertTrue(cause instanceof XMLStreamException, "Root cause must be XMLStreamException");
        assertNotNull(cause.getCause(), "XMLStreamException should have an underlying cause");
        assertTrue(cause.getCause() instanceof IOException, "Underlying cause should be the simulated IOException");
    }

    @Test
    void testVerificationOfGetLastEventAfterSuccessfulParsing() throws Exception {
        String xml = "<configuration><appender name=\"STDOUT\"/></configuration>";
        try (InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {
            StaxEvent last = recordAndGetLastEvent(is);
            assertNotNull(last, "Last event must not be null");
            // The last event should be an EndEvent for the root element.
            assertTrue(last instanceof EndEvent, "Last event should be an EndEvent");
            assertEquals("configuration", ((EndEvent) last).getName(), "Last EndEvent must correspond to the root element");
        }
    }

    @Test
    void testFactoryConfigurationErrorPropagation() {
        // Preserve original property to restore later.
        String original = System.getProperty("javax.xml.stream.XMLInputFactory");
        try {
            System.setProperty("javax.xml.stream.XMLInputFactory", "non.existent.FactoryClass");
            // The call to XMLInputFactory.newInstance() should now throw FactoryConfigurationError.
            // This error is not caught by recordEvents, so it propagates.
            InputStream is = new ByteArrayInputStream("<root/>".getBytes(StandardCharsets.UTF_8));
            Error error = assertThrows(Error.class, () -> new StaxEventRecorder(context).recordEvents(is), "FactoryConfigurationError should propagate as an Error");
            assertTrue(error.getClass().getSimpleName().contains("FactoryConfigurationError"), "Error type should be FactoryConfigurationError");
        } finally {
            // Restore the original system property (or clear if it was not set).
            if (original == null) {
                System.clearProperty("javax.xml.stream.XMLInputFactory");
            } else {
                System.setProperty("javax.xml.stream.XMLInputFactory", original);
            }
        }
    }
}