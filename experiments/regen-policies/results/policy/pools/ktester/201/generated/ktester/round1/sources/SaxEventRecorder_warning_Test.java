package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_warning_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and the recorder before each test
        context = new ContextBase();
        // Spy the recorder so we can verify internal calls while preserving real behaviour
        recorder = spy(new SaxEventRecorder(context));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any status entries to avoid cross‑test contamination
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    /**
     * Supplies line/column combinations together with the exact message that
     * {@code warning()} is expected to build.
     */
    private static Stream<Arguments> normalAndEdgeCases() {
        return Stream.of(// normal case
        Arguments.of(12, 34, CoreConstants.XML_PARSING + " - Parsing warning on line 12 and column 34"), // zero values
        Arguments.of(0, 0, CoreConstants.XML_PARSING + " - Parsing warning on line 0 and column 0"), // negative values
        Arguments.of(-5, -10, CoreConstants.XML_PARSING + " - Parsing warning on line -5 and column -10"), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, CoreConstants.XML_PARSING + " - Parsing warning on line " + Integer.MAX_VALUE + " and column " + Integer.MAX_VALUE), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, CoreConstants.XML_PARSING + " - Parsing warning on line " + Integer.MIN_VALUE + " and column " + Integer.MIN_VALUE), // another typical case
        Arguments.of(7, 13, CoreConstants.XML_PARSING + " - Parsing warning on line 7 and column 13"));
    }

    @Test
    void warningAddsCorrectStatus() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        int line = 7;
        int column = 15;
        SAXParseException spe = new SAXParseException("dummy", null, null, line, column);
        // WHEN – the warning method is invoked
        recorder.warning(spe);
        // THEN – a WARN status with the expected message should be recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been added");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        String msg = status.getMessage();
        // The message is built from XML_PARSING constant + details; we only assert the dynamic part
        assertTrue(msg.contains("Parsing warning on line " + line), "Message should contain the line number");
        assertTrue(msg.contains("and column " + column), "Message should contain the column number");
        // The throwable attached to the status must be the original exception
        assertSame(spe, status.getThrowable(), "Throwable attached to the status must be the original exception");
    }

    @ParameterizedTest(name = "{index}: line={0}, column={1}")
    @MethodSource("normalAndEdgeCases")
    void warningCallsAddWarnWithCorrectMessage(int line, int column, String expectedMessage) throws Exception {
        // GIVEN
        SAXParseException spe = new SAXParseException("irrelevant", null, null, line, column);
        int sizeBefore = recorder.getSaxEventList().size();
        // WHEN
        recorder.warning(spe);
        // THEN – verify that addWarn was called exactly once with the expected arguments
        verify(recorder, times(1)).addWarn(expectedMessage, spe);
        // Ensure no SaxEvent was added as a side‑effect
        assertEquals(sizeBefore, recorder.getSaxEventList().size(), "warning() must not modify the internal saxEventList");
        // Also verify that a WARN status has been recorded in the context
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been added");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        assertSame(spe, status.getThrowable(), "Throwable attached to the status must be the original exception");
        assertTrue(status.getMessage().contains(expectedMessage), "Status message should contain the constructed warning text");
    }

    @Test
    void warningThrowsNullPointerExceptionWhenArgumentIsNull() {
        // GIVEN
        SAXParseException nullSpe = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.warning(nullSpe), "Passing a null SAXParseException must result in NullPointerException");
    }

    @Test
    void warningDoesNotAddSaxEventAndInvokesAddWarnExactlyOnce() throws Exception {
        // GIVEN
        SAXParseException spe = new SAXParseException("msg", null, null, 3, 9);
        int initialSize = recorder.getSaxEventList().size();
        // WHEN
        recorder.warning(spe);
        // THEN – verify single addWarn invocation
        verify(recorder, times(1)).addWarn(CoreConstants.XML_PARSING + " - Parsing warning on line 3 and column 9", spe);
        // Verify that the internal list of SaxEvents is unchanged
        assertEquals(initialSize, recorder.getSaxEventList().size(), "warning() must not modify saxEventList");
    }
}