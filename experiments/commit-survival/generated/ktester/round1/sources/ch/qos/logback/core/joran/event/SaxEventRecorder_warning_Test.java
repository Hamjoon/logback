package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import java.util.List;
import static ch.qos.logback.core.CoreConstants.XML_PARSING;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_warning_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh Context for each test
        context = new ContextBase();
        // Create a real recorder and then spy on it – this lets the real logic run
        // while still allowing us to verify internal method calls.
        recorder = spy(new SaxEventRecorder(context));
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        recorder = null;
        context = null;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     */
    private static Stream<Arguments> warningTestCases() {
        return Stream.of(// Typical positive numbers
        Arguments.of("Typical case: positive line and column numbers", new SAXParseException("msg", null, null, 10, 20), XML_PARSING + " - Parsing warning on line 10 and column 20"), // Zero values
        Arguments.of("Edge case: line and column are zero", new SAXParseException("msg", null, null, 0, 0), XML_PARSING + " - Parsing warning on line 0 and column 0"), // Negative numbers
        Arguments.of("Negative line/column numbers", new SAXParseException("msg", null, null, -5, -12), XML_PARSING + " - Parsing warning on line -5 and column -12"), // Maximum integer values
        Arguments.of("Maximum integer values", new SAXParseException("msg", null, null, Integer.MAX_VALUE, Integer.MAX_VALUE), XML_PARSING + " - Parsing warning on line " + Integer.MAX_VALUE + " and column " + Integer.MAX_VALUE), // Integer.MIN_VALUE line, Integer.MAX_VALUE column
        Arguments.of("Line = Integer.MIN_VALUE, column = Integer.MAX_VALUE", new SAXParseException(null, "pubId", "sysId", Integer.MIN_VALUE, Integer.MAX_VALUE), XML_PARSING + " - Parsing warning on line " + Integer.MIN_VALUE + " and column " + Integer.MAX_VALUE), // Integer.MIN_VALUE line, column zero
        Arguments.of("Line = Integer.MIN_VALUE, column = 0", new SAXParseException("msg", "pubId", "sysId", Integer.MIN_VALUE, 0), XML_PARSING + " - Parsing warning on line " + Integer.MIN_VALUE + " and column 0"), // Line zero, column = Integer.MIN_VALUE
        Arguments.of("Line = 0, column = Integer.MIN_VALUE", new SAXParseException("msg", "pubId", "sysId", 0, Integer.MIN_VALUE), XML_PARSING + " - Parsing warning on line 0 and column " + Integer.MIN_VALUE), // Exception message contains special characters – they should not affect the warning
        Arguments.of("Exception message contains quotes, newline and tab", new SAXParseException("Special chars: \"\n\t", null, null, 123, 456), XML_PARSING + " - Parsing warning on line 123 and column 456"), // Public and system identifiers non‑null – they are ignored by warning()
        Arguments.of("Public and system identifiers are non‑null", new SAXParseException("msg", "publicId", "systemId", 7, 8), XML_PARSING + " - Parsing warning on line 7 and column 8"));
    }

    @Test
    void warningAddsAStatusWithCorrectMessage() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        int lineNumber = 10;
        int columnNumber = 20;
        SAXParseException spe = new SAXParseException("dummy", null, null, lineNumber, columnNumber);
        // WHEN – invoking the warning method
        recorder.warning(spe);
        // THEN – a WARN status should be recorded in the context
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been added");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "The status level must be WARN");
        String expectedMessage = XML_PARSING + " - Parsing warning on line " + lineNumber + " and column " + columnNumber;
        assertTrue(status.getMessage().contains(expectedMessage), "Status message should contain the formatted warning information");
    }

    /**
     * Parameterised test that verifies {@code addWarn(String, Throwable)} is called
     * with the exact message and the same {@link SAXParseException} instance.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("warningTestCases")
    void warningInvokesAddWarnWithCorrectArguments(String description, SAXParseException spe, String expectedMessage) throws Exception {
        // WHEN
        recorder.warning(spe);
        // THEN – verify that the protected method addWarn(String, Throwable) was called once
        verify(recorder, times(1)).addWarn(expectedMessage, spe);
    }

    /**
     * Verifies that passing {@code null} to {@code warning} results in a
     * {@link NullPointerException}. The method dereferences the argument to obtain
     * line/column numbers, so a NPE is the expected behaviour.
     */
    @Test
    void warningThrowsNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> recorder.warning(null));
    }
}
