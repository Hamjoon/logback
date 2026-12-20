package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /* --------------------------------------------------------------
     *  Public API tests (convert)
     * -------------------------------------------------------------- */

    @Test
    public void testConvertSimpleException() {
        Exception e = new Exception("simple message");
        StackTraceElement[] ste = new StackTraceElement[]{
                new StackTraceElement("com.example.Foo", "doIt", "Foo.java", 10),
                new StackTraceElement("com.example.Bar", "run", "Bar.java", 20)
        };
        e.setStackTrace(ste);

        String[] result = ThrowableToStringArray.convert(e);

        // first line: class name + message
        assertEquals("java.lang.Exception: simple message", result[0]);

        // each stack element is prefixed with "\tat "
        assertEquals("\tat com.example.Foo.doIt(Foo.java:10)", result[1]);
        assertEquals("\tat com.example.Bar.run(Bar.java:20)", result[2]);

        // no common‑frame line should be present
        assertEquals(3, result.length);
    }

    @Test
    public void testConvertExceptionWithNullMessage() {
        Exception e = new Exception();               // message == null
        e.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("X", "m", "X.java", 1)
        });

        String[] result = ThrowableToStringArray.convert(e);
        assertEquals("java.lang.Exception", result[0]);   // no ": " part
        assertEquals("\tat X.m(X.java:1)", result[1]);
        assertEquals(2, result.length);
    }

    @Test
    public void testConvertWithCauseAndCommonFrames() {
        // Parent exception stack: A, B, C
        Exception parent = new Exception("parent");
        StackTraceElement[] parentSte = new StackTraceElement[]{
                new StackTraceElement("pkg.A", "a", "A.java", 1),
                new StackTraceElement("pkg.B", "b", "B.java", 2),
                new StackTraceElement("pkg.C", "c", "C.java", 3)
        };
        parent.setStackTrace(parentSte);

        // Cause exception stack: X, B, C   (B and C are common)
        Exception cause = new Exception("cause");
        StackTraceElement[] causeSte = new StackTraceElement[]{
                new StackTraceElement("pkg.X", "x", "X.java", 10),
                new StackTraceElement("pkg.B", "b", "B.java", 2),
                new StackTraceElement("pkg.C", "c", "C.java", 3)
        };
        cause.setStackTrace(causeSte);
        parent.initCause(cause);

        String[] result = ThrowableToStringArray.convert(parent);

        // Expected layout:
        // 0  java.lang.Exception: parent
        // 1  \tat pkg.A.a(A.java:1)                <-- unique frame of parent
        // 2  \t... 2 common frames omitted
        // 3  Caused by java.lang.Exception: cause   <-- prefix from CoreConstants.CAUSED_BY
        // 4  \tat pkg.X.x(X.java:10)                <-- unique frame of cause
        // 5  \t... 2 common frames omitted
        assertEquals("java.lang.Exception: parent", result[0]);
        assertEquals("\tat pkg.A.a(A.java:1)", result[1]);
        assertEquals("\t... 2 common frames omitted", result[2]);

        String expectedCausePrefix = CoreConstants.CAUSED_BY;
        assertTrue(result[3].startsWith(expectedCausePrefix));
        assertEquals(expectedCausePrefix + "java.lang.Exception: cause", result[3]);

        assertEquals("\tat pkg.X.x(X.java:10)", result[4]);
        assertEquals("\t... 2 common frames omitted", result[5]);

        assertEquals(6, result.length);
    }

    @Test
    public void testConvertWithEmptyStackTrace() {
        Exception e = new Exception("empty");
        e.setStackTrace(new StackTraceElement[0]);

        String[] result = ThrowableToStringArray.convert(e);
        assertEquals(1, result.length);
        assertEquals("java.lang.Exception: empty", result[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowableThrowsNPE() {
        ThrowableToStringArray.convert(null);
    }

    /* --------------------------------------------------------------
     *  Private method tests using reflection
     * -------------------------------------------------------------- */

    @Test
    public void testFormatFirstLineWithoutParent() throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "formatFirstLine", Throwable.class, StackTraceElement[].class);
        m.setAccessible(true);

        Exception e = new Exception("msg");
        String result = (String) m.invoke(null, e, null);
        assertEquals("java.lang.Exception: msg", result);
    }

    @Test
    public void testFormatFirstLineWithParent() throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "formatFirstLine", Throwable.class, StackTraceElement[].class);
        m.setAccessible(true);

        Exception e = new Exception("msg");
        StackTraceElement[] dummyParent = new StackTraceElement[]{
                new StackTraceElement("A", "m", "A.java", 1)
        };
        String result = (String) m.invoke(null, e, dummyParent);
        String expectedPrefix = CoreConstants.CAUSED_BY;
        assertTrue(result.startsWith(expectedPrefix));
        assertEquals(expectedPrefix + "java.lang.Exception: msg", result);
    }

    @Test
    public void testFindNumberOfCommonFramesNone() throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        m.setAccessible(true);

        StackTraceElement[] ste = new StackTraceElement[]{
                new StackTraceElement("A", "a", "A.java", 1)
        };
        StackTraceElement[] parent = new StackTraceElement[]{
                new StackTraceElement("B", "b", "B.java", 2)
        };
        int common = (int) m.invoke(null, ste, parent);
        assertEquals(0, common);
    }

    @Test
    public void testFindNumberOfCommonFramesSome() throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        m.setAccessible(true);

        StackTraceElement[] ste = new StackTraceElement[]{
                new StackTraceElement("pkg.A", "a", "A.java", 1),
                new StackTraceElement("pkg.B", "b", "B.java", 2),
                new StackTraceElement("pkg.C", "c", "C.java", 3)
        };
        StackTraceElement[] parent = new StackTraceElement[]{
                new StackTraceElement("pkg.X", "x", "X.java", 10),
                new StackTraceElement("pkg.B", "b", "B.java", 2),
                new StackTraceElement("pkg.C", "c", "C.java", 3)
        };
        int common = (int) m.invoke(null, ste, parent);
        assertEquals(2, common);
    }

    @Test
    public void testFindNumberOfCommonFramesParentNull() throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        m.setAccessible(true);

        StackTraceElement[] ste = new StackTraceElement[]{
                new StackTraceElement("A", "a", "A.java", 1)
        };
        int common = (int) m.invoke(null, ste, null);
        assertEquals(0, common);
    }

    /* --------------------------------------------------------------
     *  Helper methods (not tests) – none needed
     * -------------------------------------------------------------- */
}
