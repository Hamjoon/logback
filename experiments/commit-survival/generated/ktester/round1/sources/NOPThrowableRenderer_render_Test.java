package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPThrowableRenderer_render_Test {

    private NOPThrowableRenderer renderer;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method.
        renderer = new NOPThrowableRenderer();
    }

    /**
     * Supplies test cases where the StringBuilder is non‑null.
     * The renderer must leave the buffer unchanged regardless of the event value.
     */
    private static Stream<Arguments> nonNullStringBuilderCases() {
        return Stream.of(// normal non‑null parameters
        Arguments.of("initial", "some event"), // empty StringBuilder
        Arguments.of("", "any event"), // large buffer (1000 'a' characters)
        Arguments.of("a".repeat(1000), "large event"), // generic Object as event
        Arguments.of("unchanged", new Object()), // Throwable as event
        Arguments.of("still same", new RuntimeException("test")), // repeated calls – we will invoke render twice in the test
        Arguments.of("repeat", "first call"));
    }

    /**
     * Supplies test cases where the StringBuilder argument is null.
     * The method must simply return without throwing.
     */
    private static Stream<Arguments> nullStringBuilderCases() {
        return Stream.of(Arguments.of("any event"), // both arguments null
        Arguments.of(null), Arguments.of(new RuntimeException("test")));
    }

    @Test
    void render_doesNotModifyStringBuilder() {
        // given
        StringBuilder sb = new StringBuilder("initial");
        // any object; its content is irrelevant
        Object event = new Object();
        // when
        renderer.render(sb, event);
        // then
        assertEquals("initial", sb.toString(), "NOPThrowableRenderer.render should leave the StringBuilder unchanged");
    }

    @Test
    void render_withNullStringBuilderDoesNotThrow() {
        // given
        StringBuilder sb = null;
        Object event = new Object();
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "Calling render with a null StringBuilder should not throw an exception");
    }

    @Test
    void render_withNullEventDoesNotThrow() {
        // given
        StringBuilder sb = new StringBuilder("data");
        Object event = null;
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "Calling render with a null event should not throw an exception");
        // also verify that sb is unchanged
        assertEquals("data", sb.toString(), "StringBuilder should remain unchanged when event is null");
    }

    @ParameterizedTest(name = "[{index}] sb=\"{0}\" event={1}")
    @MethodSource("nonNullStringBuilderCases")
    void render_doesNotModifyStringBuilder_whenParametersNonNull(String initialContent, Object event) {
        // given
        StringBuilder sb = new StringBuilder(initialContent);
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "render should never throw for non‑null parameters");
        assertEquals(initialContent, sb.toString(), "StringBuilder content must remain unchanged after render");
    }

    @ParameterizedTest(name = "[{index}] event={0}")
    @MethodSource("nullStringBuilderCases")
    void render_withNullStringBuilderDoesNotThrowParameterized(Object event) {
        // given
        StringBuilder sb = null;
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "render must handle a null StringBuilder gracefully");
    }

    /**
     * Verifies idempotence: two consecutive invocations with the same
     * non‑null StringBuilder must leave the buffer unchanged after each call.
     */
    @Test
    void render_isIdempotentAcrossMultipleCalls() {
        // given
        StringBuilder sb = new StringBuilder("repeat");
        Object firstEvent = "first call";
        Object secondEvent = "second call";
        // first call
        assertDoesNotThrow(() -> renderer.render(sb, firstEvent), "First render call should not throw");
        assertEquals("repeat", sb.toString(), "Buffer must stay unchanged after first call");
        // second call
        assertDoesNotThrow(() -> renderer.render(sb, secondEvent), "Second render call should not throw");
        assertEquals("repeat", sb.toString(), "Buffer must stay unchanged after second call");
    }
}
