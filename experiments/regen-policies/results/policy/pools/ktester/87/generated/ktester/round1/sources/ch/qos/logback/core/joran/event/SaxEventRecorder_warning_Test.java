import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
// import ch.qos.logback.core.status.StatusChecker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_warning_Test {

    /**
     * The Logback context used by the recorder.
     */
    private Context context;

    /**
     * Helper that makes it easy to query the status list.
     */
//     private StatusChecker statusChecker;

    /**
     * Instance under test.
     */
//     private SaxEventRecorder recorder;

    class BadSAXParseException extends SAXParseException {

        BadSAXParseException(String message) {
            super(message, null);
        }

        @Override
        public int getLineNumber() {
            throw new IllegalStateException("line number broken");
        }
    }

    /**
     * A {@link SAXParseException} subclass that throws an exception when
     * {@link #getLineNumber()} is called. Used in a specific test.
     */
//     class BadSAXParseException extends SAXParseException {

        BadSAXParseException(String message) {
            super(message, null);
        }

        @Override
        public int getLineNumber() {
            throw new IllegalStateException("line number broken");
        }
    }

//     class BadSAXParseException extends SAXParseException {

        BadSAXParseException(String message) {
            super(message, null);
        }

        @Override
        public int getLineNumber() {
            throw new IllegalStateException("line number broken");
        }
    }

    /**
     * A {@link SAXParseException} subclass that throws an exception when
     * {@link #getLineNumber()} is called. Used in a specific test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test to avoid cross‑test contamination.
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
//         recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the intent explicit.
        recorder = null;
        statusChecker = null;
        context = null;
    }

    /**
     * Verifies that {@code warning(SAXParseException)} adds a WARN status with the
     * expected message format.
     */
    @Test
    void warningAddsWarnStatusWithCorrectMessage() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        int line = 12;
        int column = 34;
        SAXParseException spe = new SAXParseException("dummy", null, null, line, column);
        // WHEN – the recorder processes the warning
        recorder.warning(spe);
        // THEN – a WARN status must be present and its message must contain the
        // expected XML parsing prefix together with line/column info.
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level should be WARN after a warning event");
        String expectedFragment = CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column;
        String actualMessage = statusChecker.getHighestMessage(0);
        assertTrue(actualMessage.contains(expectedFragment), "Status message should contain the parsing warning details. Expected fragment: [" + expectedFragment + "] but was: [" + actualMessage + "]");
    }

//     @Test
//     @DisplayName("warning_normalValues – typical line/column values")
//     void warning_normalValues() throws Exception {
//         // GIVEN
//         int line = 12;
//         int column = 34;
//         SAXParseException spe = new SAXParseException("test warning", null, null, line, column);
//         SaxEventRecorder spy = spy(recorder);
//         // WHEN
//         spy.warning(spe);
//         // THEN – capture the arguments passed to addWarn
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<Throwable> exCaptor = ArgumentCaptor.forClass(Throwable.class);
//         verify(spy, times(1)).addWarn(msgCaptor.capture(), exCaptor.capture());
//         String expected = CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column;
//         assertEquals(expected, msgCaptor.getValue(), "The formatted warning message should match the expected pattern");
//         assertSame(spe, exCaptor.getValue(), "The original SAXParseException must be forwarded unchanged");
//     }

//     @Test
//     @DisplayName("warning_zeroLineAndColumn – line and column are zero")
//     void warning_zeroLineAndColumn() throws Exception {
//         int line = 0;
//         int column = 0;
//         SAXParseException spe = new SAXParseException("zero values", null, null, line, column);
//         SaxEventRecorder spy = spy(recorder);
//         spy.warning(spe);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         verify(spy).addWarn(msgCaptor.capture(), any());
//         String expected = CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column;
//         assertEquals(expected, msgCaptor.getValue());
//     }

//     @Test
//     @DisplayName("warning_negativeLineAndColumn – negative line/column numbers")
//     void warning_negativeLineAndColumn() throws Exception {
//         int line = -5;
//         int column = -10;
//         SAXParseException spe = new SAXParseException("negative values", null, null, line, column);
//         SaxEventRecorder spy = spy(recorder);
//         spy.warning(spe);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         verify(spy).addWarn(msgCaptor.capture(), any());
//         String expected = CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column;
//         assertEquals(expected, msgCaptor.getValue());
//     }

//     @Test
//     @DisplayName("warning_largeLineAndColumn – max int values")
//     void warning_largeLineAndColumn() throws Exception {
//         int line = Integer.MAX_VALUE;
//         int column = Integer.MAX_VALUE;
//         SAXParseException spe = new SAXParseException("max int", null, null, line, column);
//         SaxEventRecorder spy = spy(recorder);
//         spy.warning(spe);
//         ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
//         verify(spy).addWarn(msgCaptor.capture(), any());
//         String expected = CoreConstants.XML_PARSING + " - Parsing warning on line " + line + " and column " + column;
//         assertEquals(expected, msgCaptor.getValue());
//     }

    @Test
    @DisplayName("warning_nullException – passing null should throw NPE")
    void warning_nullException() {
        assertThrows(NullPointerException.class, () -> recorder.warning(null), "Calling warning(null) must result in a NullPointerException");
    }

//     @Test
//     @DisplayName("warning_addWarnThrows – internal addWarn throws IllegalStateException")
//     void warning_addWarnThrows() throws Exception {
//         // GIVEN – a spy that throws from addWarn
//         SAXParseException spe = new SAXParseException("test warning", null, null, 10, 20);
//         SaxEventRecorder spy = spy(recorder);
//         doThrow(new IllegalStateException("addWarn failure")).when(spy).addWarn(anyString(), any(Throwable.class));
//         // WHEN / THEN – the IllegalStateException must propagate
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spy.warning(spe), "The IllegalStateException from addWarn should not be caught");
//         assertEquals("addWarn failure", thrown.getMessage());
//     }

    @Test
    @DisplayName("warning_speThrowsRuntime – SPE throws RuntimeException on getLineNumber")
    void warning_speThrowsRuntime() {
        // Create a SAXParseException subclass that throws on getLineNumber()
        class BadSAXParseException extends SAXParseException {

            BadSAXParseException(String message) {
                super(message, null);
            }

            @Override
            public int getLineNumber() {
                throw new IllegalStateException("line number broken");
            }
        }
        SAXParseException badSpe = new BadSAXParseException("boom");
        // The warning method directly calls spe.getLineNumber(), so the exception bubbles up
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> recorder.warning(badSpe), "RuntimeException from getLineNumber() must propagate");
        assertEquals("line number broken", thrown.getMessage());
    }
}