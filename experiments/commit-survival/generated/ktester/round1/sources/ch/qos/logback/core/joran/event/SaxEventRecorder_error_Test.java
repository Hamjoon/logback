package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import static ch.qos.logback.core.CoreConstants.XML_PARSING;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;

// corrected import
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_error_Test {

    private Context context;

//     private StatusChecker statusChecker;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test so that status lists do not interfere.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid side‑effects between tests.
        context = null;
        recorder = null;
    }

    /**
     * Supplies the diverse {@link SAXParseException} instances required by the
     * parameterised test above.  Each element represents one of the cases
     * described in the JSON test‑case document.
     */
    private static Stream<SAXParseException> errorTestCases() {
        return Stream.of(// standard case
        new SAXParseException("boom", null, null, 10, 5), // edge case – zero line/column
        new SAXParseException("zero", null, null, 0, 0), // edge case – negative values
        new SAXParseException("negative", null, null, -1, -42), // Unicode / special characters
        new SAXParseException("spécïål ☃", null, null, 123, 456), // null message
        new SAXParseException(null, null, null, 7, 8), // non‑null publicId and systemId
        new SAXParseException("msg", "publicId", "systemId", 12, 34), // empty string message
        new SAXParseException("", null, null, 1, 1), // maximum integer values
        new SAXParseException("max", null, null, Integer.MAX_VALUE, Integer.MAX_VALUE), // mixed sign values
        new SAXParseException("mix", null, null, -5, 8));
    }

    @Test
    void errorAddsTwoErrorStatusesWithCorrectMessages() throws Exception {
        // --------------------------------------------------------------------
        // GIVEN – a spy that lets us capture the invocations of addError(...)
        // --------------------------------------------------------------------
        SaxEventRecorder spyRecorder = Mockito.spy(recorder);
        // --------------------------------------------------------------------
        // WHEN – invoke the method under test
        // --------------------------------------------------------------------
        SAXParseException spe = new SAXParseException("boom", null, null, 10, 5);
        spyRecorder.error(spe);
        // --------------------------------------------------------------------
        // THEN – verify two error statuses have been added to the context
        // --------------------------------------------------------------------
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Exactly two error statuses should have been added");
        // The highest level among the statuses must be ERROR.
        int highestLevel = statusList.stream().mapToInt(Status::getLevel).max().orElse(Integer.MIN_VALUE);
        assertEquals(Status.ERROR, highestLevel, "Highest status level must be ERROR");
        // --------------------------------------------------------------------
        // Verify the content of the two messages
        // --------------------------------------------------------------------
        String expectedFirst = XML_PARSING + " - Parsing error on line " + spe.getLineNumber() + " and column " + spe.getColumnNumber();
        String expectedSecond = spe.toString();
        assertEquals(expectedFirst, statusList.get(0).getMessage(), "First error message must contain the formatted line/column info");
        assertEquals(expectedSecond, statusList.get(1).getMessage(), "Second error message must be the exception's toString() output");
        // --------------------------------------------------------------------
        // Verify that the recorder's addError(String) method was called twice
        // --------------------------------------------------------------------
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(spyRecorder, Mockito.times(2)).addError(captor.capture());
        List<String> captured = captor.getAllValues();
        assertEquals(expectedFirst, captured.get(0), "First captured argument of addError must match the formatted message");
        assertEquals(expectedSecond, captured.get(1), "Second captured argument of addError must match the exception's toString()");
    }

    /**
     * Verifies that passing {@code null} as the exception results in a
     * {@link NullPointerException}. The method under test does not perform a
     * null‑check, so the NPE is expected.
     */
    @Test
    void errorWithNullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> recorder.error(null));
    }
}