package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /**
     * Helper that creates a Throwable with a specific message and stack trace.
     */
    private static Throwable createThrowable(String message, StackTraceElement[] stack) {
        Throwable t = new RuntimeException(message);
        t.setStackTrace(stack);
        return t;
    }

    /**
     * Builds a simple stack trace with the given class names.
     */
    private static StackTraceElement[] buildStack(String... signatures) {
        StackTraceElement[] ste = new StackTraceElement[signatures.length];
        for (int i = 0; i < signatures.length; i++) {
            // signature format: "ClassName.methodName(FileName:line)"
            String[] parts = signatures[i].split("\\.");
            String className = parts[0];
            String methodPart = parts[1];
            String methodName = methodPart.substring(0, methodPart.indexOf('('));
            String fileAndLine = methodPart.substring(methodPart.indexOf('(') + 1, methodPart.indexOf(')'));
            String[] fileLine = fileAndLine.split(":");
            String fileName = fileLine[0];
            int line = Integer.parseInt(fileLine[1]);
            ste[i] = new StackTraceElement(className, methodName, fileName, line);
        }
        return ste;
    }

    @Test
    public void testConvertSingleExceptionWithoutCause() {
        StackTraceElement[] stack = buildStack(
                "A.methodA(A.java:10)",
                "B.methodB(B.java:20)",
                "C.methodC(C.java:30)"
        );
        Throwable t = createThrowable("top level error", stack);

        String[] result = ThrowableToStringArray.convert(t);

        // Expected first line: class name + ": " + message (no CAUSE prefix)
        assertEquals(1 + stack.length, result.length);
        assertEquals(RuntimeException.class.getName() + ": top level error", result[0]);

        // Verify each stack trace line is prefixed correctly
        for (int i = 0; i < stack.length; i++) {
            assertEquals("\tat " + stack[i].toString(), result[i + 1]);
        }
    }

    @Test
    public void testConvertExceptionWithNullMessage() {
        StackTraceElement[] stack = buildStack(
                "X.doSomething(X.java:100)"
        );
        Throwable t = createThrowable(null, stack);

        String[] result = ThrowableToStringArray.convert(t);

        assertEquals(1 + stack.length, result.length);
        // No colon because message is null
        assertEquals(RuntimeException.class.getName(), result[0]);
        assertEquals("\tat " + stack[0].toString(), result[1]);
    }

    @Test
    public void testConvertWithCauseAndCommonFrames() {
        // Parent (outer) exception stack
        StackTraceElement[] parentStack = buildStack(
                "ParentClass.parentMethod(ParentClass.java:50)",
                "SharedClass.sharedMethod(SharedClass.java:75)",
                "RootClass.rootMethod(RootClass.java:90)"
        );

        // Cause (inner) exception stack – shares the last two frames with parent
        StackTraceElement[] causeStack = buildStack(
                "CauseClass.causeMethod(CauseClass.java:30)",
                "SharedClass.sharedMethod(SharedClass.java:75)",
                "RootClass.rootMethod(RootClass.java:90)"
        );

        Throwable cause = createThrowable("inner cause", causeStack);
        Throwable parent = createThrowable("outer exception", parentStack);
        parent.initCause(cause); // set the cause relationship

        String[] result = ThrowableToStringArray.convert(parent);

        // Expected layout:
        // 0: outer exception first line (no prefix)
        // 1-3: outer unique frames (parentStack length - commonFrames)
        // 4: "... N common frames omitted"
        // 5: caused-by line (with prefix)
        // 6-?: cause unique frames + possible omitted line

        // Determine number of common frames (2 in this case)
        int commonFrames = 2;

        // Verify outer first line
        assertEquals(RuntimeException.class.getName() + ": outer exception", result[0]);

        // Outer unique frames: only the first element of parentStack
        assertEquals("\tat " + parentStack[0].toString(), result[1]);

        // Since there are common frames, an omission line must appear after outer unique frames
        assertEquals("\t... " + commonFrames + " common frames omitted", result[2]);

        // Caused by line (prefix should be CoreConstants.CAUSED_BY)
        String expectedCausedByPrefix = CoreConstants.CAUSED_BY;
        String expectedCauseFirstLine = expectedCausedByPrefix + RuntimeException.class.getName() + ": inner cause";
        assertEquals(expectedCauseFirstLine, result[3]);

        // Cause unique frames: only the first element of causeStack
        assertEquals("\tat " + causeStack[0].toString(), result[4]);

        // After cause unique frames, the same omission line appears for the common frames
        assertEquals("\t... " + commonFrames + " common frames omitted", result[5]);

        // No more entries should exist
        assertEquals(6, result.length);
    }

    @Test
    public void testFindNumberOfCommonFramesWhenNone() {
        // Directly test the private helper via reflection to ensure its logic works
        // (allowed because we stay within the same package)
        StackTraceElement[] a = buildStack(
                "A.m1(A.java:1)",
                "A.m2(A.java:2)"
        );
        StackTraceElement[] b = buildStack(
                "B.n1(B.java:10)",
                "B.n2(B.java:20)"
        );

        // Use reflection to invoke the private method
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
            m.setAccessible(true);
            int common = (int) m.invoke(null, a, b);
            assertEquals(0, common);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testFindNumberOfCommonFramesWithAllCommon() {
        StackTraceElement[] shared = buildStack(
                "C.foo(C.java:5)",
                "C.bar(C.java:6)"
        );

        // Both arrays are identical
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
            m.setAccessible(true);
            int common = (int) m.invoke(null, shared, shared);
            assertEquals(shared.length, common);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testFormatFirstLineWithoutParent() {
        // Use reflection to call formatFirstLine
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("formatFirstLine", Throwable.class, StackTraceElement[].class);
            m.setAccessible(true);
            Throwable t = new IllegalArgumentException("bad arg");
            String result = (String) m.invoke(null, t, null);
            assertEquals(IllegalArgumentException.class.getName() + ": bad arg", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testFormatFirstLineWithParent() {
        try {
            java.lang.reflect.Method m = ThrowableToStringArray.class
                    .getDeclaredMethod("formatFirstLine", Throwable.class, StackTraceElement[].class);
            m.setAccessible(true);
            Throwable cause = new IllegalStateException("inner");
            StackTraceElement[] parent = buildStack("Dummy.dummy(Dummy.java:1)");
            String result = (String) m.invoke(null, cause, parent);
            String expected = CoreConstants.CAUSED_BY + IllegalStateException.class.getName() + ": inner";
            assertEquals(expected, result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
