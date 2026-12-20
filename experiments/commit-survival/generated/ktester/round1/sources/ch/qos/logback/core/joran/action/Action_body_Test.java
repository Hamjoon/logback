package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Action_body_Test {

    // ------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    private TestAction testAction;

    /**
     * Mocked {@link SaxEventInterpretationContext} used for the “non‑null” cases.
     */
    @Mock
    SaxEventInterpretationContext mockIntercon;

    /**
     * Minimal concrete subclass Action_body_Test{@link Action} required for instantiation.
     * The abstract methods are implemented as no‑ops because they are irrelevant
     * for testing the {@code body} method.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // No‑op for test purposes.
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // No‑op for test purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a real SaxEventInterpretationContext using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Instantiate the concrete Action implementation.
        testAction = new TestAction();
    }

    /**
     * Supplies the argument matrix required by {@link #body_variations_doNotThrow}.
     *
     * <ul>
     *   <li>non‑null mock context + regular string</li>
     *   <li>non‑null mock context + empty string</li>
     *   <li>non‑null mock context + {@code null} body</li>
     *   <li>{@code null} context + regular string</li>
     *   <li>{@code null} context + {@code null} body</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    Stream<Arguments> bodyProvider() {
        return Stream.of(// regular non‑empty body
        Arguments.of(mockIntercon, "some text"), // empty body
        Arguments.of(mockIntercon, ""), // null body
        Arguments.of(mockIntercon, null), // null context, non‑null body
        Arguments.of(null, "some text"), // both arguments null
        Arguments.of(null, null));
    }

    // ------------------------------------------------------------------------
    @Test
    void body_withValidContextAndNonEmptyBody_doesNotThrow() {
        // GIVEN
        String body = "<sample>content</sample>";
        // WHEN / THEN
        assertDoesNotThrow(() -> testAction.body(interpretationContext, body));
    }

    @Test
    void body_withNullContextAndNullBody_doesNotThrow() {
        // GIVEN
        SaxEventInterpretationContext nullContext = null;
        String nullBody = null;
        // WHEN / THEN
        assertDoesNotThrow(() -> testAction.body(nullContext, nullBody));
    }

    /**
     * Executes {@link Action#body(SaxEventInterpretationContext, String)} with the
     * combinations described in the JSON test specification. All invocations are
     * expected to complete without throwing any exception.
     *
     * @param intercon the interpretation context (may be {@code null})
     * @param body     the body string (may be {@code null} or empty)
     */
    @ParameterizedTest(name = "[{index}] intercon={0}, body={1}")
    @MethodSource("bodyProvider")
    void body_variations_doNotThrow(SaxEventInterpretationContext intercon, String body) {
        assertDoesNotThrow(() -> testAction.body(intercon, body));
    }
}
