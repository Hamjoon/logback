package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /**
     * Helper to create a Throwable with the given message and stack trace.
     */
    private static Throwable makeThrowable(String message, StackTraceElement[] stack) {
        Throwable t = new Exception(message);
        t.setStackTrace(stack);
        return t;
    }

    /**
     * Helper to create a simple StackTraceElement.
     */
    private static StackTraceElement ste(String className, String methodName, String fileName, int line) {
        return new StackTraceElement(className, methodName, fileName, line);
    }

    @Test
    public void convert_simpleThrowable_withoutMessage() {
        // throwable with no message and a single stack frame
        Throwable t = makeThrowable(null, new StackTraceElement[]{
                ste("com.example.Foo", "doIt", "Foo.java", 10)
        });

        String[] result = ThrowableToStringArray.convert(t);

        assertEquals(2, result.length);
        // first line: class name only (no ":")
        assertEquals("java.lang.Exception", result[0]);
        // second line: stack trace line prefixed with a tab and "at"
        assertEquals("\tat com.example.Foo.doIt(Foo.java:10)", result[1]);
    }

    @Test
    public void convert_simpleThrowable_withMessage() {
        // throwable with a message and two stack frames
        Throwable t = makeThrowable("boom!", new StackTraceElement[]{
                ste("org.sample.Bar", "run", "Bar.java", 20),
                ste("org.sample.Bar", "main", "Bar.java", 30)
        });

        String[] result = ThrowableToStringArray.convert(t);

        assertEquals(3, result.length);
        assertEquals("java.lang.Exception: boom!", result[0]);
        assertEquals("\tat org.sample.Bar.run(Bar.java:20)", result[1]);
        assertEquals("\tat org.sample.Bar.main(Bar.java:30)", result[2]);
    }

    @Test
    public void convert_withCause_andCommonFrames() {
        // cause stack: A, B, C
        Throwable cause = makeThrowable("cause message", new StackTraceElement[]{
                ste("pkg.CauseClass", "mA", "CauseClass.java", 100),
                ste("pkg.CauseClass", "mB", "CauseClass.java", 110),
                ste("pkg.Shared", "sharedMethod", "Shared.java", 120)
        });

        // parent stack: X, Y, sharedMethod (common with cause)
        Throwable parent = makeThrowable("parent message", new StackTraceElement[]{
                ste("pkg.ParentClass", "mX", "ParentClass.java", 200),
                ste("pkg.ParentClass", "mY", "ParentClass.java", 210),
                ste("pkg.Shared", "sharedMethod", "Shared.java", 120)
        });

        // link the cause
        parent.initCause(cause);

        String[] result = ThrowableToStringArray.convert(parent);

        // Expected layout:
        // 0  parent first line (no prefix)
        // 1-3 parent stack frames (all printed because no parentSTE)
        // 4  cause first line prefixed with CoreConstants.CAUSED_BY
        // 5-6 cause frames that are NOT common (A, B)
        // 7  omitted line for the 1 common frame
        assertEquals(8, result.length);

        // parent first line
        assertEquals("java.lang.Exception: parent message", result[0]);

        // parent stack frames
        assertEquals("\tat pkg.ParentClass.mX(ParentClass.java:200)", result[1]);
        assertEquals("\tat pkg.ParentClass.mY(ParentClass.java:210)", result[2]);
        assertEquals("\tat pkg.Shared.sharedMethod(Shared.java:120)", result[3]);

        // cause first line – must start with the CAUSE_BY constant
        assertTrue(result[4].startsWith(CoreConstants.CAUSED_BY));
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.Exception: cause message", result[4]);

        // cause unique frames
        assertEquals("\tat pkg.CauseClass.mA(CauseClass.java:100)", result[5]);
        assertEquals("\tat pkg.CauseClass.mB(CauseClass.java:110)", result[6]);

        // omitted common frames line
        assertEquals("\t... 1 common frames omitted", result[7]);
    }

    @Test
    public void convert_withCause_andNoCommonFrames() {
        // cause stack: A, B
        Throwable cause = makeThrowable("inner", new StackTraceElement[]{
                ste("c1", "m1", "c1.java", 1),
                ste("c1", "m2", "c1.java", 2)
        });

        // parent stack: X, Y (no overlap)
        Throwable parent = makeThrowable("outer", new StackTraceElement[]{
                ste("p1", "m1", "p1.java", 10),
                ste("p1", "m2", "p1.java", 20)
        });
        parent.initCause(cause);

        String[] result = ThrowableToStringArray.convert(parent);

        // layout:
        // 0 parent line
        // 1-2 parent frames
        // 3 cause line (prefixed)
        // 4-5 cause frames
        // no omitted line
        assertEquals(6, result.length);
        assertEquals("java.lang.Exception: outer", result[0]);
        assertEquals("\tat p1.m1(p1.java:10)", result[1]);
        assertEquals("\tat p1.m2(p1.java:20)", result[2]);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.Exception: inner", result[3]);
        assertEquals("\tat c1.m1(c1.java:1)", result[4]);
        assertEquals("\tat c1.m2(c1.java:2)", result[5]);
    }

    @Test(expected = NullPointerException.class)
    public void convert_nullArgumentThrowsNPE() {
        ThrowableToStringArray.convert(null);
    }
}
