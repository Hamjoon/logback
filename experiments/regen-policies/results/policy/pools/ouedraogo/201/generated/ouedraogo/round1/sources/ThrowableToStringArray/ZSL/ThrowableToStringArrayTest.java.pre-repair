package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /** Helper to build a deterministic StackTraceElement */
    private static StackTraceElement ste(String className, String methodName, String fileName, int line) {
        return new StackTraceElement(className, methodName, fileName, line);
    }

    /** Access private static method `formatFirstLine` via reflection. */
    private static String invokeFormatFirstLine(Throwable t, StackTraceElement[] parentSTE) throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod("formatFirstLine", Throwable.class, StackTraceElement[].class);
        m.setAccessible(true);
        return (String) m.invoke(null, t, parentSTE);
    }

    /** Access private static method `findNumberOfCommonFrames` via reflection. */
    private static int invokeFindNumberOfCommonFrames(StackTraceElement[] ste, StackTraceElement[] parentSTE) throws Exception {
        Method m = ThrowableToStringArray.class.getDeclaredMethod("findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        m.setAccessible(true);
        return (int) m.invoke(null, ste, parentSTE);
    }

    /** Access private static method `extract` via reflection (used indirectly by `convert`). */
    private static String[] invokeConvert(Throwable t) {
        return ThrowableToStringArray.convert(t);
    }

    @Test
    public void testConvert_SimpleException_NoMessage() {
        Exception ex = new Exception(); // no message
        StackTraceElement[] trace = new StackTraceElement[]{
                ste("com.example.Foo", "doIt", "Foo.java", 10),
                ste("com.example.Bar", "run", "Bar.java", 20)
        };
        ex.setStackTrace(trace);

        String[] result = invokeConvert(ex);

        // Expected: first line = class name, then each stack element prefixed with "\tat "
        assertEquals("Array length mismatch", 1 + trace.length, result.length);
        assertEquals("First line should be class name only", Exception.class.getName(), result[0]);

        for (int i = 0; i < trace.length; i++) {
            assertEquals("\tat " + trace[i].toString(), result[i + 1]);
        }
    }

    @Test
    public void testConvert_ExceptionWithMessage() {
        RuntimeException ex = new RuntimeException("boom!");
        StackTraceElement[] trace = new StackTraceElement[]{
                ste("org.sample.Main", "main", "Main.java", 42)
        };
        ex.setStackTrace(trace);

        String[] result = invokeConvert(ex);

        assertEquals(1 + trace.length, result.length);
        assertEquals(RuntimeException.class.getName() + ": boom!", result[0]);
        assertEquals("\tat " + trace[0].toString(), result[1]);
    }

    @Test
    public void testConvert_WithCauseAndCommonFrames() {
        // Cause exception stack: a1, a2, a3
        IllegalArgumentException cause = new IllegalArgumentException("cause");
        StackTraceElement[] causeTrace = new StackTraceElement[]{
                ste("pkg.CauseClass", "c1", "CauseClass.java", 1),
                ste("pkg.Shared", "sharedMethod", "Shared.java", 2),
                ste("pkg.Shared", "sharedMethod2", "Shared.java", 3)
        };
        cause.setStackTrace(causeTrace);

        // Top exception stack: b1, b2, shared, shared2
        NullPointerException top = new NullPointerException("top");
        StackTraceElement[] topTrace = new StackTraceElement[]{
                ste("pkg.TopClass", "t1", "TopClass.java", 10),
                ste("pkg.TopClass", "t2", "TopClass.java", 11),
                ste("pkg.Shared", "sharedMethod", "Shared.java", 2),
                ste("pkg.Shared", "sharedMethod2", "Shared.java", 3)
        };
        top.setStackTrace(topTrace);
        top.initCause(cause);

        String[] result = invokeConvert(top);

        // Expected layout:
        // 0: top exception first line
        // 1-2: unique top frames (b1, b2)
        // 3: "... 2 common frames omitted"
        // 4: caused-by line for cause
        // 5: unique cause frame (a1)
        // 6: "... 2 common frames omitted"
        assertEquals(7, result.length);

        // Verify first line contains class name and message
        assertEquals(NullPointerException.class.getName() + ": top", result[0]);

        // Unique top frames
        assertEquals("\tat " + topTrace[0].toString(), result[1]);
        assertEquals("\tat " + topTrace[1].toString(), result[2]);

        // Omitted common frames line
        assertEquals("\t... 2 common frames omitted", result[3]);

        // Cause first line with CAUSE_BY prefix
        String expectedCausePrefix = CoreConstants.CAUSED_BY + IllegalArgumentException.class.getName() + ": cause";
        assertEquals(expectedCausePrefix, result[4]);

        // Unique cause frame
        assertEquals("\tat " + causeTrace[0].toString(), result[5]);

        // Omitted frames for cause
        assertEquals("\t... 2 common frames omitted", result[6]);
    }

    @Test
    public void testFormatFirstLine_NoParent() throws Exception {
        Exception ex = new Exception("msg");
        String line = invokeFormatFirstLine(ex, null);
        assertEquals(Exception.class.getName() + ": msg", line);
    }

    @Test
    public void testFormatFirstLine_WithParent() throws Exception {
        Exception ex = new Exception("msg");
        StackTraceElement[] parent = new StackTraceElement[]{ste("A","a","A.java",1)};
        String line = invokeFormatFirstLine(ex, parent);
        assertEquals(CoreConstants.CAUSED_BY + Exception.class.getName() + ": msg", line);
    }

    @Test
    public void testFindNumberOfCommonFrames_NoParent() throws Exception {
        StackTraceElement[] ste = new StackTraceElement[]{ste("X","x","X.java",1)};
        int common = invokeFindNumberOfCommonFrames(ste, null);
        assertEquals(0, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_NoCommon() throws Exception {
        StackTraceElement[] ste = new StackTraceElement[]{
                ste("A","a","A.java",1),
                ste("B","b","B.java",2)
        };
        StackTraceElement[] parent = new StackTraceElement[]{
                ste("C","c","C.java",3),
                ste("D","d","D.java",4)
        };
        int common = invokeFindNumberOfCommonFrames(ste, parent);
        assertEquals(0, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_WithCommonTail() throws Exception {
        StackTraceElement[] ste = new StackTraceElement[]{
                ste("A","a","A.java",1),
                ste("B","b","B.java",2),
                ste("C","c","C.java",3),
                ste("D","d","D.java",4)
        };
        StackTraceElement[] parent = new StackTraceElement[]{
                ste("X","x","X.java",10),
                ste("C","c","C.java",3),
                ste("D","d","D.java",4)
        };
        int common = invokeFindNumberOfCommonFrames(ste, parent);
        // common tail is C, D => 2 frames
        assertEquals(2, common);
    }

    @Test
    public void testFindNumberOfCommonFrames_AllCommon() throws Exception {
        StackTraceElement[] ste = new StackTraceElement[]{
                ste("A","a","A.java",1),
                ste("B","b","B.java",2)
        };
        StackTraceElement[] parent = new StackTraceElement[]{
                ste("A","a","A.java",1),
                ste("B","b","B.java",2)
        };
        int common = invokeFindNumberOfCommonFrames(ste, parent);
        assertEquals(2, common);
    }

    @Test
    public void testConvert_EmptyStackTrace() {
        // An exception with an empty stack trace array
        Exception ex = new Exception("empty");
        ex.setStackTrace(new StackTraceElement[0]);

        String[] result = invokeConvert(ex);
        // Only the first line should be present
        assertEquals(1, result.length);
        assertEquals(Exception.class.getName() + ": empty", result[0]);
    }
}
