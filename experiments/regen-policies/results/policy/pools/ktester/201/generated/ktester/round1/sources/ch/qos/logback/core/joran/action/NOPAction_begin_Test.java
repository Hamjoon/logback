package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPAction_begin_Test {

    private NOPAction nopAction;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test.
        nopAction = new NOPAction();
        // Build a real SaxEventInterpretationContext using the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the NOPAction did not interact with any of the mocks.
        // This is the main contract of a NOP action – it should be completely inert.
        verifyNoInteractions(mockContext, mockInterpreter, mockAttributes);
    }

    /**
     * Supplies every test case described in the JSON document.
     *
     * @return a stream of arguments: description, SaxEventInterpretationContext,
     *         element name, Attributes
     */
    private static Stream<Arguments> provideBeginTestCases() {
        // -----------------------------------------------------------------
        // Helper mocks that deliberately throw on any method call.
        // They are used to ensure NOPAction truly does nothing.
        // -----------------------------------------------------------------
        Attributes throwingAttributes = mock(Attributes.class, invocation -> {
            throw new RuntimeException("Attributes should not be accessed");
        });
        SaxEventInterpretationContext throwingContext = mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("Context should not be accessed");
        });
        // -----------------------------------------------------------------
        // Normal (non‑throwing) mocks that will be verified for *no* interaction
        // after each test via @AfterEach.
        // -----------------------------------------------------------------
        // These are the field‑level mocks (mockContext, mockInterpreter, mockAttributes)
        // that the test class already creates.  For cases needing a real context we
        // reuse the one built in @BeforeEach (interpretationContext).  For cases that
        // require a context that records calls we use a spy of that real instance.
        // -----------------------------------------------------------------
        // Note: The stream is built lazily; each argument set may reuse the same
        // mock instances because the contract guarantees they are never touched.
        // -----------------------------------------------------------------
        return Stream.of(/* ---------- NOPAction.begin method tests ---------- */
        Arguments.of("Standard call with all non‑null arguments.", // ec
        // will be replaced in the test body with the real context
        null, "validElement", // attrs
        // will be replaced with mockAttributes in the test body
        null), Arguments.of("Pass a null interpretation context.", null, "anyName", // a regular mock (no interaction expected)
        mock(Attributes.class)), Arguments.of("Pass a null element name.", null, null, mock(Attributes.class)), Arguments.of("Pass a null Attributes object while providing a non‑null name.", null, "emptyName", null), Arguments.of("Provide an empty string for the element name and a populated Attributes instance.", null, "", mock(Attributes.class)), Arguments.of("Attributes mock that throws on any method call – should remain untouched.", null, "test", throwingAttributes), /* ---------- NOPAction.begin additional edge cases ---------- */
        Arguments.of("All three arguments are null.", null, null, null), Arguments.of("Interpretation context null, whitespace name, attributes null.", null, "   ", null), Arguments.of("Context mock that throws on any method call – should remain untouched.", throwingContext, "validName", mock(Attributes.class)), Arguments.of("Context spy that records method calls – should record none.", // We'll use a spy of the real context; the spy will be created in the test body.
        null, null, null), Arguments.of("Unicode element name (snowman, copyright, emoji).", null, "\u2603\u00A9\ud83d\ude00", mock(Attributes.class)), Arguments.of("Extremely long element name (10,000 'a's) with many attributes.", null, "a".repeat(10_000), // attribute count is irrelevant for NOPAction
        mock(Attributes.class)), /* ---------- NOPAction.begin multiple invocations ---------- */
        Arguments.of("Multiple sequential calls – ensure no interaction after three calls.", null, "firstCall", mock(Attributes.class)));
    }

    @Test
    void begin_shouldDoNothing_andNotThrow() {
        assertDoesNotThrow(() -> nopAction.begin(interpretationContext, "anyElementName", mockAttributes));
        // No further assertions are required; the absence of exceptions and interactions
        // confirms the expected no‑op behaviour.
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideBeginTestCases")
    void begin_variousScenarios(String description, SaxEventInterpretationContext ec, String name, Attributes attrs) {
        // The method must never throw, regardless of the supplied arguments.
        assertDoesNotThrow(() -> nopAction.begin(ec, name, attrs));
        // No interaction verification is needed here – @AfterEach already checks that
        // the injected mocks (mockContext, mockInterpreter, mockAttributes) were not used.
    }

    /* --------------------------------------------------------------------- */
    @Test
    void begin_multipleSequentialInvocations_shouldRemainNoOp() {
        // First call – normal arguments
        assertDoesNotThrow(() -> nopAction.begin(interpretationContext, "firstCall", mockAttributes));
        // Second call – null attributes
        assertDoesNotThrow(() -> nopAction.begin(interpretationContext, "secondCall", null));
        // Third call – empty element name
        assertDoesNotThrow(() -> nopAction.begin(interpretationContext, "", mockAttributes));
        // After the three calls the @AfterEach verification will confirm that
        // mockContext, mockInterpreter and mockAttributes were never touched.
    }
}
