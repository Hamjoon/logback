package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper methods to create controlled exception stacks                  */
    /* ---------------------------------------------------------------------- */

    /** Generates an exception with a custom message and a deterministic stack trace. */
    private Throwable generateException(String message) {
        try {
            methodA(message);
            return null; // never reached
        } catch (Throwable t) {
            return t;
        }
    }

    private void methodA(String msg) throws Exception {
        methodB(msg);
    }

    private void methodB(String msg) throws Exception {
        throw new Exception(msg);
    }

    /** Generates a chained exception where the cause and the wrapper share common frames. */
    private Throwable generateChainedExceptionWithCommonFrames(String wrapperMsg, String causeMsg) {
        try {
            wrapperMethod(wrapperMsg, causeMsg);
            return null; // never reached
        } catch (Throwable t) {
            return t;
        }
    }

    private void wrapperMethod(String wrapperMsg, String causeMsg) throws Exception {
        try {
            methodA(causeMsg);               // cause stack trace ends here
        } catch (Exception cause) {
            // re‑throw a new exception; the stack trace will contain the catch block,
            // thus sharing the lower frames with the cause.
            throw new Exception(wrapperMsg, cause);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertSimpleException() {
        Throwable t = generateException("simple error");
        String[] result = ThrowableToStringArray.convert(t);

        // first line must be the fully‑qualified class name + message
        assertThat(result[0], is(t.getClass().getName() + ": simple error"));

        // subsequent lines must start with a tab and "at"
        assertTrue("Stack trace lines should start with \"\\tat \"",
                result[1].startsWith("\tat "));
    }

    @Test
    public void testConvertExceptionWithNullMessage() {
        Throwable t = generateException(null); // message is null
        String[] result = ThrowableToStringArray.convert(t);

        // No trailing colon when message is null
        assertThat(result[0], is(t.getClass().getName()));
    }

    @Test
    public void testConvertWithCause() {
        // Build a wrapper exception with a cause
        Throwable cause = generateException("root cause");
        Throwable wrapper = new RuntimeException("wrapper", cause);
        String[] result = ThrowableToStringArray.convert(wrapper);

        // first line – wrapper
        assertThat(result[0], is(RuntimeException.class.getName() + ": wrapper"));

        // locate the "Caused by" line – it should be the line after the wrapper's stack trace
        List<String> lines = java.util.Arrays.asList(result);
        int index = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(CoreConstants.CAUSED_BY)) {
                index = i;
                break;
            }
        }
        assertTrue("Result must contain a line starting with CoreConstants.CAUSED_BY", index > 0);
        assertThat(lines.get(index),
                is(CoreConstants.CAUSED_BY + cause.getClass().getName() + ": root cause"));
    }

    @Test
    public void testConvertWithEmptyStackTrace() {
        Throwable t = new IllegalArgumentException("empty stack");
        t.setStackTrace(new StackTraceElement[0]); // clear the stack trace
        String[] result = ThrowableToStringArray.convert(t);

        // Only the first line should be present
        assertEquals(1, result.length);
        assertThat(result[0], is(t.getClass().getName() + ": empty stack"));
    }

    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowable() {
        ThrowableToStringArray.convert(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Edge‑case tests – common frames omission                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCommonFramesOmission() {
        // The wrapper and cause share the lower frames of the stack trace.
        Throwable t = generateChainedExceptionWithCommonFrames("wrapper error", "root cause");

        String[] result = ThrowableToStringArray.convert(t);
        List<String> lines = java.util.Arrays.asList(result);

        // Find the line that reports common frames omitted.
        String omissionLine = null;
        for (String line : lines) {
            if (line.startsWith("\t... ")) {
                omissionLine = line;
                break;
            }
        }

        assertNotNull("There should be a line indicating omitted common frames", omissionLine);
        // The omitted count must be > 0
        String numberPart = omissionLine.replaceAll("[^0-9]", "");
        int omitted = Integer.parseInt(numberPart);
        assertThat("Number of omitted frames should be greater than zero", omitted, greaterThan(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Additional sanity checks                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertMultipleCausesDepthThree() {
        // Build a 3‑level cause chain
        Throwable level3 = new IllegalStateException("level3");
        Throwable level2 = new IllegalArgumentException("level2", level3);
        Throwable level1 = new RuntimeException("level1", level2);

        String[] result = ThrowableToStringArray.convert(level1);
        List<String> lines = java.util.Arrays.asList(result);

        // Verify that each level appears with the correct prefix
        assertThat(lines, hasItem(level1.getClass().getName() + ": level1"));
        assertThat(lines, hasItem(CoreConstants.CAUSED_BY + level2.getClass().getName() + ": level2"));
        assertThat(lines, hasItem(CoreConstants.CAUSED_BY + level3.getClass().getName() + ": level3"));
    }
}
