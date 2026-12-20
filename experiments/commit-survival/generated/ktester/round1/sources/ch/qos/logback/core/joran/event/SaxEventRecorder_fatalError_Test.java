package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import java.util.List;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_fatalError_Test {

    private static Context context;

    private SaxEventRecorder recorder;

    @BeforeAll
    static void setupBeforeAll() {
        // a fresh context for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // a new recorder for each test to avoid cross‑test contamination
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear any statuses that might have been added during the test
        context.getStatusManager().clear();
    }

    /**
     * Provides a stream of arguments covering all groups described in the
     * JSON test specification.
     */
    private static Stream<Arguments> fatalErrorProvider() {
        return Stream.of(// group: fatalError - normal SAXParseException
        Arguments.of(12, 34, "boom", null, null), Arguments.of(0, 0, "msg", null, null), Arguments.of(-5, -10, "msg", null, null), // group: fatalError - with systemId
        Arguments.of(1, 2, "boom", null, "file.xml"), // group: fatalError - with publicId only
        Arguments.of(3, 4, "oops", "publicId", null), // group: fatalError - message with special characters
        Arguments.of(5, 6, "line\n\"quote\"", null, null), // group: fatalError - maximum int values
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "max", null, null), // group: fatalError - null message
        Arguments.of(7, 8, null, null, null), // group: fatalError - extreme negative line/column
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "neg", null, null), // group: fatalError - both systemId and publicId
        Arguments.of(9, 10, "both", "publicId", "file.xml"), // group: fatalError - empty message
        Arguments.of(3, 4, "", null, null));
    }

    @Test
    void fatalErrorAddsTwoErrorStatuses() throws Exception {
        // given – a SAXParseException with known line/column numbers
        int line = 12;
        int column = 34;
        SAXParseException spe = new SAXParseException("boom", null, null, line, column);
        // when – fatalError is invoked
        recorder.fatalError(spe);
        // then – two error statuses must be present
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Exactly two statuses should have been added");
        // first status: formatted XML parsing message
        String expectedFragment = "Parsing fatal error on line " + line + " and column " + column;
        assertTrue(statusList.get(0).getMessage().contains(expectedFragment), "First status should contain the formatted parsing error message");
        // second status: the exception's toString()
        assertEquals(spe.toString(), statusList.get(1).getMessage(), "Second status should contain the exception's toString() output");
        // both statuses must be at ERROR level
        assertEquals(Status.ERROR, statusList.get(0).getLevel(), "First status should be ERROR level");
        assertEquals(Status.ERROR, statusList.get(1).getLevel(), "Second status should be ERROR level");
    }

    /**
     * Parameterized test that exercises {@code fatalError} with many different
     * {@link SAXParseException} configurations.
     *
     * @param line      line number supplied to the exception
     * @param column    column number supplied to the exception
     * @param message   exception message (may be {@code null} or empty)
     * @param publicId  public identifier (may be {@code null})
     * @param systemId  system identifier (may be {@code null})
     */
    @ParameterizedTest(name = "{index} => line={0}, column={1}, msg={2}, publicId={3}, systemId={4}")
    @MethodSource("fatalErrorProvider")
    void fatalErrorAddsTwoErrorStatusesParameterized(int line, int column, String message, String publicId, String systemId) throws Exception {
        // --------------------------------------------------------------------
        // GIVEN – a SAXParseException built according to the supplied parameters
        // --------------------------------------------------------------------
        SAXParseException spe;
        if (publicId != null && systemId != null) {
            spe = new SAXParseException(message, publicId, systemId, line, column);
        } else if (publicId != null) {
            spe = new SAXParseException(message, publicId, null, line, column);
        } else if (systemId != null) {
            spe = new SAXParseException(message, null, systemId, line, column);
        } else {
            // constructor without publicId/systemId – both are null
            spe = new SAXParseException(message, null, null, line, column);
        }
        // --------------------------------------------------------------------
        // WHEN – fatalError is invoked
        // --------------------------------------------------------------------
        recorder.fatalError(spe);
        // --------------------------------------------------------------------
        // THEN – exactly two error statuses must be present with the expected
        //        messages and levels
        // --------------------------------------------------------------------
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statusList.size(), "fatalError must add exactly two Status objects");
        String expectedFirstMessage = CoreConstants.XML_PARSING + " - Parsing fatal error on line " + line + " and column " + column;
        assertEquals(expectedFirstMessage, statusList.get(0).getMessage(), "First status should contain the formatted XML parsing message");
        assertEquals(spe.toString(), statusList.get(1).getMessage(), "Second status should contain the exception's toString() output");
        assertEquals(Status.ERROR, statusList.get(0).getLevel(), "First status must be at ERROR level");
        assertEquals(Status.ERROR, statusList.get(1).getLevel(), "Second status must be at ERROR level");
    }

    /**
     * Verifies that passing {@code null} as the exception results in a
     * {@link NullPointerException}. The implementation of {@code fatalError}
     * dereferences the argument, so a NPE is the expected behaviour.
     */
    @Test
    void fatalErrorNullSAXParseExceptionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> recorder.fatalError(null), "Calling fatalError with a null argument should throw NPE");
    }
}
