package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link ThrowableToStringArray}.
 *
 * The suite covers:
 * <ul>
 *   <li>normal usage of {@code convert(Throwable)}</li>
 *   <li>exception chains (cause), including “caused by” prefix</li>
 *   <li>common‑frame detection and the “… N common frames omitted” line</li>
 *   <li>edge cases such as {@code null} messages and {@code null} input</li>
 *   <li>direct tests of the private helper methods via reflection</li>
 * </ul>
 */
public class ThrowableToStringArrayTest {

    /* --------------------------------------------------------------------- */
    /* Helper utilities                                                     */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a {@link StackTraceElement} array that mimics a real stack trace.
     *
     * @param classNames   fully‑qualified class names for each frame
     * @param methodNames  method names for each frame
     * @return an array of {@link StackTraceElement}
     */
    private static StackTraceElement[] makeStack(String[] classNames, String[] methodNames) {
        StackTraceElement[] ste = new StackTraceElement[classNames.length];
        for (int i = 0; i < classNames.length; i++) {
            ste[i] = new StackTraceElement(classNames[i], methodNames[i], classNames[i] + ".java", i + 10);
        }
        return ste;
    }

    /**
     * Invokes a private static method of {@link ThrowableToStringArray} using reflection.
     *
     * @param methodName  name of the private method
     * @param paramTypes  parameter types
     * @param args        arguments
     * @return the result of the invocation
     */
    private static Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public API – convert(Throwable)                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void convert_singleException_withoutMessage() {
        // Exception with a null message (default constructor)
        Exception ex = new Exception();
        ex.setStackTrace(makeStack(
                new String[]{"a.b.C1", "a.b.C2"},
                new String[]{"m1", "m2"}));

        String[] result = ThrowableToStringArray.convert(ex);

        // Expected first line: fully‑qualified class name only (no prefix, no colon)
        assertEquals(3, result.length);
        assertEquals(Exception.class.getName(), result[0]);

        // Stack trace lines
        assertEquals("\tat a.b.C1.m1(a.b.C1.java:10)", result[1]);
        assertEquals("\tat a.b.C2.m2(a.b.C2.java:11)", result[2]);
    }

    @Test
    public void convert_singleException_withMessage() {
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        iae.setStackTrace(makeStack(
                new String[]{"x.Y", "x.Z"},
                new String[]{"foo", "bar"}));

        String[] out = ThrowableToStringArray.convert(iae);

        assertEquals(3, out.length);
        // first line contains class name + ": " + message
        assertEquals(IllegalArgumentException.class.getName() + ": bad argument", out[0]);
        assertEquals("\tat x.Y.foo(x.Y.java:10)", out[1]);
        assertEquals("\tat x.Z.bar(x.Z.java:11)", out[2]);
    }

    @Test
    public void convert_exceptionWithCause() {
        // cause
        NullPointerException npe = new NullPointerException("null!");
        npe.setStackTrace(makeStack(
                new String[]{"c.D", "c.E"},
                new String[]{"c1", "c2"}));

        // top level exception
        RuntimeException re = new RuntimeException("oops", npe);
        re.setStackTrace(makeStack(
                new String[]{"a.B", "a.C"},
                new String[]{"b1", "b2"}));

        String[] out = ThrowableToStringArray.convert(re);

        // Expected layout:
        // 0: RuntimeException line (no prefix)
        // 1-2: its stack frames
        // 3: "Caused by" line for the cause (prefix from CoreConstants.CAUSED_BY)
        // 4-5: cause stack frames
        assertEquals(6, out.length);
        assertEquals(RuntimeException.class.getName() + ": oops", out[0]);
        assertEquals("\tat a.B.b1(a.B.java:10)", out[1]);
        assertEquals("\tat a.C.b2(a.C.java:11)", out[2]);

        String expectedCauseFirst = CoreConstants.CAUSED_BY + NullPointerException.class.getName() + ": null!";
        assertEquals(expectedCauseFirst, out[3]);

        assertEquals("\tat c.D.c1(c.D.java:10)", out[4]);
        assertEquals("\tat c.E.c2(c.E.java:11)", out[5]);
    }

    @Test
    public void convert_commonFramesAreOmitted() {
        // Shared tail frames (common frames)
        StackTraceElement[] shared = makeStack(
                new String[]{"shared.One", "shared.Two"},
                new String[]{"s1", "s2"});

        // cause with its own frames + shared
        Exception cause = new Exception("inner");
        List<StackTraceElement> causeFrames = new ArrayList<>();
        causeFrames.addAll(java.util.Arrays.asList(makeStack(
                new String[]{"c.A", "c.B"},
                new String[]{"a1", "b1"})));
        causeFrames.addAll(java.util.Arrays.asList(shared));
        cause.setStackTrace(causeFrames.toArray(new StackTraceElement[0]));

        // top exception with its own frames + same shared tail
        Exception top = new Exception("outer", cause);
        List<StackTraceElement> topFrames = new ArrayList<>();
        topFrames.addAll(java.util.Arrays.asList(makeStack(
                new String[]{"t.X", "t.Y"},
                new String[]{"x1", "y1"})));
        topFrames.addAll(java.util.Arrays.asList(shared));
        top.setStackTrace(topFrames.toArray(new StackTraceElement[0]));

        String[] out = ThrowableToStringArray.convert(top);

        // Verify that "... 2 common frames omitted" appears after top's unique frames
        // and that the cause's unique frames are printed without duplication.
        assertThat(out, hasItemInArray("\t... 2 common frames omitted"));
        // The common frames themselves should NOT be present in the output.
        assertThat(out, not(hasItemInArray("\tat shared.One.s1(shared.One.java:10)")));
        assertThat(out, not(hasItemInArray("\tat shared.Two.s2(shared.Two.java:11)")));

        // Verify ordering:
        // 0 – top first line
        // 1-2 – top unique frames
        // 3 – omitted line
        // 4 – cause first line (with prefix)
        // 5-6 – cause unique frames
        assertEquals(7, out.length);
        assertEquals(Exception.class.getName() + ": outer", out[0]);
        assertEquals("\tat t.X.x1(t.X.java:10)", out[1]);
        assertEquals("\tat t.Y.y1(t.Y.java:11)", out[2]);
        assertEquals("\t... 2 common frames omitted", out[3]);
        assertEquals(CoreConstants.CAUSED_BY + Exception.class.getName() + ": inner", out[4]);
        assertEquals("\tat c.A.a1(c.A.java:10)", out[5]);
        assertEquals("\tat c.B.b1(c.B.java:11)", out[6]);
    }

    @Test(expected = NullPointerException.class)
    public void convert_nullThrowable_throwsNPE() {
        ThrowableToStringArray.convert(null);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Private helpers – exercised via reflection                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void formatFirstLine_withoutParent() throws Exception {
        Exception ex = new Exception("msg");
        String result = (String) invokePrivate(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex, null);
        assertEquals(Exception.class.getName() + ": msg", result);
    }

    @Test
    public void formatFirstLine_withParentAddsCausedByPrefix() throws Exception {
        Exception ex = new Exception("msg");
        StackTraceElement[] parent = new StackTraceElement[0];
        String result = (String) invokePrivate(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex, parent);
        assertEquals(CoreConstants.CAUSED_BY + Exception.class.getName() + ": msg", result);
    }

    @Test
    public void formatFirstLine_nullMessageOmitsColon() throws Exception {
        Exception ex = new Exception(); // message == null
        String result = (String) invokePrivate(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex, null);
        assertEquals(Exception.class.getName(), result);
    }

    @Test
    public void findNumberOfCommonFrames_parentIsNull_returnsZero() throws Exception {
        StackTraceElement[] ste = makeStack(
                new String[]{"a.A"},
                new String[]{"m"});
        int count = (int) invokePrivate(
                "findNumberOfCommonFrames",
                new Class[]{StackTraceElement[].class, StackTraceElement[].class},
                ste, null);
        assertEquals(0, count);
    }

    @Test
    public void findNumberOfCommonFrames_detectsCommonTail() throws Exception {
        StackTraceElement[] parent = makeStack(
                new String[]{"p.A", "p.B", "p.C"},
                new String[]{"m1", "m2", "m3"});
        StackTraceElement[] child = makeStack(
                new String[]{"c.X", "c.Y", "p.B", "p.C"},
                new String[]{"mx", "my", "m2", "m3"});
        int count = (int) invokePrivate(
                "findNumberOfCommonFrames",
                new Class[]{StackTraceElement[].class, StackTraceElement[].class},
                child, parent);
        assertEquals(2, count); // p.B and p.C are common at the tail
    }

    @Test
    public void findNumberOfCommonFrames_noCommonFrames() throws Exception {
        StackTraceElement[] parent = makeStack(
                new String[]{"p.A"},
                new String[]{"m1"});
        StackTraceElement[] child = makeStack(
                new String[]{"c.B"},
                new String[]{"m2"});
        int count = (int) invokePrivate(
                "findNumberOfCommonFrames",
                new Class[]{StackTraceElement[].class, StackTraceElement[].class},
                child, parent);
        assertEquals(0, count);
    }
}
