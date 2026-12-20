package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.isNull;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_getLocationSuffix_Test {

    // Mocks shared by all tests
    private ContextAware originMock;

    private Context contextMock;

    private SaxEventInterpretationContext seic;

    private SaxEventInterpreter interpreterMock;

    private Attributes attributesMock;

    private static MockedStatic<Action> actionStaticMock;

    private static final String TAG = "sampleTag";

    private static final int LINE_NUMBER = 42;

    private static final int LINE_42 = 42;

    private static final int LINE_1 = 1;

    private static final int LINE_10 = 10;

    private static final int LINE_100 = 100;

    private static final int LINE_MINUS_ONE = -1;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a static mock for the Action class. Individual stubbings are performed
        // inside each test (or parameterised test) because the required return value
        // depends on the concrete SaxEventInterpretationContext instance.
        actionStaticMock = Mockito.mockStatic(Action.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // ---- regular (instance) mocks ----
        originMock = mock(ContextAware.class);
        contextMock = mock(Context.class);
        when(originMock.getContext()).thenReturn(contextMock);
        interpreterMock = mock(SaxEventInterpreter.class);
        seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
        attributesMock = mock(Attributes.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock
        if (actionStaticMock != null) {
            actionStaticMock.close();
        }
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Typical case: non‑empty tag, line 42
        Arguments.of("appender", LINE_42, "See element [appender] near line 42", false), // Edge case: empty tag, line 1
        Arguments.of("", LINE_1, "See element [] near line 1", false), // Tag is null, line 10 (String concatenation yields "null")
        Arguments.of(null, LINE_10, "See element [null] near line 10", false), // Tag contains special XML‑like characters, line 100
        Arguments.of("my<tag>", LINE_100, "See element [my<tag>] near line 100", false), // Interpretation context is null, Action returns -1
        Arguments.of("service", LINE_MINUS_ONE, "See element [service] near line -1", true));
    }

    @Test
    void getLocationSuffix_returnsCorrectMessage() {
        // Arrange – stub the static call
        actionStaticMock.when(() -> Action.getLineNumber(seic)).thenReturn(LINE_NUMBER);
        // Create the object under test
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, TAG, attributesMock);
        // Act
        String result = validator.getLocationSuffix();
        // Assert
        String expected = "See element [" + TAG + "] near line " + LINE_NUMBER;
        assertEquals(expected, result);
    }

    /**
     * Normal behaviour test matrix derived from the JSON specification.
     *
     * Each argument consists of:
     * <ul>
     *   <li>tag value (may be {@code null} or empty)</li>
     *   <li>line number that {@code Action.getLineNumber(...)} should return</li>
     *   <li>expected message string</li>
     *   <li>a flag indicating whether the {@code seic} instance itself is {@code null}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] tag=''{0}'', line={1}, seicNull={3}")
    @MethodSource("normalCasesProvider")
    void getLocationSuffix_normalCases(String tag, int lineNumber, String expectedMessage, boolean seicIsNull) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        SaxEventInterpretationContext seic = seicIsNull ? null : new SaxEventInterpretationContext(contextMock, interpreterMock);
        // Stub the static call according to whether the context is null
        if (seicIsNull) {
            actionStaticMock.when(() -> Action.getLineNumber(isNull())).thenReturn(lineNumber);
        } else {
            actionStaticMock.when(() -> Action.getLineNumber(seic)).thenReturn(lineNumber);
        }
        // Create the validator under test
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, tag, attributesMock);
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        String actual = validator.getLocationSuffix();
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expectedMessage, actual);
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Exception propagation – Action.getLineNumber(null) throws NPE")
    void getLocationSuffix_nullSeic_throwsNPE() {
        // Arrange: static method throws NPE when called with null
        actionStaticMock.when(() -> Action.getLineNumber(isNull())).thenThrow(new NullPointerException("seic is null"));
        PreconditionValidator validator = new PreconditionValidator(originMock, null, "appender", attributesMock);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::getLocationSuffix);
    }

    @Test
    @DisplayName("Exception propagation – Action.getLineNumber(seic) throws NPE")
    void getLocationSuffix_seicThrowsNPE() {
        // Arrange: create a non‑null context but configure the static call to throw
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
        actionStaticMock.when(() -> Action.getLineNumber(seic)).thenThrow(new NullPointerException("forced NPE"));
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // Act & Assert
        assertThrows(NullPointerException.class, validator::getLocationSuffix);
    }

    @Test
    @DisplayName("Exception propagation – Action.getLineNumber(seic) throws IllegalArgumentException")
    void getLocationSuffix_seicThrowsIllegalArgumentException() {
        // Arrange: non‑null context, static method throws IllegalArgumentException
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
        actionStaticMock.when(() -> Action.getLineNumber(seic)).thenThrow(new IllegalArgumentException("forced IAE"));
        PreconditionValidator validator = new PreconditionValidator(originMock, seic, "appender", attributesMock);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, validator::getLocationSuffix);
    }
}