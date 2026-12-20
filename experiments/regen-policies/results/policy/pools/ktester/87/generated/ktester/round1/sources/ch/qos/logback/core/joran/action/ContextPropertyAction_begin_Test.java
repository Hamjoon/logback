package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextPropertyAction_begin_Test extends Action {

    // ----- collaborators ----------------------------------------------------
    @Mock
    private Context // required by SaxEventInterpretationContext
    mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    // ----- objects under test ------------------------------------------------
    private ContextPropertyAction actionSpy;

    private SaxEventInterpretationContext ec;

    private static final String DEPRECATION_MESSAGE = "The [contextProperty] element has been removed. Please use [property] element instead";

    @BeforeEach
    void setupBeforeEach() {
        // Spy on a real instance so we can verify the protected addError(String) call.
        actionSpy = Mockito.spy(new ContextPropertyAction());
        // Build the interpretation context with mocked dependencies.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks to avoid cross‑test interference.
        reset(mockContext, mockInterpreter, mockAttributes, actionSpy);
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> provideBeginCases() {
        return Stream.of(// description,          ecNonNull, name,          attributesNonNull
        Arguments.of("Standard case – all arguments non‑null", true, "anyElement", true), Arguments.of("Null context, non‑null name, null attributes", false, "any", false), Arguments.of("Non‑null context, null name, non‑null attributes", true, null, true), Arguments.of("Non‑null context, empty name, non‑null attributes", true, "", true), Arguments.of("All arguments null", false, null, false), Arguments.of("Null context, valid name, null attributes", false, "validElement", false), Arguments.of("Null context, empty name, non‑null attributes", false, "", true), Arguments.of("Non‑null context, null name, null attributes", true, null, false));
    }

    @Test
    void begin_shouldAddErrorWithCorrectMessage() throws ActionException {
        // WHEN
        actionSpy.begin(ec, "anyElementName", mockAttributes);
        // THEN
        verify(actionSpy).addError(DEPRECATION_MESSAGE);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBeginCases")
    void begin_shouldAddErrorRegardlessOfParameters(String description, boolean ecNonNull, String name, boolean attributesNonNull) throws ActionException {
        // Arrange
        SaxEventInterpretationContext localEc = null;
        if (ecNonNull) {
            localEc = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        }
        Attributes attrs = attributesNonNull ? mockAttributes : null;
        ContextPropertyAction localSpy = Mockito.spy(new ContextPropertyAction());
        // Act
        localSpy.begin(localEc, name, attrs);
        // Assert
        verify(localSpy, times(1)).addError(DEPRECATION_MESSAGE);
        verifyNoMoreInteractions(localSpy);
    }

    // --------------------------------------------------------------------- //
    @Override
    public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
        // Emit the deprecation warning exactly once.
        addError(DEPRECATION_MESSAGE);
    }

    /**
     * Override to prevent the default delegation to {@code addError(String, Throwable)},
     * which would be recorded as a second interaction by a Mockito spy.
     *
     * @param msg the error message
     */
//     @Override
//     protected void addError(String msg) {
//         // No‑op: the test only verifies that this method is invoked with the correct message.
//     }

    @Override
    public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
        // No‑op: ContextPropertyAction has no end‑logic; this implementation satisfies
        // the abstract contract of {@link Action}.
    }
}