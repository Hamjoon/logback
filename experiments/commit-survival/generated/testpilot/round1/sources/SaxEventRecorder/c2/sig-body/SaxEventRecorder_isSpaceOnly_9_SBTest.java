package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SaxEventRecorder#isSpaceOnly(String)}.
 */
public class SaxEventRecorder_isSpaceOnly_9_SBTest {

    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Empty string – should be considered space‑only
        assertThat(recorder.isSpaceOnly(""), is(true));

        // Only ordinary spaces
        assertThat(recorder.isSpaceOnly("   "), is(true));

        // Mixed whitespace characters (space, tab, newline)
        assertThat(recorder.isSpaceOnly("\t\n  "), is(true));

        // Non‑whitespace character – should be false
        assertThat(recorder.isSpaceOnly("a"), is(false));

        // Whitespace surrounding a non‑whitespace character – should be false
        assertThat(recorder.isSpaceOnly(" a "), is(false));

        // Unicode non‑breaking space is not trimmed by String.trim()
        assertThat(recorder.isSpaceOnly("\u00A0"), is(false));
    }
}
