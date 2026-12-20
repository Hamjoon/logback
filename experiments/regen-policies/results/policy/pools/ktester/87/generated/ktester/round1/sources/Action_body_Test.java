package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Action_body_Test {

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    private TestAction testAction;

    /**
     * Simple concrete implementation of the abstract {@link Action}.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for the test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (necessary when not using the MockitoExtension on fields)
        MockitoAnnotations.openMocks(this);
        // Build the interpretation context with the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the concrete Action subclass.
        testAction = new TestAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the body method does not interact with the mocks.
        // This also serves as a sanity check that no unexpected calls were made.
        verifyNoInteractions(mockContext, mockInterpreter);
    }

    /**
     * Supplies all argument combinations required by the test matrix.
     *
     * @return a stream of {@link Arguments} each containing
     *         (intercon, body, description)
     */
    private static Stream<Arguments> bodyParameters() {
        // Regular mock that does nothing
        SaxEventInterpretationContext normalMock = mock(SaxEventInterpretationContext.class);
        // Mock that throws on any method call – used to prove that {@code body}
        // never dereferences the context.
        SaxEventInterpretationContext throwingMock = mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("Should not be called");
        });
        // A very long string (5 000 characters) to test handling of large bodies.
        String longString = "a".repeat(5_000);
        return Stream.of(// ---- Action.body method behavior ----
        Arguments.of(normalMock, "some text", "Standard case: both parameters non‑null"), Arguments.of(null, "any string", "Null intercon – should be accepted"), Arguments.of(normalMock, null, "Null body – should be accepted"), Arguments.of(null, null, "Both parameters null – still valid"), // ---- Action.body edge cases ----
        Arguments.of(normalMock, "", "Empty string body"), Arguments.of(normalMock, "   ", "Whitespace‑only body"), Arguments.of(normalMock, longString, "Very long body string"), Arguments.of(normalMock, "<tag>value</tag>", "XML‑like markup in body"), Arguments.of(throwingMock, "any", "Intercon mock that throws on any call – body must ignore it"));
    }

    @Test
    void bodyDoesNotThrowWhenBodyIsNull() {
        assertDoesNotThrow(() -> testAction.body(interpretationContext, null));
    }

    @Test
    void bodyDoesNotThrowWhenBodyIsNonNull() {
        String sampleBody = "<sample>content</sample>";
        assertDoesNotThrow(() -> testAction.body(interpretationContext, sampleBody));
    }

    /**
     * Executes {@link Action#body(SaxEventInterpretationContext, String)} with
     * a variety of argument combinations.  For every combination the method
     * must complete without throwing an exception and must not touch the
     * supplied {@code SaxEventInterpretationContext}.
     *
     * @param intercon   the interpretation context (may be {@code null})
     * @param body        the body string (may be {@code null})
     * @param description textual description used as the test name
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("bodyParameters")
    void bodyDoesNotThrowVarious(SaxEventInterpretationContext intercon, String body, String description) {
        assertDoesNotThrow(() -> testAction.body(intercon, body), description);
    }
}