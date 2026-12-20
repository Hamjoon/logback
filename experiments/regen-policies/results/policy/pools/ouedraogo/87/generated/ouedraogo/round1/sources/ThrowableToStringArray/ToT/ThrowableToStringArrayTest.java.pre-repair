package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /* ----------------------------------------------------------------------
     * Helper methods to create deterministic Throwables with controllable stack traces
     * ---------------------------------------------------------------------- */

    /**
     * Creates a Throwable of the given type with the supplied message and stack trace.
     */
    private static Throwable createThrowable(Class<? extends Throwable> type,
                                             String message,
                                             StackTraceElement[] stack) {
        try {
            Throwable t = type.getConstructor(String.class).newInstance(message);
            t.setStackTrace(stack);
            return t;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a simple stack trace of the requested length. Elements are unique
     * (different class/method) so that common‑frame detection can be exercised.
     */
    private static StackTraceElement[] simpleStack(int depth, String baseClass) {
        StackTraceElement[] ste = new StackTraceElement[depth];
        for (int i = 0; i < depth; i++) {
            ste[i] = new StackTraceElement(
                    baseClass + i,               // class name
                    "method" + i,                // method name
                    "File" + i + ".java",        // file name
                    10 + i);                     // line number
        }
        return ste;
    }

    /* ----------------------------------------------------------------------
     * Tests for private static int findNumberOfCommonFrames(StackTraceElement[], StackTraceElement[])
     * ---------------------------------------------------------------------- */

    @Test
    public void testFindNumberOfCommonFrames_NoParent() {
        StackTraceElement[] child = simpleStack(3, "Child");
        int common = invokeFindNumberOfCommonFrames(child, null);
        assertEquals(0, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_FullOverlap() {
        StackTraceElement[] parent = simpleStack(4, "Base");
        StackTraceElement[] child = simpleStack(4, "Base"); // identical
        int common = invokeFindNumberOfCommonFrames(child, parent);
        assertEquals(parent.length, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_PartialOverlap() {
        StackTraceElement[] parent = new StackTraceElement[] {
                new StackTraceElement("A", "m1", "A.java", 1),
                new StackTraceElement("B", "m2", "B.java", 2),
                new StackTraceElement("C", "m3", "C.java", 3)
        };
        StackTraceElement[] child = new StackTraceElement[] {
                new StackTraceElement("X", "mx", "X.java", 10),
                new StackTraceElement("Y", "my", "Y.java", 20),
                new StackTraceElement("C", "m3", "C.java", 3) // only last frame matches
        };
        int common = invokeFindNumberOfCommonFrames(child, parent);
        assertEquals(1, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_NoOverlap() {
        StackTraceElement[] parent = simpleStack(2, "Parent");
        StackTraceElement[] child = simpleStack(2, "Child");
        int common = invokeFindNumberOfCommonFrames(child, parent);
        assertEquals(0, common);
    }

    /**
     * Utility to call the private static method findNumberOfCommonFrames via reflection.
     */
    private static int invokeFindNumberOfCommonFrames(StackTraceElement[] ste,
                                                      StackTraceElement[] parent) {
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("findNumberOfCommonFrames", StackTraceElement[].class,
                            StackTraceElement[].class);
            m.setAccessible(true);
            return (int) m.invoke(null, ste, parent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for private static String formatFirstLine(Throwable, StackTraceElement[])
     * ---------------------------------------------------------------------- */

    @Test
    public void testFormatFirstLine_NoParent() {
        Throwable t = new IllegalArgumentException("bad argument");
        String result = invokeFormatFirstLine(t, null);
        assertThat(result, startsWith(IllegalArgumentException.class.getName()));
        assertThat(result, containsString(": bad argument"));
        assertThat(result, not(startsWith(CoreConstants.CAUSED_BY)));
    }

    @Test
    public void testFormatFirstLine_WithParent() {
        Throwable cause = new NullPointerException("null");
        Throwable t = new RuntimeException("wrapper", cause);
        // we only need a dummy parent stack trace to trigger the prefix
        StackTraceElement[] dummyParent = simpleStack(1, "Dummy");
        String result = invokeFormatFirstLine(t, dummyParent);
        assertThat(result, startsWith(CoreConstants.CAUSED_BY));
        assertThat(result, containsString(RuntimeException.class.getName()));
        assertThat(result, containsString(": wrapper"));
    }

    /**
     * Utility to call the private static method formatFirstLine via reflection.
     */
    private static String invokeFormatFirstLine(Throwable t, StackTraceElement[] parent) {
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("formatFirstLine", Throwable.class,
                            StackTraceElement[].class);
            m.setAccessible(true);
            return (String) m.invoke(null, t, parent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for public static String[] convert(Throwable)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert_SingleThrowable_NoCause() {
        StackTraceElement[] stack = simpleStack(3, "Single");
        Throwable t = createThrowable(IllegalStateException.class, "single failure", stack);

        String[] lines = ThrowableToStringArray.convert(t);

        // first line: class name + message, no CAUSED_BY prefix
        assertThat(lines[0], is(IllegalStateException.class.getName() + ": single failure"));

        // next three lines are the stack frames prefixed with "\tat "
        assertThat(lines.length, is(4));
        for (int i = 0; i < stack.length; i++) {
            assertThat(lines[i + 1], is("\tat " + stack[i].toString()));
        }
    }

    @Test
    public void testConvert_WithCauseAndCommonFrames() {
        // Parent (cause) stack – 5 frames
        StackTraceElement[] causeStack = new StackTraceElement[] {
                new StackTraceElement("A", "a", "A.java", 1),
                new StackTraceElement("B", "b", "B.java", 2),
                new StackTraceElement("C", "c", "C.java", 3),
                new StackTraceElement("D", "d", "D.java", 4),
                new StackTraceElement("E", "e", "E.java", 5)
        };
        Throwable cause = createThrowable(IllegalArgumentException.class, "root cause", causeStack);

        // Child (outer) stack – shares last 2 frames (D, E) with the cause
        StackTraceElement[] childStack = new StackTraceElement[] {
                new StackTraceElement("X", "x", "X.java", 10),
                new StackTraceElement("Y", "y", "Y.java", 20),
                new StackTraceElement("Z", "z", "Z.java", 30),
                new StackTraceElement("D", "d", "D.java", 4),
                new StackTraceElement("E", "e", "E.java", 5)
        };
        Throwable child = createThrowable(RuntimeException.class, "outer wrapper", childStack);
        // attach cause
        child.initCause(cause);

        String[] lines = ThrowableToStringArray.convert(child);

        /*
         * Expected layout (illustrated):
         * 0: RuntimeException: outer wrapper
         * 1-3: three unique frames of child (X, Y, Z)
         * 4: "\t... 2 common frames omitted"
         * 5: "Caused by" line for the cause (prefix from CoreConstants.CAUSED_BY)
         * 6-10: all frames of the cause (no omission because parent is null for this level)
         */
        int idx = 0;
        assertThat(lines[idx++], is(RuntimeException.class.getName() + ": outer wrapper"));
        assertThat(lines[idx++], is("\tat " + childStack[0].toString()));
        assertThat(lines[idx++], is("\tat " + childStack[1].toString()));
        assertThat(lines[idx++], is("\tat " + childStack[2].toString()));
        assertThat(lines[idx++], is("\t... 2 common frames omitted"));
        // caused‑by line
        assertThat(lines[idx++], is(CoreConstants.CAUSED_BY + IllegalArgumentException.class.getName()
                + ": root cause"));
        // all five frames of the cause
        for (StackTraceElement ste : causeStack) {
            assertThat(lines[idx++], is("\tat " + ste.toString()));
        }
        // ensure we consumed exactly all elements
        assertEquals(idx, lines.length);
    }

    @Test
    public void testConvert_EmptyStackTraceAndNullMessage() {
        // Throwable with empty stack trace and null message
        Throwable t = new Exception();
        t.setStackTrace(new StackTraceElement[0]); // explicitly empty
        String[] lines = ThrowableToStringArray.convert(t);

        // Only the first line should appear (class name, no ":")
        assertThat(lines.length, is(1));
        assertThat(lines[0], is(Exception.class.getName()));
    }

    /* ----------------------------------------------------------------------
     * Additional sanity test for extract recursion depth (deep cause chain)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert_DeepCauseChain() {
        // Build a chain: E3 -> E2 -> E1
        Throwable e1 = createThrowable(IllegalArgumentException.class, "level1",
                simpleStack(2, "L1"));
        Throwable e2 = createThrowable(IllegalStateException.class, "level2",
                simpleStack(2, "L2"));
        e2.initCause(e1);
        Throwable e3 = createThrowable(RuntimeException.class, "level3",
                simpleStack(2, "L3"));
        e3.initCause(e2);

        String[] lines = ThrowableToStringArray.convert(e3);

        // Verify the sequence of "Caused by" prefixes appears 2 times (for e2 and e1)
        List<String> causedByLines = new ArrayList<>();
        for (String line : lines) {
            if (line.startsWith(CoreConstants.CAUSED_BY)) {
                causedByLines.add(line);
            }
        }
        assertThat(causedByLines, hasSize(2));
        assertThat(causedByLines.get(0), startsWith(CoreConstants.CAUSED_BY + IllegalStateException.class.getName()));
        assertThat(causedByLines.get(1), startsWith(CoreConstants.CAUSED_BY + IllegalArgumentException.class.getName()));
    }
}
