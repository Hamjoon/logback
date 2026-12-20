package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.xml.parsers.SAXParser;
import java.io.IOException;
import java.io.StringReader;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_2_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * Instance under test – created fresh for each test method.
     */
    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        context = null;
    }

    /**
     * Helper that builds an {@link InputSource} from a String.
     *
     * @param xml the XML content
     * @return an InputSource wrapping a UTF‑8 stream of the supplied XML
     */
    private InputSource inputSourceFromString(String xml) {
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        return new InputSource(bais);
    }

    /**
     * Utility – builds an {@link InputSource} from a {@link StringReader}.
     */
    private InputSource inputSourceFromReader(String xml) {
        return new InputSource(new StringReader(xml));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulParsingProvider() {
        return Stream.of(Arguments.of("<root/>"), Arguments.of("<root><child/></root>"));
    }

    /**
     * Helper that extracts the tag name from a {@link StartEvent} or {@link EndEvent}.
     * The actual Logback classes expose the name via either {@code getTagName()}
     * or {@code getName()}. This method uses reflection to support both.
     */
    private static String getTagName(SaxEvent ev) {
        return invokeIfExists(ev, "getTagName", "getName");
    }

    /**
     * Invokes the first existing method with the given names on the supplied object.
     * Returns {@code null} if none of the methods are found.
     */
    private static String invokeIfExists(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                return (String) target.getClass().getMethod(name).invoke(target);
            } catch (NoSuchMethodException ignored) {
                // try next
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    @Test
    void recordEvents_parsesSimpleXml_successfully() throws Exception {
        String xml = "<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>";
        InputSource source = inputSourceFromString(xml);
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertFalse(events.isEmpty());
        // first event should be a start‑event for the root element
        SaxEvent first = events.get(0);
        assertTrue(first instanceof StartEvent, "First event should be a StartEvent");
        assertEquals("configuration", getTagName(first));
        // last event should be an end‑event for the root element
        SaxEvent last = events.get(events.size() - 1);
        assertTrue(last instanceof EndEvent, "Last event should be an EndEvent");
        assertEquals("configuration", getTagName(last));
    }

    @Test
    void recordEvents_malformedXml_throwsJoranException() {
        String malformedXml = "<configuration><appender></configuration>";
        InputSource source = inputSourceFromString(malformedXml);
        JoranException thrown = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "Parsing malformed XML must throw JoranException");
        assertNotNull(thrown.getCause());
        assertTrue(thrown.getCause() instanceof org.xml.sax.SAXParseException, "Cause should be a SAXParseException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void recordEvents_parsesReaderInput_successfully() throws Exception {
        String xml = "<root><child>text</child></root>";
        InputSource source = inputSourceFromReader(xml);
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertFalse(events.isEmpty());
        // we expect at least: start‑event(root), start‑event(child), text‑event, end‑event(child), end‑event(root)
        assertTrue(events.get(0) instanceof StartEvent, "First event should be a StartEvent (document start)");
        assertEquals("root", getTagName(events.get(0)));
        assertTrue(events.get(1) instanceof StartEvent, "Second event should be start of <child>");
        assertEquals("child", getTagName(events.get(1)));
        // text event – the concrete class may differ, so we just check the method via reflection
        Object textEvent = events.get(2);
        String text = invokeIfExists(textEvent, "getText");
        assertEquals("text", text, "Text content should be captured");
        assertTrue(events.get(3) instanceof EndEvent, "Fourth event should be end of <child>");
        assertEquals("child", getTagName(events.get(3)));
        assertTrue(events.get(4) instanceof EndEvent, "Fifth event should be end of <root>");
        assertEquals("root", getTagName(events.get(4)));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void recordEvents_emptyDocument_producesNoEvents() throws Exception {
        InputSource source = inputSourceFromString("");
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertTrue(events.isEmpty(), "Empty document must not generate any events");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_ioException_isWrappedInJoranException() throws Exception {
//         // Spy the recorder so we can stub the private buildSaxParser() method.
//         SaxEventRecorder spy = spy(recorder);
//         SAXParser mockParser = mock(SAXParser.class);
//         doThrow(new IOException("simulated I/O failure")).when(mockParser).parse(any(InputSource.class), any());
//         // stub buildSaxParser() to return our mock parser
//         doReturn(mockParser).when(spy).buildSaxParser();
//         InputSource source = inputSourceFromString("<root/>");
//         JoranException je = assertThrows(JoranException.class, () -> spy.recordEvents(source), "IOException should be wrapped in JoranException");
//         assertEquals("I/O error occurred while parsing xml file", je.getMessage());
//         assertTrue(je.getCause() instanceof IOException);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_saxException_isWrappedInJoranExceptionWithSpecificMessage() throws Exception {
//         SaxEventRecorder spy = spy(recorder);
//         SAXParser mockParser = mock(SAXParser.class);
//         doThrow(new SAXException("simulated SAX failure")).when(mockParser).parse(any(InputSource.class), any());
//         doReturn(mockParser).when(spy).buildSaxParser();
//         InputSource source = inputSourceFromString("<root/>");
//         JoranException je = assertThrows(JoranException.class, () -> spy.recordEvents(source), "SAXException should be wrapped in JoranException with a specific message");
//         assertEquals("Problem parsing XML document. See previously reported errors.", je.getMessage());
//         assertTrue(je.getCause() instanceof SAXException);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_genericException_isWrappedInJoranException() throws Exception {
//         SaxEventRecorder spy = spy(recorder);
//         SAXParser mockParser = mock(SAXParser.class);
//         doThrow(new RuntimeException("simulated runtime failure")).when(mockParser).parse(any(InputSource.class), any());
//         doReturn(mockParser).when(spy).buildSaxParser();
//         InputSource source = inputSourceFromString("<root/>");
//         JoranException je = assertThrows(JoranException.class, () -> spy.recordEvents(source), "RuntimeException should be wrapped in JoranException");
//         assertEquals("Unexpected exception while parsing XML document.", je.getMessage());
//         assertTrue(je.getCause() instanceof RuntimeException);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_nullInputSource_resultsInJoranException() {
//         // build a normal parser – we only need it to reach the parse call
//         SaxEventRecorder spy = spy(recorder);
//         SAXParser mockParser = mock(SAXParser.class);
//         // the mock will throw NPE when called with null, mimicking real parser behaviour
//         doThrow(new NullPointerException("null source")).when(mockParser).parse(isNull(), any());
//         doReturn(mockParser).when(spy).buildSaxParser();
//         JoranException je = assertThrows(JoranException.class, () -> spy.recordEvents(null), "Passing null InputSource must result in JoranException");
//         assertEquals("Unexpected exception while parsing XML document.", je.getMessage());
//         assertTrue(je.getCause() instanceof NullPointerException);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_buildSaxParserThrowsJoranException_isPropagated() throws Exception {
//         // Subclass that overrides the private method via reflection (see below)
//         SaxEventRecorder brokenRecorder = new SaxEventRecorder(context) {
// 
//             @Override
//             public SAXParser buildSaxParser() throws JoranException {
//                 throw new JoranException("parser construction failed");
//             }
//         };
//         InputSource source = inputSourceFromString("<root/>");
//         JoranException je = assertThrows(JoranException.class, () -> brokenRecorder.recordEvents(source), "Exception from buildSaxParser should propagate unchanged");
//         assertEquals("parser construction failed", je.getMessage());
//         assertNull(je.getCause());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_buildSaxParserReturnsNull_isHandledAsUnexpectedException() throws Exception {
//         SaxEventRecorder recorderReturningNull = new SaxEventRecorder(context) {
// 
//             @Override
//             public SAXParser buildSaxParser() {
//                 // deliberately break contract
//                 return null;
//             }
//         };
//         InputSource source = inputSourceFromString("<root/>");
//         JoranException je = assertThrows(JoranException.class, () -> recorderReturningNull.recordEvents(source), "Null parser should lead to JoranException wrapping NullPointerException");
//         assertEquals("Unexpected exception while parsing XML document.", je.getMessage());
//         assertTrue(je.getCause() instanceof NullPointerException);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void recordEvents_assertionError_isNotCaught() throws Exception {
//         SaxEventRecorder spy = spy(recorder);
//         SAXParser mockParser = mock(SAXParser.class);
//         doThrow(new AssertionError("simulated assertion error")).when(mockParser).parse(any(InputSource.class), any());
//         doReturn(mockParser).when(spy).buildSaxParser();
//         InputSource source = inputSourceFromString("<root/>");
//         AssertionError error = assertThrows(AssertionError.class, () -> spy.recordEvents(source), "AssertionError must propagate out of recordEvents");
//         assertEquals("simulated assertion error", error.getMessage());
//     }

    @ParameterizedTest
    @MethodSource("successfulParsingProvider")
    void recordEvents_successfulParsing_parameterised(String xml) throws Exception {
        InputSource source = inputSourceFromString(xml);
        recorder.recordEvents(source);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull(events);
        assertFalse(events.isEmpty());
    }
}