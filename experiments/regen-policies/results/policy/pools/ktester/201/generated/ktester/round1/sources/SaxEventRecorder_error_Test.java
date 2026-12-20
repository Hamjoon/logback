package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
// Static import for the Arguments factory method used in the provider method
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_error_Test {

    private SaxEventRecorder recorderSpy;

    @BeforeEach
    void setupBeforeEach() {
        // SaxEventRecorder expects a Context; ContextBase is a simple concrete implementation.
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // Spy enables verification of internal calls without altering behaviour.
        recorderSpy = Mockito.spy(recorder);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to clean up for this test.
        recorderSpy = null;
    }

    /**
     * Supplies the different {@link SAXParseException} instances together with the
     * expected formatted first message (the second message is always {@code spe.toString()}).
     */
    private static Stream<Arguments> provideSaxParseExceptions() {
        return Stream.of(// Standard case
        arguments(new SAXParseException("parse error", null, null, 10, 5), CoreConstants.XML_PARSING + " - Parsing error on line 10 and column 5"), // Edge case: null message, negative line, zero column
        arguments(new SAXParseException(null, null, null, -1, 0), CoreConstants.XML_PARSING + " - Parsing error on line -1 and column 0"), // Large numbers and special XML characters in the message
        arguments(new SAXParseException("<invalid>&", "publicId", "systemId", 9999, 12345), CoreConstants.XML_PARSING + " - Parsing error on line 9999 and column 12345"), // Empty message, line & column both zero
        arguments(new SAXParseException("", null, null, 0, 0), CoreConstants.XML_PARSING + " - Parsing error on line 0 and column 0"), // Message contains a newline character
        arguments(new SAXParseException("line\nbreak", "pub", "sys", 1, 2), CoreConstants.XML_PARSING + " - Parsing error on line 1 and column 2"), // Negative column number
        arguments(new SAXParseException("negative column", null, null, 5, -10), CoreConstants.XML_PARSING + " - Parsing error on line 5 and column -10"), // Public ID only, system ID null
        arguments(new SAXParseException("publicId only", "publicIdOnly", null, 12, 34), CoreConstants.XML_PARSING + " - Parsing error on line 12 and column 34"), // Both publicId and systemId empty strings
        arguments(new SAXParseException("empty ids", "", "", 123, 456), CoreConstants.XML_PARSING + " - Parsing error on line 123 and column 456"));
    }

    @Test
    void errorAddsTwoErrorMessages() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        int lineNumber = 12;
        int columnNumber = 34;
        SAXParseException spe = new SAXParseException(// message (not used by the method)
        "dummy message", // publicId
        null, // systemId
        null, lineNumber, columnNumber);
        // WHEN – the error method is invoked
        recorderSpy.error(spe);
        // THEN – verify that addError(String) was called twice with the expected arguments
        String expectedFirstMessage = CoreConstants.XML_PARSING + " - Parsing error on line " + lineNumber + " and column " + columnNumber;
        // first call with the formatted message
        verify(recorderSpy, times(1)).addError(eq(expectedFirstMessage));
        // second call with the exception's toString()
        verify(recorderSpy, times(1)).addError(eq(spe.toString()));
    }

    /**
     * Verifies that passing {@code null} as the argument results in a
     * {@link NullPointerException}. The method does not perform a null‑check,
     * so the NPE is expected.
     */
    @Test
    void errorWithNullSpeThrowsNPE() {
        assertThrows(NullPointerException.class, () -> recorderSpy.error(null));
    }
}
