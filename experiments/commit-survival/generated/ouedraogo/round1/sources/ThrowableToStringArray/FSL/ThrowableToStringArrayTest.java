package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /**
     * Helper to create a Throwable with a given message and a deterministic stack trace.
     */
    private static Throwable createThrowable(Class<? extends Throwable> type, String message, StackTraceElement[] stack) {
        try {
            Throwable t = type.getConstructor(String.class).newInstance(message);
            t.setStackTrace(stack);
            return t;
        } catch (Exception e) {
            // Should never happen for the used types
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testConvertSimpleExceptionNoCause() {
        StackTraceElement[] stack = new StackTraceElement[] {
                new StackTraceElement("com.example.Foo", "doSomething", "Foo.java", 10),
                new StackTraceElement("com.example.Bar", "run", "Bar.java", 20)
        };
        Throwable t = createThrowable(Exception.class, "simple message", stack);

        String[] result = ThrowableToStringArray.convert(t);

        // Expected: first line + two stack frames
        assertEquals(3, result.length);
        assertEquals("java.lang.Exception: simple message", result[0]);
        assertEquals("\tat com.example.Foo.doSomething(Foo.java:10)", result[1]);
        assertEquals("\tat com.example.Bar.run(Bar.java:20)", result[2]);
    }

    @Test
    public void testConvertExceptionWithoutMessage() {
        StackTraceElement[] stack = new StackTraceElement[] {
                new StackTraceElement("org.sample.TestClass", "testMethod", "TestClass.java", 42)
        };
        // RuntimeException has a constructor with (String) but we pass null to get a null message
        Throwable t = createThrowable(RuntimeException.class, null, stack);

        String[] result = ThrowableToStringArray.convert(t);

        // Expected: first line without ":"
        assertEquals(2, result.length);
        assertEquals("java.lang.RuntimeException", result[0]);
        assertEquals("\tat org.sample.TestClass.testMethod(TestClass.java:42)", result[1]);
    }

    @Test
    public void testConvertWithCauseNoCommonFrames() {
        StackTraceElement[] causeStack = new StackTraceElement[] {
                new StackTraceElement("cause.pkg.CauseClass", "causeMethod", "CauseClass.java", 30),
                new StackTraceElement("cause.pkg.Helper", "help", "Helper.java", 31)
        };
        Throwable cause = createThrowable(IllegalArgumentException.class, "inner cause", causeStack);

        StackTraceElement[] topStack = new StackTraceElement[] {
                new StackTraceElement("top.pkg.TopClass", "topMethod", "TopClass.java", 10),
                new StackTraceElement("top.pkg.Util", "utilMethod", "Util.java", 11)
        };
        Exception top = new Exception("top level", cause);
        top.setStackTrace(topStack);

        String[] result = ThrowableToStringArray.convert(top);

        // Expected order:
        // 0: top first line
        // 1-2: top frames
        // 3: caused by line
        // 4-5: cause frames
        assertEquals(6, result.length);
        assertEquals("java.lang.Exception: top level", result[0]);
        assertEquals("\tat top.pkg.TopClass.topMethod(TopClass.java:10)", result[1]);
        assertEquals("\tat top.pkg.Util.utilMethod(Util.java:11)", result[2]);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.IllegalArgumentException: inner cause", result[3]);
        assertEquals("\tat cause.pkg.CauseClass.causeMethod(CauseClass.java:30)", result[4]);
        assertEquals("\tat cause.pkg.Helper.help(Helper.java:31)", result[5]);
    }

    @Test
    public void testConvertWithCauseAndCommonFrames() {
        // Common frame that will appear at the end of both stack traces
        StackTraceElement common = new StackTraceElement("common.pkg.CommonClass", "commonMethod", "CommonClass.java", 99);

        // Unique frames for the cause
        StackTraceElement[] causeStack = new StackTraceElement[] {
                new StackTraceElement("cause.pkg.CauseClass", "causeMethod", "CauseClass.java", 30),
                common
        };
        Throwable cause = createThrowable(IllegalStateException.class, "cause msg", causeStack);

        // Unique frames for the top-level exception
        StackTraceElement[] topStack = new StackTraceElement[] {
                new StackTraceElement("top.pkg.TopClass", "topMethod", "TopClass.java", 10),
                common
        };
        Exception top = new Exception("top msg", cause);
        top.setStackTrace(topStack);

        String[] result = ThrowableToStringArray.convert(top);

        // Expected:
        // 0: top first line
        // 1-2: top frames (including common)
        // 3: caused by line
        // 4: cause unique frame
        // 5: "... 1 common frames omitted"
        assertEquals(6, result.length);
        assertEquals("java.lang.Exception: top msg", result[0]);
        assertEquals("\tat top.pkg.TopClass.topMethod(TopClass.java:10)", result[1]);
        assertEquals("\tat common.pkg.CommonClass.commonMethod(CommonClass.java:99)", result[2]);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.IllegalStateException: cause msg", result[3]);
        assertEquals("\tat cause.pkg.CauseClass.causeMethod(CauseClass.java:30)", result[4]);
        assertEquals("\t... 1 common frames omitted", result[5]);
    }

    @Test
    public void testConvertWithCauseAllFramesCommon() {
        // Identical stack trace for both throwable and its cause
        StackTraceElement[] identicalStack = new StackTraceElement[] {
                new StackTraceElement("shared.pkg.SharedClass", "sharedMethod", "SharedClass.java", 1),
                new StackTraceElement("shared.pkg.SharedClass", "anotherMethod", "SharedClass.java", 2)
        };
        Throwable cause = createThrowable(RuntimeException.class, "cause all common", identicalStack);
        Exception top = new Exception("top all common", cause);
        top.setStackTrace(identicalStack);

        String[] result = ThrowableToStringArray.convert(top);

        // Expected:
        // top first line
        // both frames of top
        // caused by line
        // "... 2 common frames omitted" (no unique frames from cause)
        assertEquals(5, result.length);
        assertEquals("java.lang.Exception: top all common", result[0]);
        assertEquals("\tat shared.pkg.SharedClass.sharedMethod(SharedClass.java:1)", result[1]);
        assertEquals("\tat shared.pkg.SharedClass.anotherMethod(SharedClass.java:2)", result[2]);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.RuntimeException: cause all common", result[3]);
        assertEquals("\t... 2 common frames omitted", result[4]);
    }

    @Test
    public void testConvertWithEmptyStackTrace() {
        // Throwable with empty stack trace
        Throwable empty = new Exception("empty");
        empty.setStackTrace(new StackTraceElement[0]);

        String[] result = ThrowableToStringArray.convert(empty);

        // Only the first line should be present
        assertEquals(1, result.length);
        assertEquals("java.lang.Exception: empty", result[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowable() {
        // The implementation does not guard against null, so a NPE is expected
        ThrowableToStringArray.convert(null);
    }
}
