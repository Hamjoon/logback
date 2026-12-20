package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /** Utility to invoke the private static method {@code findNumberOfCommonFrames}. */
    private static int invokeFindNumberOfCommonFrames(StackTraceElement[] ste, StackTraceElement[] parentSTE)
            throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        m.setAccessible(true);
        return (Integer) m.invoke(null, ste, parentSTE);
    }

    /** Utility to invoke the private static method {@code formatFirstLine}. */
    private static String invokeFormatFirstLine(Throwable t, StackTraceElement[] parentSTE) throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "formatFirstLine", Throwable.class, StackTraceElement[].class);
        m.setAccessible(true);
        return (String) m.invoke(null, t, parentSTE);
    }

    /** Utility to invoke the private static method {@code extract}. */
    private static String[] invokeExtract(Throwable t, StackTraceElement[] parentSTE) throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod(
                "extract", List.class, Throwable.class, StackTraceElement[].class);
        m.setAccessible(true);
        List<String> list = new java.util.LinkedList<>();
        m.invoke(null, list, t, parentSTE);
        return list.toArray(new String[0]);
    }

    @Test
    public void testConvertSimpleException() {
        Exception e = new Exception("simple message");
        String[] result = ThrowableToStringArray.convert(e);

        // first line: class name + message, no CAUSED_BY prefix
        assertEquals("java.lang.Exception: simple message", result[0]);

        // subsequent lines start with a tab and "at"
        assertTrue(result[1].startsWith("\tat "));
        // the stack trace should contain the test method name
        assertThat(result[1], containsString("testConvertSimpleException"));
    }

    @Test
    public void testConvertExceptionWithNullMessage() {
        Exception e = new Exception((String) null);
        String[] result = ThrowableToStringArray.convert(e);

        // No colon should appear when message is null
        assertEquals("java.lang.Exception", result[0]);
    }

    @Test
    public void testConvertWithCauseAndCommonFrames() {
        // Build a cause chain where the inner exception shares the last frames with the outer one.
        Throwable inner = createExceptionAtDepth("inner", 2);
        Throwable outer = createExceptionAtDepth("outer", 4, inner);

        String[] result = ThrowableToStringArray.convert(outer);

        // Verify the first line (outer) has no prefix
        assertEquals("java.lang.RuntimeException: outer", result[0]);

        // Find the index of the line that starts with the CAUSED_BY prefix
        int causedByIndex = -1;
        for (int i = 0; i < result.length; i++) {
            if (result[i].startsWith(CoreConstants.CAUSED_BY)) {
                causedByIndex = i;
                break;
            }
        }
        assertTrue("CAUSED_BY line not found", causedByIndex > 0);

        // Verify the CAUSED_BY line format
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.IllegalStateException: inner",
                result[causedByIndex]);

        // Verify that a common‑frames omission line appears after the cause's stack trace
        boolean omissionFound = false;
        for (int i = causedByIndex + 1; i < result.length; i++) {
            if (result[i].startsWith("\t... ")) {
                omissionFound = true;
                // The number of omitted frames should be >0 because we deliberately share frames
                String omitted = result[i].substring("\t... ".length(), result[i].indexOf(" common"));
                int omittedCount = Integer.parseInt(omitted);
                assertTrue("Expected at least one common frame omitted", omittedCount > 0);
                break;
            }
        }
        assertTrue("Omission line not found", omissionFound);
    }

    /**
     * Helper that creates a RuntimeException (or IllegalStateException for the deepest cause)
     * with a stack trace of a given depth. The deepest cause (depth == 0) is an IllegalStateException.
     */
    private static Throwable createExceptionAtDepth(String message, int depth) {
        return createExceptionAtDepth(message, depth, null);
    }

    private static Throwable createExceptionAtDepth(String message, int depth, Throwable cause) {
        try {
            // Use reflection to call a method that throws, to control the stack depth.
            Method m = ThrowableToStringArrayTest.class.getDeclaredMethod("depthHelper", int.class, String.class, Throwable.class);
            m.setAccessible(true);
            return (Throwable) m.invoke(null, depth, message, cause);
        } catch (InvocationTargetException ite) {
            // the invoked method throws the exception we need
            return ite.getTargetException();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Called via reflection; throws the requested exception after recursing to achieve depth. */
    @SuppressWarnings("unused")
    private static void depthHelper(int depth, String message, Throwable cause) throws Throwable {
        if (depth == 0) {
            throw new IllegalStateException(message, cause);
        } else {
            depthHelper(depth - 1, message, cause);
        }
    }

    @Test
    public void testFindNumberOfCommonFrames() throws Exception {
        // Build two stack traces that share the last two elements
        StackTraceElement[] parent = new StackTraceElement[] {
                new StackTraceElement("A", "m1", "A.java", 10),
                new StackTraceElement("B", "m2", "B.java", 20),
                new StackTraceElement("C", "m3", "C.java", 30)
        };
        StackTraceElement[] child = new StackTraceElement[] {
                new StackTraceElement("X", "mX", "X.java", 5),
                new StackTraceElement("Y", "mY", "Y.java", 6),
                new StackTraceElement("B", "m2", "B.java", 20),
                new StackTraceElement("C", "m3", "C.java", 30)
        };
        int common = invokeFindNumberOfCommonFrames(child, parent);
        assertEquals(2, common);
    }

    @Test
    public void testFindNumberOfCommonFramesWithNullParent() throws Exception {
        StackTraceElement[] ste = new StackTraceElement[] {
                new StackTraceElement("A", "m1", "A.java", 10)
        };
        int common = invokeFindNumberOfCommonFrames(ste, null);
        assertEquals(0, common);
    }

    @Test
    public void testFormatFirstLineWithoutParent() throws Exception {
        Exception e = new Exception("msg");
        String line = invokeFormatFirstLine(e, null);
        assertEquals("java.lang.Exception: msg", line);
    }

    @Test
    public void testFormatFirstLineWithParent() throws Exception {
        Exception e = new Exception("msg");
        StackTraceElement[] parent = new StackTraceElement[0];
        String line = invokeFormatFirstLine(e, parent);
        assertEquals(CoreConstants.CAUSED_BY + "java.lang.Exception: msg", line);
    }

    @Test
    public void testExtractWithEmptyStackTrace() throws Exception {
        Exception e = new Exception("empty");
        e.setStackTrace(new StackTraceElement[0]); // explicitly empty
        String[] result = invokeExtract(e, null);
        // Only the first line should be present
        assertArrayEquals(new String[] { "java.lang.Exception: empty" }, result);
    }
}
