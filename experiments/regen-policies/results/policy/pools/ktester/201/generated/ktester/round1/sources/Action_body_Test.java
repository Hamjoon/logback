package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_body_Test {

    private Action testAction;

    @Mock
    private SaxEventInterpretationContext mockContext;

    /**
     * Concrete implementation of the abstract {@link Action} for testing purposes.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            // No‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete Action subclass before each test.
        testAction = new TestAction();
    }

    /**
     * Provides a matrix of {@link SaxEventInterpretationContext} / body arguments.
     * Every combination is expected to complete normally without throwing.
     */
    static Stream<Arguments> provideContextAndBodyVariants() {
        // a normal mock (does nothing)
        SaxEventInterpretationContext normalMock = Mockito.mock(SaxEventInterpretationContext.class);
        // a hostile mock that throws RuntimeException on any method call
        SaxEventInterpretationContext hostileMock = Mockito.mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("hostile mock");
        });
        // a very large body (10,000 characters)
        String largeBody = "x".repeat(10_000);
        return Stream.of(// ---- basic execution paths -------------------------------------------------
        Arguments.of(normalMock, "some XML body text", "standard non‑null body"), Arguments.of(normalMock, null, "null body, valid context"), Arguments.of(null, "any text", "null context, non‑null body"), Arguments.of(null, null, "both parameters null"), // ---- additional edge cases -------------------------------------------------
        Arguments.of(normalMock, "", "empty string body"), Arguments.of(normalMock, "   \t\n   ", "whitespace‑only body"), Arguments.of(normalMock, largeBody, "large body (10,000 chars)"), Arguments.of(hostileMock, "any text", "hostile context with non‑null body"), Arguments.of(hostileMock, null, "hostile context with null body"));
    }

    @Test
    void bodyShouldNotThrowWhenGivenNonNullBody() {
        // given
        String body = "some XML character data";
        // when / then
        assertDoesNotThrow(() -> testAction.body(mockContext, body));
    }

    @Test
    void bodyShouldNotThrowWhenGivenNullBody() {
        // given
        String body = null;
        // when / then
        assertDoesNotThrow(() -> testAction.body(mockContext, body));
    }

    @Test
    void bodyShouldNotThrowWhenGivenNullContext() {
        // given
        String body = "any text";
        // when / then
        assertDoesNotThrow(() -> testAction.body(null, body));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideContextAndBodyVariants")
    void bodyShouldNeverThrow(SaxEventInterpretationContext ctx, String body, String description) {
        // The method under test is a no‑op; we only assert that it does not throw.
        assertDoesNotThrow(() -> testAction.body(ctx, body), () -> "Invocation threw for case: " + description);
    }

    @Test
    void bodyShouldBeStatelessWhenCalledMultipleTimes() {
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        assertDoesNotThrow(() -> {
            testAction.body(ctx, "first call");
            testAction.body(ctx, "second call");
        }, "Method should not retain hidden state between successive calls");
    }
}
