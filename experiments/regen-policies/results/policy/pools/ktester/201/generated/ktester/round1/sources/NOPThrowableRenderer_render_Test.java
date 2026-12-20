package ch.qos.logback.core.html;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NOPThrowableRenderer_render_Test {

    private NOPThrowableRenderer renderer;

    /**
     * Helper holder for a single test case.
     */
    private static final class TestData {

        final StringBuilder sbuf;

        final Object event;

        // null when sbuf is null
        final String expectedContent;

        final String description;

        TestData(StringBuilder sbuf, Object event, String expectedContent, String description) {
            this.sbuf = sbuf;
            this.event = event;
            this.expectedContent = expectedContent;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        renderer = new NOPThrowableRenderer();
    }

    static Stream<Arguments> renderCases() {
        return Stream.of(Arguments.of(new TestData(new StringBuilder("initial"), new Object(), "initial", "Verify that render does not alter a non‑empty StringBuilder when a non‑null event is supplied.")), Arguments.of(new TestData(new StringBuilder(), null, "", "Check that render leaves an empty StringBuilder unchanged even when the event argument is null.")), Arguments.of(new TestData(null, new Object(), null, "Ensure that passing a null StringBuilder does not cause a NullPointerException because the method body does not dereference sbuf.")));
    }

    static Stream<Arguments> renderNullBothCases() {
        return Stream.of(Arguments.of(new TestData(null, null, null, "Both arguments are null; verify that the method safely handles null inputs and does not throw NullPointerException.")));
    }

    static Stream<Arguments> renderNonEmptySbufNullEventCases() {
        return Stream.of(Arguments.of(new TestData(new StringBuilder("unchanged"), null, "unchanged", "Provide a non‑empty StringBuilder with a null event; ensure the builder is not modified.")));
    }

    static Stream<Arguments> renderEmptySbufNonNullEventCases() {
        return Stream.of(Arguments.of(new TestData(new StringBuilder(), new Throwable(), "", "Pass an empty StringBuilder and a non‑null Throwable event; verify that nothing is appended.")));
    }

    static Stream<Arguments> renderNonEmptySbufNonNullEventDifferentTypeCases() {
        return Stream.of(Arguments.of(new TestData(new StringBuilder("stay"), "just a string", "stay", "Supply a StringBuilder with initial content and an event of type String (not a Throwable); confirm that the renderer does not alter the builder.")));
    }

    static Stream<Arguments> renderNullSbufNullEventCases() {
        return Stream.of(Arguments.of(new TestData(null, null, null, "Both parameters are null; this is a distinct case from existing tests to ensure complete null‑handling coverage.")));
    }

    static Stream<Arguments> renderNullSbufNonNullEventCases() {
        return Stream.of(Arguments.of(new TestData(null, new RuntimeException("test"), null, "Pass a null StringBuilder with a non‑null RuntimeException event; verify that the method does not dereference sbuf.")));
    }

    @Test
    void renderShouldLeaveStringBuilderUnchanged() {
        // given
        StringBuilder sb = new StringBuilder("original");
        // any object, content is irrelevant
        Object event = new Object();
        // when
        renderer.render(sb, event);
        // then
        assertEquals("original", sb.toString(), "NOPThrowableRenderer must not alter the StringBuilder contents");
    }

    @Test
    void renderShouldHandleNullStringBuilderGracefully() {
        // given
        StringBuilder sb = null;
        Object event = new Object();
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "Calling render with a null StringBuilder should not throw");
    }

    @Test
    void renderShouldHandleNullEventGracefully() {
        // given
        StringBuilder sb = new StringBuilder("unchanged");
        Object event = null;
        // when
        renderer.render(sb, event);
        // then
        assertEquals("unchanged", sb.toString(), "NOPThrowableRenderer must not alter the StringBuilder even when event is null");
    }

    @Test
    void renderShouldHandleBothArgumentsNullGracefully() {
        // given
        StringBuilder sb = null;
        Object event = null;
        // when / then
        assertDoesNotThrow(() -> renderer.render(sb, event), "Calling render with both arguments null should not throw");
    }

    /* ---------- group: NOPThrowableRenderer.render ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderCases")
    void render_Group_NOPThrowableRenderer_render(TestData data) {
        if (data.sbuf == null) {
            // Null StringBuilder – only the absence of an exception is verified.
            assertDoesNotThrow(() -> renderer.render(null, data.event));
        } else {
            // Capture the original content, invoke, then verify it is unchanged.
            String before = data.sbuf.toString();
            assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
            assertEquals(before, data.sbuf.toString(), "StringBuilder must remain unchanged for: " + data.description);
        }
    }

    /* ---------- group: NOPThrowableRenderer.render_nullBoth ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderNullBothCases")
    void render_Group_NullBoth(TestData data) {
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
    }

    /* ---------- group: NOPThrowableRenderer.render_nonEmptySbuf_nullEvent ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderNonEmptySbufNullEventCases")
    void render_Group_NonEmptySbufNullEvent(TestData data) {
        String before = data.sbuf.toString();
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
        assertEquals(before, data.sbuf.toString(), "StringBuilder must stay unchanged when event is null.");
    }

    /* ---------- group: NOPThrowableRenderer.render_emptySbuf_nonNullEvent ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderEmptySbufNonNullEventCases")
    void render_Group_EmptySbufNonNullEvent(TestData data) {
        // should be empty
        String before = data.sbuf.toString();
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
        assertEquals(before, data.sbuf.toString(), "Empty StringBuilder must remain empty when a non‑null event is supplied.");
    }

    /* ---------- group: NOPThrowableRenderer.render_nonEmptySbuf_nonNullEventDifferentType ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderNonEmptySbufNonNullEventDifferentTypeCases")
    void render_Group_NonEmptySbufNonNullEventDifferentType(TestData data) {
        String before = data.sbuf.toString();
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
        assertEquals(before, data.sbuf.toString(), "StringBuilder must stay unchanged even when the event type is not a Throwable.");
    }

    /* ---------- group: NOPThrowableRenderer.render_nullSbuf_nullEvent ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderNullSbufNullEventCases")
    void render_Group_NullSbufNullEvent(TestData data) {
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
    }

    /* ---------- group: NOPThrowableRenderer.render_nullSbuf_nonNullEvent ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("renderNullSbufNonNullEventCases")
    void render_Group_NullSbufNonNullEvent(TestData data) {
        assertDoesNotThrow(() -> renderer.render(data.sbuf, data.event));
    }
}
