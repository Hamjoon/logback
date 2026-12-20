package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /* ----------------------------------------------------------------------
     *  Public method extracted from ThrowableToStringArray
     * ---------------------------------------------------------------------- */
    // public static String[] convert(Throwable t)

    /**
     * Helper that creates a StackTraceElement with the given class, method and line.
     */
    private static StackTraceElement ste(String className, String methodName, int line) {
        return new StackTraceElement(className, methodName, "DummyFile.java", line);
    }

    /**
     * Helper that creates a Throwable with a supplied stack trace and optional message.
     */
    private static Throwable makeThrowable(String message, StackTraceElement[] trace) {
        Throwable t = new Throwable(message);
        t.setStackTrace(trace);
        return t;
    }

    /**
     * Helper that creates a Throwable with a cause, each having its own stack trace.
     */
    private static Throwable makeThrowableWithCause(String message,
                                                    StackTraceElement[] trace,
                                                    Throwable cause,
                                                    StackTraceElement[] causeTrace) {
        Throwable t = makeThrowable(message, trace);
        cause.setStackTrace(causeTrace);
        t.initCause(cause);
        return t;
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertSimpleException() {
        // Arrange – simple exception with a message and a known stack trace
        StackTraceElement[] trace = new StackTraceElement[] {
                ste("com.example.Foo", "doSomething", 10),
                ste("com.example.Bar", "run", 20)
        };
        Throwable t = makeThrowable("boom!", trace);

        // Act
        String[] result = ThrowableToStringArray.convert(t);

        // Assert – first line contains class name and message, subsequent lines are formatted stack trace
        assertEquals(3, result.length);
        assertEquals(t.getClass().getName() + ": boom!", result[0]);
        assertEquals("\tat " + trace[0].toString(), result[1]);
        assertEquals("\tat " + trace[1].toString(), result[2]);
    }

    @Test
    public void testConvertExceptionWithNullMessage() {
        // Arrange – exception whose getMessage() returns null
        StackTraceElement[] trace = new StackTraceElement[] {
                ste("com.example.NullMsg", "execute", 42)
        };
        Throwable t = makeThrowable(null, trace);

        // Act
        String[] result = ThrowableToStringArray.convert(t);

        // Assert – no trailing colon when message is null
        assertEquals(2, result.length);
        assertEquals(t.getClass().getName(), result[0]); // no ": null"
        assertEquals("\tat " + trace[0].toString(), result[1]);
    }

    /* ----------------------------------------------------------------------
     *  Cause handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertWithCause() {
        // Arrange – parent exception with a cause
        StackTraceElement[] parentTrace = new StackTraceElement[] {
                ste("com.example.Parent", "parentMethod", 100)
        };
        StackTraceElement[] causeTrace = new StackTraceElement[] {
                ste("com.example.Cause", "causeMethod", 200)
        };
        Throwable cause = makeThrowable("inner", causeTrace);
        Throwable parent = makeThrowableWithCause("outer", parentTrace, cause, causeTrace);

        // Act
        String[] result = ThrowableToStringArray.convert(parent);

        // Assert – first line for parent, then its stack, then caused‑by line, then cause stack
        assertEquals(5, result.length);
        // parent first line (no prefix)
        assertEquals(parent.getClass().getName() + ": outer", result[0]);
        // parent stack
        assertEquals("\tat " + parentTrace[0].toString(), result[1]);
        // caused‑by line (prefix from CoreConstants.CAUSED_BY)
        assertEquals(CoreConstants.CAUSED_BY + cause.getClass().getName() + ": inner", result[2]);
        // cause stack
        assertEquals("\tat " + causeTrace[0].toString(), result[3]);
    }

    /* ----------------------------------------------------------------------
     *  Common frames omission tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertWithCommonFramesOmitted() {
        // Arrange – parent and cause share the last two frames
        StackTraceElement shared1 = ste("com.shared", "sharedMethod1", 1);
        StackTraceElement shared2 = ste("com.shared", "sharedMethod2", 2);
        StackTraceElement[] parentTrace = new StackTraceElement[] {
                ste("com.example.Parent", "parentMethod", 10),
                shared1,
                shared2
        };
        StackTraceElement[] causeTrace = new StackTraceElement[] {
                ste("com.example.Cause", "causeMethod", 20),
                shared1,
                shared2
        };
        Throwable cause = makeThrowable("inner", causeTrace);
        Throwable parent = makeThrowableWithCause("outer", parentTrace, cause, causeTrace);

        // Act
        String[] result = ThrowableToStringArray.convert(parent);

        // Assert – expect the omission line with count = 2
        // Expected lines:
        // 0 parent first line
        // 1 parent stack (only the non‑shared frame)
        // 2 ... 2 common frames omitted
        // 3 caused‑by line
        // 4 cause stack (only the non‑shared frame)
        assertEquals(5, result.length);
        assertEquals(parent.getClass().getName() + ": outer", result[0]);
        assertEquals("\tat " + parentTrace[0].toString(), result[1]);
        assertEquals("\t... 2 common frames omitted", result[2]);
        assertEquals(CoreConstants.CAUSED_BY + cause.getClass().getName() + ": inner", result[3]);
        assertEquals("\tat " + causeTrace[0].toString(), result[4]);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowableThrowsNPE() {
        // Act – passing null should result in NPE (t.getStackTrace() is invoked)
        ThrowableToStringArray.convert(null);
    }

    @Test
    public void testConvertExceptionWithEmptyStackTrace() {
        // Arrange – Throwable with an explicitly empty stack trace
        Throwable t = new Throwable("empty");
        t.setStackTrace(new StackTraceElement[0]);

        // Act
        String[] result = ThrowableToStringArray.convert(t);

        // Assert – only the first line should be present, no stack frames, no omission line
        assertEquals(1, result.length);
        assertEquals(t.getClass().getName() + ": empty", result[0]);
    }

    @Test
    public void testFindNumberOfCommonFramesWhenNoParent() throws Exception {
        // This indirectly tests the private findNumberOfCommonFrames via convert:
        // When there is no parent (first exception) the method must return 0,
        // which means no omission line appears.
        StackTraceElement[] trace = new StackTraceElement[] {
                ste("A", "m1", 1)
        };
        Throwable t = makeThrowable("msg", trace);
        String[] result = ThrowableToStringArray.convert(t);
        // No "... X common frames omitted" line should exist
        for (String line : result) {
            assertFalse(line.contains("common frames omitted"));
        }
    }
}
