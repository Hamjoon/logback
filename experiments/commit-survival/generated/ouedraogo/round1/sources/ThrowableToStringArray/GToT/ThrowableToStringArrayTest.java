package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /*** 1. Public method extraction ***/
    // The class under test has a single public method:
    //   public static String[] convert(Throwable t)

    /*** 2. Basic functionality test ***/
    @Test
    public void testConvertSimpleThrowable() {
        // a throwable with a message and a non‑empty stack trace
        Exception ex = new Exception("simple error");
        // ensure we have at least one stack frame
        ex.fillInStackTrace();

        String[] result = ThrowableToStringArray.convert(ex);

        // first line: fully qualified class name + ": " + message
        assertThat(result[0], startsWith(Exception.class.getName()));
        assertThat(result[0], containsString(": simple error"));

        // subsequent lines start with a tab and "at "
        assertThat(result[1], startsWith("\tat "));
        // there should be at least one stack‑frame line besides the first line
        assertTrue(result.length >= 2);
    }

    /*** 3. Null message handling ***/
    @Test
    public void testConvertThrowableWithNullMessage() {
        NullPointerException npe = new NullPointerException(); // message is null
        npe.fillInStackTrace();

        String[] result = ThrowableToStringArray.convert(npe);

        // first line must NOT contain a colon when message is null
        assertThat(result[0], not(containsString(":")));
        assertThat(result[0], is(NullPointerException.class.getName()));
    }

    /*** 4. Null throwable argument – expect NPE ***/
    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowable() {
        ThrowableToStringArray.convert(null);
    }

    /*** 5. Empty stack trace ***/
    @Test
    public void testConvertThrowableWithEmptyStackTrace() {
        Exception empty = new Exception("empty");
        empty.setStackTrace(new StackTraceElement[0]); // explicitly empty

        String[] result = ThrowableToStringArray.convert(empty);

        // Only the first line should be present (no stack‑frame lines, no common‑frame line)
        assertEquals(1, result.length);
        assertThat(result[0], containsString("empty"));
    }

    /*** 6. Cause chain – verify “Caused by” prefix ***/
    @Test
    public void testConvertWithCauseChain() {
        IllegalArgumentException cause = new IllegalArgumentException("root cause");
        cause.fillInStackTrace();

        RuntimeException wrapper = new RuntimeException("wrapper", cause);
        wrapper.fillInStackTrace();

        String[] result = ThrowableToStringArray.convert(wrapper);

        // first line – wrapper (no prefix)
        assertThat(result[0], startsWith(RuntimeException.class.getName()));
        assertThat(result[0], containsString(": wrapper"));

        // locate the line that starts the cause
        int causeIdx = -1;
        for (int i = 0; i < result.length; i++) {
            if (result[i].startsWith(CoreConstants.CAUSED_BY)) {
                causeIdx = i;
                break;
            }
        }
        assertTrue("Cause line with CAUSED_BY prefix not found", causeIdx > 0);
        assertThat(result[causeIdx],
                startsWith(CoreConstants.CAUSED_BY + IllegalArgumentException.class.getName()));
        assertThat(result[causeIdx], containsString(": root cause"));
    }

    /*** 7. Common frames detection – “… N common frames omitted” ***/
    @Test
    public void testConvertWithCommonFramesBetweenCauseAndParent() {
        // Shared frames (the last two elements)
        StackTraceElement shared1 = new StackTraceElement("shared.ClassA", "methodA", "ClassA.java", 10);
        StackTraceElement shared2 = new StackTraceElement("shared.ClassB", "methodB", "ClassB.java", 20);

        // Cause has only the shared frames
        RuntimeException cause = new RuntimeException("cause");
        cause.setStackTrace(new StackTraceElement[] { shared1, shared2 });

        // Parent has an extra unique frame at the top, then the shared frames
        RuntimeException parent = new RuntimeException("parent", cause);
        StackTraceElement unique = new StackTraceElement("unique.ClassC", "methodC", "ClassC.java", 30);
        parent.setStackTrace(new StackTraceElement[] { unique, shared1, shared2 });

        String[] result = ThrowableToStringArray.convert(parent);

        // Verify that the common‑frames line appears and reports “2 common frames omitted”
        boolean foundCommon = false;
        for (String line : result) {
            if (line.startsWith("\t... ")) {
                assertThat(line, containsString("2 common frames omitted"));
                foundCommon = true;
                break;
            }
        }
        assertTrue("Common‑frames omission line not found", foundCommon);
    }

    /*** 8. Deep cause chain – multiple levels ***/
    @Test
    public void testConvertDeepCauseChain() {
        Exception level3 = new Exception("level3");
        level3.fillInStackTrace();

        IllegalStateException level2 = new IllegalStateException("level2", level3);
        level2.fillInStackTrace();

        RuntimeException level1 = new RuntimeException("level1", level2);
        level1.fillInStackTrace();

        String[] result = ThrowableToStringArray.convert(level1);

        // Expect three “Caused by” sections (for level2 and level3)
        int causedByCount = 0;
        for (String line : result) {
            if (line.startsWith(CoreConstants.CAUSED_BY)) {
                causedByCount++;
            }
        }
        assertEquals("There should be two caused‑by lines (level2 and level3)", 2, causedByCount);
    }

    /*** 9. Verify that stack‑frame lines are correctly prefixed ***/
    @Test
    public void testStackTraceLinePrefix() {
        Exception ex = new Exception("test");
        ex.fillInStackTrace();

        String[] result = ThrowableToStringArray.convert(ex);

        // All lines after the first must start with a tab followed by "at "
        for (int i = 1; i < result.length; i++) {
            // skip possible “… N common frames omitted” line which also starts with a tab
            if (result[i].startsWith("\t...")) {
                continue;
            }
            assertThat("Stack trace line not correctly prefixed", result[i], startsWith("\tat "));
        }
    }
}
