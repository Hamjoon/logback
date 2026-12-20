package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_fatalError_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and SaxEventRecorder for each test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        context = null;
        recorder = null;
    }

    /**
     * Supplies a range of {@link SAXParseException}s together with the
     * expected first error message (the one that contains the line/column
     * information). The second message is always {@code spe.toString()}.
     */
    private static Stream<Arguments> fatalErrorArguments() {
        return Stream.of(// typical positive line/column
        Arguments.of(new SAXParseException("boom", null, null, 12, 34), CoreConstants.XML_PARSING + " - Parsing fatal error on line 12 and column 34"), // zero line/column
        Arguments.of(new SAXParseException("zero", null, null, 0, 0), CoreConstants.XML_PARSING + " - Parsing fatal error on line 0 and column 0"), // negative line/column
        Arguments.of(new SAXParseException("negative", null, null, -5, -10), CoreConstants.XML_PARSING + " - Parsing fatal error on line -5 and column -10"), // null message inside the exception
        Arguments.of(new SAXParseException(null, null, null, 7, 8), CoreConstants.XML_PARSING + " - Parsing fatal error on line 7 and column 8"));
    }

    @Test
    void fatalErrorAddsTwoErrorStatuses() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        SAXParseException spe = new SAXParseException(// message
        "test message", // publicId
        "publicId", // systemId
        "systemId", // lineNumber
        10, // columnNumber
        20);
        // WHEN – fatalError is invoked
        recorder.fatalError(spe);
        // THEN – two error Status objects are added to the Context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Two status entries should be recorded");
        String expectedFirstMessage = CoreConstants.XML_PARSING + " - Parsing fatal error on line 10 and column 20";
        assertTrue(statusList.get(0).getMessage().contains(expectedFirstMessage), "First status should contain the formatted parsing error message");
        assertTrue(statusList.get(1).getMessage().contains(spe.toString()), "Second status should contain the exception's toString representation");
    }

    @ParameterizedTest(name = "[{index}] line={0.lineNumber}, column={0.columnNumber}")
    @MethodSource("fatalErrorArguments")
    void fatalErrorAddsTwoErrorMessages(SAXParseException spe, String expectedFirstMessage) throws Exception {
        // --------------------------------------------------------------------
        // GIVEN – a spy of SaxEventRecorder so we can capture calls to addError
        // --------------------------------------------------------------------
        SaxEventRecorder spyRecorder = spy(recorder);
        // --------------------------------------------------------------------
        // WHEN – fatalError is invoked with the supplied exception
        // --------------------------------------------------------------------
        spyRecorder.fatalError(spe);
        // --------------------------------------------------------------------
        // THEN – verify that addError(String) was called exactly twice and
        //        that the arguments match the expectations.
        // --------------------------------------------------------------------
        // Capture the arguments passed to addError
        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(spyRecorder, times(2)).addError(captor.capture());
        List<String> captured = captor.getAllValues();
        assertEquals(2, captured.size(), "addError should be called twice");
        // first call – formatted parsing error message
        assertEquals(expectedFirstMessage, captured.get(0), "First error message should contain the formatted line/column info");
        // second call – the exception's toString()
        assertEquals(spe.toString(), captured.get(1), "Second error message should be the exception's toString()");
    }

    @Test
    void fatalErrorWithNullExceptionThrowsNullPointerException() {
        // GIVEN – a null SAXParseException
        SAXParseException nullSpe = null;
        // WHEN / THEN – invoking fatalError should throw NPE because the
        // implementation does not guard against a null argument.
        assertThrows(NullPointerException.class, () -> recorder.fatalError(nullSpe));
    }

    @Test
    void fatalErrorPropagatesRuntimeExceptionFromAddError() {
        // GIVEN – a normal exception instance
        SAXParseException spe = new SAXParseException("boom", null, null, 12, 34);
        // Create a spy that throws an unchecked exception from addError
        SaxEventRecorder spyRecorder = spy(recorder);
        doThrow(new IllegalStateException("addError failed")).when(spyRecorder).addError(anyString());
        // WHEN / THEN – the IllegalStateException should propagate out of fatalError
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyRecorder.fatalError(spe), "Unchecked exceptions from addError must not be swallowed");
        assertEquals("addError failed", thrown.getMessage());
    }
}
