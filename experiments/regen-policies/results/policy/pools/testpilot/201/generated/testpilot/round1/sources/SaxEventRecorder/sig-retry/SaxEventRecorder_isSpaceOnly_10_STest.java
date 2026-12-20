package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_isSpaceOnly_10_STest {

    @Test
    public void testIsSpaceOnly() {
        // SaxEventRecorder does not have a no‑arg constructor; it requires a Context.
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // null should be considered not space‑only
        assertFalse("null input should return false", recorder.isSpaceOnly(null));

        // empty string is technically space‑only (no non‑space characters)
        assertTrue("empty string should return true", recorder.isSpaceOnly(""));

        // single space
        assertTrue("single space should return true", recorder.isSpaceOnly(" "));

        // multiple spaces
        assertTrue("multiple spaces should return true", recorder.isSpaceOnly("    "));

        // tabs and newlines are also whitespace
        assertTrue("tabs and newlines should return true", recorder.isSpaceOnly("\t\n\r"));

        // mixed whitespace characters
        assertTrue("mixed whitespace should return true", recorder.isSpaceOnly(" \t \n\r "));

        // string containing a non‑whitespace character
        assertFalse("string with a letter should return false", recorder.isSpaceOnly(" a "));

        // string containing a digit
        assertFalse("string with a digit should return false", recorder.isSpaceOnly("123"));

        // string containing punctuation
        assertFalse("string with punctuation should return false", recorder.isSpaceOnly("!@#"));

        // string with Unicode whitespace (e.g., non‑breaking space)
        assertTrue("Unicode non‑breaking space should be treated as whitespace", recorder.isSpaceOnly("\u00A0"));
    }
}
