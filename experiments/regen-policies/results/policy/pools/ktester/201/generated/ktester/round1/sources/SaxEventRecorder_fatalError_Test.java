package ch.qos.logback.core.joran.event;

import static ch.qos.logback.core.CoreConstants.XML_PARSING;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.SAXParseException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_fatalError_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation; it does not affect the verification
        // because we spy on the recorder and intercept the addError calls.
        context = new ContextBase();
        recorder = spy(new SaxEventRecorder(context));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy so that previous interactions do not affect the next test.
        reset(recorder);
    }

    /**
     * Supplies the arguments for {@link #fatalError_ForVariousExceptions_LogsTwoMessagesInOrder}.
     */
    private static Stream<Arguments> fatalErrorArguments() {
        return Stream.of(// Typical case
        Arguments.of(new SAXParseException("Invalid element", null, null, 12, 34), XML_PARSING + " - Parsing fatal error on line 12 and column 34"), // Edge case: empty message, line/column = 0
        Arguments.of(new SAXParseException("", null, null, 0, 0), XML_PARSING + " - Parsing fatal error on line 0 and column 0"), // Unusual case: special characters and negative numbers
        Arguments.of(new SAXParseException("Special chars <> & \" ", null, null, -5, -10), XML_PARSING + " - Parsing fatal error on line -5 and column -10"));
    }

    @Test
    void fatalErrorAddsTwoErrorMessages() throws Exception {
        // GIVEN – a SAXParseException with known line/column numbers
        int line = 7;
        int column = 23;
        SAXParseException spe = new SAXParseException("boom", null, null, line, column);
        // WHEN – fatalError is invoked
        recorder.fatalError(spe);
        // THEN – two error messages are forwarded to addError(...)
        String expectedFirstMessage = XML_PARSING + " - Parsing fatal error on line " + line + " and column " + column;
        // Verify the exact calls (order is not important for this method)
        verify(recorder).addError(expectedFirstMessage);
        verify(recorder).addError(spe.toString());
    }

    /**
     * Parameterized test covering the three typical scenarios described in the JSON test
     * specification:
     * <ul>
     *   <li>normal message with positive line/column numbers</li>
     *   <li>empty message with zero line/column numbers</li>
     *   <li>special characters and negative line/column numbers</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: line={1}, column={2}")
    @MethodSource("fatalErrorArguments")
    void fatalError_ForVariousExceptions_LogsTwoMessagesInOrder(SAXParseException spe, String expectedFirstMessage) throws Exception {
        // WHEN
        recorder.fatalError(spe);
        // THEN – verify that addError was called twice and in the correct order.
        InOrder inOrder = inOrder(recorder);
        // first call: the formatted message
        inOrder.verify(recorder).addError(expectedFirstMessage);
        // second call: the exception's toString()
        inOrder.verify(recorder).addError(spe.toString());
        // Also verify that the fatalError method itself was invoked (to satisfy Mockito's
        // verification of all interactions on the spy).
        verify(recorder).fatalError(spe);
        // no more interactions
        verifyNoMoreInteractions(recorder);
    }

    /**
     * Verifies that passing {@code null} as the {@link SAXParseException} results in a
     * {@link NullPointerException}. The implementation directly dereferences the argument,
     * so the exception is expected.
     */
    @Test
    void fatalError_NullArgument_ThrowsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> recorder.fatalError(null));
    }
}
