package ch.qos.logback.core.joran.event;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import static org.junit.jupiter.api.Assertions.*;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.util.List;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.mockito.Mock;
import org.xml.sax.SAXException;
import ch.qos.logback.core.joran.spi.JoranException;
import org.xml.sax.helpers.DefaultHandler;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_recordEvents_2_Test {

    private static Context context;

//     private static StatusChecker statusChecker;

    private SaxEventRecorder recorder;

    private static final String FACTORY_PROPERTY = "javax.xml.parsers.SAXParserFactory";

    private static String originalFactoryProperty;

    /**
     * Factory that throws a {@link ParserConfigurationException} when a parser
     * is requested, simulating a failure in {@code buildSaxParser()}.
     */
    public static class FailingFactory extends SAXParserFactory {

        @Override
        public SAXParser newSAXParser() throws ParserConfigurationException {
            throw new ParserConfigurationException("Simulated factory failure");
        }

        // ----- stub implementations of the abstract methods -----
        @Override
        public void setFeature(String name, boolean value) throws ParserConfigurationException {
        }

        @Override
        public boolean getFeature(String name) throws ParserConfigurationException {
            return false;
        }

        @Override
        public void setNamespaceAware(boolean awareness) {
        }

        @Override
        public boolean isNamespaceAware() {
            return false;
        }

        @Override
        public void setValidating(boolean validating) {
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public void setXIncludeAware(boolean state) {
        }

        @Override
        public boolean isXIncludeAware() {
            return false;
        }
    }

    /**
     * Factory that returns a parser whose {@code parse} method throws an
     * {@link IOException}.
     */
    public static class IOExceptionThrowingFactory extends SAXParserFactory {

        @Override
        public SAXParser newSAXParser() {
            SAXParser mockParser = org.mockito.Mockito.mock(SAXParser.class);
            try {
                org.mockito.Mockito.doThrow(new IOException("simulated I/O error")).when(mockParser).parse(org.mockito.ArgumentMatchers.any(InputSource.class), org.mockito.ArgumentMatchers.any(DefaultHandler.class));
            } catch (Exception ignored) {
                // never reached
            }
            return mockParser;
        }

        // ----- stub implementations of the abstract methods -----
        @Override
        public void setFeature(String name, boolean value) throws ParserConfigurationException {
        }

        @Override
        public boolean getFeature(String name) throws ParserConfigurationException {
            return false;
        }

        @Override
        public void setNamespaceAware(boolean awareness) {
        }

        @Override
        public boolean isNamespaceAware() {
            return false;
        }

        @Override
        public void setValidating(boolean validating) {
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public void setXIncludeAware(boolean state) {
        }

        @Override
        public boolean isXIncludeAware() {
            return false;
        }
    }

    /**
     * Factory that returns a parser whose {@code parse} method throws a
     * {@link SAXException}.
     */
    public static class SAXExceptionThrowingFactory extends SAXParserFactory {

        @Override
        public SAXParser newSAXParser() {
            SAXParser mockParser = org.mockito.Mockito.mock(SAXParser.class);
            try {
                org.mockito.Mockito.doThrow(new SAXException("simulated SAX error")).when(mockParser).parse(org.mockito.ArgumentMatchers.any(InputSource.class), org.mockito.ArgumentMatchers.any(DefaultHandler.class));
            } catch (Exception ignored) {
                // no‑op
            }
            return mockParser;
        }

        // ----- stub implementations of the abstract methods -----
        @Override
        public void setFeature(String name, boolean value) throws ParserConfigurationException {
        }

        @Override
        public boolean getFeature(String name) throws ParserConfigurationException {
            return false;
        }

        @Override
        public void setNamespaceAware(boolean awareness) {
        }

        @Override
        public boolean isNamespaceAware() {
            return false;
        }

        @Override
        public void setValidating(boolean validating) {
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public void setXIncludeAware(boolean state) {
        }

        @Override
        public boolean isXIncludeAware() {
            return false;
        }
    }

    /**
     * Factory that returns a parser whose {@code parse} method throws a generic
     * unchecked exception (IllegalArgumentException).
     */
    public static class GenericExceptionThrowingFactory extends SAXParserFactory {

        @Override
        public SAXParser newSAXParser() {
            SAXParser mockParser = org.mockito.Mockito.mock(SAXParser.class);
            try {
                org.mockito.Mockito.doThrow(new IllegalArgumentException("simulated illegal argument")).when(mockParser).parse(org.mockito.ArgumentMatchers.any(InputSource.class), org.mockito.ArgumentMatchers.any(DefaultHandler.class));
            } catch (Exception ignored) {
                // no‑op
            }
            return mockParser;
        }

        // ----- stub implementations of the abstract methods -----
        @Override
        public void setFeature(String name, boolean value) throws ParserConfigurationException {
        }

        @Override
        public boolean getFeature(String name) throws ParserConfigurationException {
            return false;
        }

        @Override
        public void setNamespaceAware(boolean awareness) {
        }

        @Override
        public boolean isNamespaceAware() {
            return false;
        }

        @Override
        public void setValidating(boolean validating) {
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public void setXIncludeAware(boolean state) {
        }

        @Override
        public boolean isXIncludeAware() {
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
        originalFactoryProperty = System.getProperty(FACTORY_PROPERTY);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh context and recorder for each test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void cleanFactoryProperty() {
        if (originalFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, originalFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
    }

    @AfterAll
    static void restoreOriginalFactoryProperty() {
        if (originalFactoryProperty != null) {
            System.setProperty(FACTORY_PROPERTY, originalFactoryProperty);
        } else {
            System.clearProperty(FACTORY_PROPERTY);
        }
    }

    /**
     * Helper that loads a test XML file from the standard Logback test resources
     * and records events using the {@code InputSource} overload.
     */
    private java.util.List<SaxEvent> recordFromFile(String filename) throws Exception {
        try (InputStream is = new FileInputStream(CoreTestConstants.TEST_SRC_PREFIX + "input/joran/" + filename)) {
            InputSource source = new InputSource(is);
            recorder.recordEvents(source);
            return recorder.getSaxEventList();
        }
    }

    /**
     * Helper that creates a minimal {@link InputSource} containing a simple XML
     * document.  The content itself is irrelevant because the mocked {@link SAXParser}
     * will throw before any parsing occurs.
     */
    private InputSource minimalInputSource() {
        return new InputSource(new StringReader("<root/>"));
    }

    @Test
    void recordEvents_parsesSimpleFile() throws Exception {
        List<SaxEvent> events = recordFromFile("event1.xml");
        Assertions.assertTrue(statusChecker.getHighestLevel(0) == Status.INFO, "No error status should be recorded");
        Assertions.assertEquals(11, events.size(), "event1.xml should generate 11 SaxEvent objects");
    }

    @Test
    void recordEvents_handlesAmpersandInBody() throws Exception {
        List<SaxEvent> events = recordFromFile("ampEvent.xml");
        Assertions.assertTrue(statusChecker.getHighestLevel(0) == Status.INFO);
        Assertions.assertEquals(3, events.size());
        BodyEvent body = (BodyEvent) events.get(1);
        Assertions.assertEquals("xxx & yyy", body.getText(), "The body text should preserve the ampersand");
    }

    @Test
    void recordEvents_parsesAttributesCorrectly() throws Exception {
        List<SaxEvent> events = recordFromFile("inc.xml");
        Assertions.assertTrue(statusChecker.getHighestLevel(0) == Status.INFO);
        Assertions.assertEquals(4, events.size());
        StartEvent start = (StartEvent) events.get(1);
        Assertions.assertNotNull(start.getAttributes(), "Attributes object must not be null");
        Assertions.assertEquals("1", start.getAttributes().getValue("increment"), "Attribute 'increment' should have value '1'");
    }

    @Test
    void recordEvents_throwsJoranExceptionOnInvalidInputSource() {
        // no underlying stream
        InputSource bogus = new InputSource();
        JoranException thrown = Assertions.assertThrows(JoranException.class, () -> recorder.recordEvents(bogus), "An invalid InputSource should result in JoranException");
        Assertions.assertTrue(thrown.getMessage().contains("I/O error"), "Exception message should indicate an I/O error");
    }

    /**
     * -------------------------------------------------------------------------
     * Test group: testBuildSaxParserThrows
     * -------------------------------------------------------------------------
     *
     * Simulate a failure while constructing the {@link SAXParser}.  The custom
     * factory throws a {@link ParserConfigurationException}, which the
     * {@code buildSaxParser()} method translates into a {@link JoranException}.
     * The test verifies that the exception propagates directly from
     * {@code recordEvents} and that no parsing is attempted.
     */
    @Test
    void testBuildSaxParserThrows() {
        System.setProperty(FACTORY_PROPERTY, FailingFactory.class.getName());
        InputSource source = minimalInputSource();
        JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "buildSaxParser should propagate JoranException");
        assertTrue(ex.getMessage().contains("Failed to create SAXParser"), "Exception message should indicate parser creation failure");
    }

    /**
     * -------------------------------------------------------------------------
     * Test group: testParseThrowsIOException
     * -------------------------------------------------------------------------
     *
     * The parser throws an {@link IOException}.  The catch block in
     * {@code recordEvents} calls {@code handleError}, which re‑throws a
     * {@link JoranException}.  The test asserts that the exception message
     * mentions an I/O error.
     */
    @Test
    void testParseThrowsIOException() {
        System.setProperty(FACTORY_PROPERTY, IOExceptionThrowingFactory.class.getName());
        InputSource source = minimalInputSource();
        JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "IOException during parse should be wrapped in JoranException");
        assertTrue(ex.getMessage().contains("I/O error"), "Exception message should contain 'I/O error'");
    }

    /**
     * -------------------------------------------------------------------------
     * Test group: testParseThrowsSAXException
     * -------------------------------------------------------------------------
     *
     * The parser throws a {@link SAXException}.  The method must catch it and
     * re‑throw a new {@link JoranException} with a specific message while
     * preserving the original exception as the cause.
     */
    @Test
    void testParseThrowsSAXException() {
        System.setProperty(FACTORY_PROPERTY, SAXExceptionThrowingFactory.class.getName());
        InputSource source = minimalInputSource();
        JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "SAXException during parse should be wrapped in JoranException");
        assertEquals("Problem parsing XML document. See previously reported errors.", ex.getMessage(), "Exception message must match the specification");
        assertTrue(ex.getCause() instanceof SAXException, "Cause of JoranException should be the original SAXException");
    }

    /**
     * -------------------------------------------------------------------------
     * Test group: testParseThrowsGenericException
     * -------------------------------------------------------------------------
     *
     * The parser throws a generic unchecked exception (e.g., {@link IllegalArgumentException}).
     * The generic catch block should invoke {@code handleError}, which throws a
     * {@link JoranException}.
     */
    @Test
    void testParseThrowsGenericException() {
        System.setProperty(FACTORY_PROPERTY, GenericExceptionThrowingFactory.class.getName());
        InputSource source = minimalInputSource();
        JoranException ex = assertThrows(JoranException.class, () -> recorder.recordEvents(source), "Generic exception during parse should be wrapped in JoranException");
        assertTrue(ex.getMessage().contains("Unexpected exception"), "Exception message should indicate an unexpected exception");
    }
}