package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPThrowableRenderer_render_Test {

    private NOPThrowableRenderer renderer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        renderer = new NOPThrowableRenderer();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        renderer = null;
    }

    /**
     * Supplies the five test cases described in the JSON input.
     *
     * @return a stream of arguments for {@link #renderBehaviour_NoSideEffect}
     */
    private static Stream<Arguments> provideRenderCases() {
        return Stream.of(// 1. Normal case: non‑null StringBuilder with existing content and a non‑null event.
        Arguments.of(new StringBuilder("initial"), "some event", "initial"), // 2. Empty StringBuilder with a non‑null event.
        Arguments.of(new StringBuilder(""), "event", ""), // 3. Null StringBuilder with a non‑null event.
        Arguments.of(null, "event", null), // 4. Non‑null StringBuilder with a null event.
        Arguments.of(new StringBuilder("unchanged"), null, "unchanged"), // 5. Both parameters null.
        Arguments.of(null, null, null));
    }

    @Test
    void renderDoesNotModifyEmptyStringBuilder() {
        // given
        StringBuilder sb = new StringBuilder();
        Object event = new Object();
        // when
        renderer.render(sb, event);
        // then
        assertEquals("", sb.toString(), "StringBuilder should remain unchanged when it is initially empty");
    }

    @Test
    void renderDoesNotModifyStringBuilderWithContent() {
        // given
        StringBuilder sb = new StringBuilder("initial");
        Object event = new Object();
        // when
        renderer.render(sb, event);
        // then
        assertEquals("initial", sb.toString(), "StringBuilder content must stay the same after render");
    }

    @Test
    void renderHandlesNullStringBuilderGracefully() {
        // given
        StringBuilder sb = null;
        Object event = new Object();
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "render should not throw when StringBuilder is null");
    }

    @Test
    void renderHandlesNullEventGracefully() {
        // given
        StringBuilder sb = new StringBuilder("data");
        Object event = null;
        // when
        renderer.render(sb, event);
        // then
        assertEquals("data", sb.toString(), "StringBuilder must remain unchanged even when the event argument is null");
    }

    /**
     * Parameterised test that iterates over the five scenarios from the supplied
     * JSON description. For each combination we verify:
     * <ul>
     *   <li>no exception is thrown</li>
     *   <li>if the StringBuilder is non‑null, its content stays exactly as it was before the call</li>
     * </ul>
     *
     * @param sbuf            the StringBuilder passed to {@code render}
     * @param event           the event object passed to {@code render}
     * @param expectedContent the expected content of {@code sbuf} after the call
     *                        (null when {@code sbuf} itself is null)
     */
    @ParameterizedTest(name = "[{index}] sbuf={0}, event={1}")
    @MethodSource("provideRenderCases")
    void renderBehaviour_NoSideEffect(StringBuilder sbuf, Object event, String expectedContent) {
        // Capture the original content (if any) before invoking the method.
        String before = sbuf != null ? sbuf.toString() : null;
        // The renderer must never throw, regardless of null arguments.
        assertDoesNotThrow(() -> renderer.render(sbuf, event), "render should not throw for any combination of arguments");
        // When a StringBuilder is supplied, its content must be unchanged.
        if (sbuf != null) {
            assertEquals(expectedContent, sbuf.toString(), "StringBuilder content must remain unchanged after render");
        } else {
            // When sbuf is null there is nothing to assert about its state.
            assertNull(before, "No original StringBuilder should exist when sbuf is null");
        }
    }
}
