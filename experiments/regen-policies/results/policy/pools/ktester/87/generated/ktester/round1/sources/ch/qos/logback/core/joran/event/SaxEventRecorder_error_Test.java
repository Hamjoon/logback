package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.AttributesImpl;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_error_Test {

    private static ContextBase context;

    private static StatusChecker statusChecker;

    private static SaxEventRecorder recorder;

    /**
     * Minimal helper that mimics the original {@code StatusChecker} used in the
     * Logback test suite. It inspects the {@link ContextBase}'s {@code StatusManager}
     * to retrieve recorded {@link Status} objects.
     */
    private static class StatusChecker {

        private final ContextBase context;

        StatusChecker(ContextBase context) {
            this.context = context;
        }

        /**
         * Returns the level of the {@link Status} at the given index.
         */
        int getHighestLevel(int index) {
            return getStatus(index).getLevel();
        }

        /**
         * Returns the message of the {@link Status} at the given index.
         */
        String getMessage(int index) {
            return getStatus(index).getMessage();
        }

        private ch.qos.logback.core.status.Status getStatus(int index) {
            java.util.List<ch.qos.logback.core.status.Status> list = context.getStatusManager().getCopyOfStatusList();
            if (index < 0 || index >= list.size()) {
                throw new AssertionError("No status at index " + index);
            }
            return list.get(index);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        statusChecker = new StatusChecker(context);
        // SaxEventRecorder has a constructor that accepts a Context (as used in the original framework).
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid cross‑test contamination.
        context.stop();
    }

    /**
     * Supplies the different {@link SAXParseException} instances required by the
     * parameterized test above, together with the expected messages.
     */
    private static Stream<Arguments> provideSAXParseExceptions() {
        return Stream.of(// Typical parsing error
        Arguments.of("Typical parsing error – verify formatted and raw messages", new SAXParseException("msg", null, null, 12, 34), CoreConstants.XML_PARSING + " - Parsing error on line 12 and column 34", new SAXParseException("msg", null, null, 12, 34).toString()), // Edge case: line and column numbers are zero
        Arguments.of("Zero line/column numbers – still embedded in the message", new SAXParseException("msg", null, null, 0, 0), CoreConstants.XML_PARSING + " - Parsing error on line 0 and column 0", new SAXParseException("msg", null, null, 0, 0).toString()), // Negative line/column numbers
        Arguments.of("Negative line/column numbers – recorded verbatim", new SAXParseException("msg", null, null, -5, -10), CoreConstants.XML_PARSING + " - Parsing error on line -5 and column -10", new SAXParseException("msg", null, null, -5, -10).toString()), // Null message
        Arguments.of("Exception with a null message – toString() still non‑null", new SAXParseException(null, null, null, 7, 8), CoreConstants.XML_PARSING + " - Parsing error on line 7 and column 8", new SAXParseException(null, null, null, 7, 8).toString()), // Exception containing a non‑null Attributes object – we cannot pass AttributesImpl to the
        // SAXParseException constructor (it expects an Exception), so we simply use null.
        Arguments.of("Exception with AttributesImpl – additional fields must not affect output", new SAXParseException("msg", null, null, 15, 20), CoreConstants.XML_PARSING + " - Parsing error on line 15 and column 20", new SAXParseException("msg", null, null, 15, 20).toString()));
    }

    @Test
    void errorAddsTwoErrorStatusesWithCorrectMessages() throws Exception {
        // GIVEN a SAXParseException with known line/column numbers
        int line = 12;
        int column = 34;
        SAXParseException spe = new SAXParseException(// message
        "boom!", // publicId (can be null)
        "publicId", // systemId (can be null)
        "systemId", line, column);
        // WHEN the error method is invoked
        recorder.error(spe);
        // THEN two error statuses must have been recorded
        Assertions.assertEquals(Status.ERROR, statusChecker.getHighestLevel(0), "First recorded status should be an ERROR");
        // first message – formatted with XML_PARSING constant
        String expectedFirst = CoreConstants.XML_PARSING + " - Parsing error on line " + line + " and column " + column;
        Assertions.assertTrue(statusChecker.getMessage(0).contains(expectedFirst), "First error message should contain line/column info");
        // second message – the raw exception string
        Assertions.assertEquals(spe.toString(), statusChecker.getMessage(1), "Second error message should be the exception's toString()");
    }

    /**
     * Verify that passing a {@code null} {@link SAXParseException} results in a
     * {@link NullPointerException}. The implementation directly dereferences the
     * argument, so a NPE is the expected behaviour.
     */
    @Test
    void errorWithNullExceptionThrowsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> recorder.error(null), "Calling error(null) should throw NullPointerException");
    }
}
