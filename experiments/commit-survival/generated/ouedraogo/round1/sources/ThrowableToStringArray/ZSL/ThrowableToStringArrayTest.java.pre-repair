package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /**
     * Helper to create a StackTraceElement array from a simple description.
     */
    private StackTraceElement[] makeStack(String... frames) {
        StackTraceElement[] ste = new StackTraceElement[frames.length];
        for (int i = 0; i < frames.length; i++) {
            // use a dummy class and method name; line number is i+1
            ste[i] = new StackTraceElement("com.example.DummyClass", frames[i], "DummyClass.java", i + 1);
        }
        return ste;
    }

    /**
     * Invokes a private static method via reflection.
     */
    private Object invokePrivateStatic(String methodName, Class<?>[] paramTypes, Object... args)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    @Test
    public void testFormatFirstLine_withoutParent_andWithMessage() throws Exception {
        Exception ex = new Exception("boom");
        String result = (String) invokePrivateStatic(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex,
                null);
        assertEquals("java.lang.Exception: boom", result);
    }

    @Test
    public void testFormatFirstLine_withoutParent_andNullMessage() throws Exception {
        Exception ex = new Exception();
        String result = (String) invokePrivateStatic(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex,
                null);
        assertEquals("java.lang.Exception", result);
    }

    @Test
    public void testFormatFirstLine_withParent() throws Exception {
        Exception ex = new Exception("inner");
        // dummy parent stack trace just to be non‑null
        StackTraceElement[] parent = makeStack("parentMethod");
        String result = (String) invokePrivateStatic(
                "formatFirstLine",
                new Class[]{Throwable.class, StackTraceElement[].class},
                ex,
                parent);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.Exception: inner", result);
    }

    @Test
    public void testFindNumberOfCommonFrames_none() throws Exception {
        StackTraceElement[] child = makeStack("a", "b", "c");
        StackTraceElement[] parent = makeStack("x", "y", "z");
        int common = (int) invokePrivateStatic(
                "findNumberOfCommonFrames",
                new Class[]{StackTraceElement[].class, StackTraceElement[].class},
                child,
                parent);
        assertEquals(0, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_some() throws Exception {
        StackTraceElement[] child = makeStack("a", "b", "c", "d");
        StackTraceElement[] parent = makeStack("x", "y", "c", "d");
        int common = (int) invokePrivateStatic(
                "findNumberOfCommonFrames",
                new Class[]{StackTraceElement[].class, StackTraceElement[].class},
                child,
                parent);
        assertEquals(2, common); // "c" and "d" are common at the end
    }

    @Test
    public void testConvert_simpleException() {
        Exception ex = new Exception("simple");
        ex.setStackTrace(makeStack("firstMethod", "secondMethod"));
        String[] result = ThrowableToStringArray.convert(ex);

        String[] expected = new String[]{
                "java.lang.Exception: simple",
                "\tat com.example.DummyClass.firstMethod(DummyClass.java:1)",
                "\tat com.example.DummyClass.secondMethod(DummyClass.java:2)"
        };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testConvert_withCause() {
        Exception cause = new Exception("root cause");
        cause.setStackTrace(makeStack("rootMethod"));
        Exception top = new Exception("top level");
        top.initCause(cause);
        top.setStackTrace(makeStack("topMethod"));

        String[] result = ThrowableToStringArray.convert(top);

        String[] expected = new String[]{
                "java.lang.Exception: top level",
                "\tat com.example.DummyClass.topMethod(DummyClass.java:1)",
                // caused‑by line (prefix comes from CoreConstants.CAUSED_BY)
                CoreConstants.CAUSED_BY + "java.lang.Exception: root cause",
                "\tat com.example.DummyClass.rootMethod(DummyClass.java:1)"
        };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testConvert_commonFramesOmitted() {
        // Parent (outer) exception stack: A B C D
        Exception outer = new Exception("outer");
        outer.setStackTrace(makeStack("A", "B", "C", "D"));

        // Cause exception stack: X Y C D  (C and D are common)
        Exception inner = new Exception("inner");
        inner.setStackTrace(makeStack("X", "Y", "C", "D"));
        outer.initCause(inner);

        String[] result = ThrowableToStringArray.convert(outer);

        // Expected:
        // outer first line
        // \tat A
        // \tat B
        // \tat C
        // \tat D
        // caused‑by line for inner
        // \tat X
        // \tat Y
        // \t... 2 common frames omitted
        String[] expected = new String[]{
                "java.lang.Exception: outer",
                "\tat com.example.DummyClass.A(DummyClass.java:1)",
                "\tat com.example.DummyClass.B(DummyClass.java:2)",
                "\tat com.example.DummyClass.C(DummyClass.java:3)",
                "\tat com.example.DummyClass.D(DummyClass.java:4)",
                CoreConstants.CAUSED_BY + "java.lang.Exception: inner",
                "\tat com.example.DummyClass.X(DummyClass.java:1)",
                "\tat com.example.DummyClass.Y(DummyClass.java:2)",
                "\t... 2 common frames omitted"
        };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testConvert_nullMessageAndNoCause() {
        Exception ex = new Exception(); // no message
        ex.setStackTrace(makeStack("onlyMethod"));
        String[] result = ThrowableToStringArray.convert(ex);
        String[] expected = new String[]{
                "java.lang.Exception",
                "\tat com.example.DummyClass.onlyMethod(DummyClass.java:1)"
        };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testConvert_deepCauseChain() {
        Exception leaf = new Exception("leaf");
        leaf.setStackTrace(makeStack("leafMethod"));
        Exception middle = new Exception("middle");
        middle.setStackTrace(makeStack("middleMethod"));
        middle.initCause(leaf);
        Exception top = new Exception("top");
        top.setStackTrace(makeStack("topMethod"));
        top.initCause(middle);

        String[] result = ThrowableToStringArray.convert(top);

        String[] expected = new String[]{
                "java.lang.Exception: top",
                "\tat com.example.DummyClass.topMethod(DummyClass.java:1)",
                CoreConstants.CAUSED_BY + "java.lang.Exception: middle",
                "\tat com.example.DummyClass.middleMethod(DummyClass.java:1)",
                CoreConstants.CAUSED_BY + "java.lang.Exception: leaf",
                "\tat com.example.DummyClass.leafMethod(DummyClass.java:1)"
        };
        assertArrayEquals(expected, result);
    }

    @Test
    public void testExtractDoesNotIncludeOmittedFramesWhenNoneCommon() throws Exception {
        // Directly invoke private extract to ensure that when common frames = 0,
        // the "... X common frames omitted" line is NOT added.
        Exception cause = new Exception("cause");
        cause.setStackTrace(makeStack("c1"));
        Exception top = new Exception("top");
        top.setStackTrace(makeStack("t1"));
        top.initCause(cause);

        // Use reflection to call extract
        Method extract = ThrowableToStringArray.class.getDeclaredMethod(
                "extract",
                java.util.List.class,
                Throwable.class,
                StackTraceElement[].class);
        extract.setAccessible(true);
        java.util.List<String> list = new java.util.LinkedList<>();
        extract.invoke(null, list, top, null);

        // The list should contain 5 entries: top line, t1 frame, caused‑by line,
        // cause line, c1 frame. No "... 0 common frames omitted".
        assertEquals(5, list.size());
        assertEquals("java.lang.Exception: top", list.get(0));
        assertTrue(list.get(1).startsWith("\tat "));
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.Exception: cause", list.get(2));
        assertTrue(list.get(3).startsWith("\tat "));
        // Ensure no omitted‑frames line
        assertFalse(list.stream().anyMatch(s -> s.startsWith("\t... ")));
    }
}
