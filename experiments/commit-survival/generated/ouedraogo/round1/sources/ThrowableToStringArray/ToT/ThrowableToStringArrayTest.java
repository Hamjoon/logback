package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Arrays;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArrayTest {

    /** Helper to create a Throwable with a custom stack trace and optional cause. */
    private static Throwable createThrowable(Class<? extends Throwable> clazz,
                                            String message,
                                            StackTraceElement[] stack,
                                            Throwable cause) throws Exception {
        Throwable t = clazz.getConstructor(String.class).newInstance(message);
        t.setStackTrace(stack);
        if (cause != null) {
            // initCause can be called only once; the constructor that accepts a cause is not
            // available for all exception types, so we use initCause().
            t.initCause(cause);
        }
        return t;
    }

    @Test
    public void testConvert_SingleThrowable_NoCause() throws Exception {
        StackTraceElement[] stack = new StackTraceElement[]{
                new StackTraceElement("com.example.Foo", "doSomething", "Foo.java", 10),
                new StackTraceElement("com.example.Bar", "run", "Bar.java", 20)
        };
        Throwable t = createThrowable(RuntimeException.class, "boom", stack, null);

        String[] result = ThrowableToStringArray.convert(t);

        // Expected lines:
        // 0: fully qualified class name + message (no "Caused by")
        // 1..n: each stack element prefixed with "\tat "
        assertThat(result.length, is(3));
        assertThat(result[0], is(RuntimeException.class.getName() + ": boom"));
        assertThat(result[1], is("\tat com.example.Foo.doSomething(Foo.java:10)"));
        assertThat(result[2], is("\tat com.example.Bar.run(Bar.java:20)"));
    }

    @Test
    public void testConvert_WithCause_AndCommonFrames() throws Exception {
        // Cause stack trace – shares the last frame with the parent
        StackTraceElement[] causeStack = new StackTraceElement[]{
                new StackTraceElement("org.sample.Helper", "help", "Helper.java", 30),
                new StackTraceElement("org.sample.Shared", "sharedMethod", "Shared.java", 40)
        };
        Throwable cause = createThrowable(IllegalArgumentException.class, "invalid arg", causeStack, null);

        // Parent stack trace – the same last frame as the cause (common)
        StackTraceElement[] parentStack = new StackTraceElement[]{
                new StackTraceElement("org.sample.Main", "main", "Main.java", 50),
                new StackTraceElement("org.sample.Shared", "sharedMethod", "Shared.java", 40) // common
        };
        Throwable parent = createThrowable(RuntimeException.class, "top level", parentStack, cause);

        String[] result = ThrowableToStringArray.convert(parent);

        // Expected:
        // 0: RuntimeException line (no prefix)
        // 1: "\tat org.sample.Main.main(Main.java:50)"
        // 2: "\tat org.sample.Shared.sharedMethod(Shared.java:40)"
        // 3: "Caused by: java.lang.IllegalArgumentException: invalid arg"
        // 4: "\tat org.sample.Helper.help(Helper.java:30)"
        // 5: "\t... 1 common frames omitted"
        assertThat(result, arrayContaining(
                RuntimeException.class.getName() + ": top level",
                "\tat org.sample.Main.main(Main.java:50)",
                "\tat org.sample.Shared.sharedMethod(Shared.java:40)",
                CoreConstants.CAUSED_BY + IllegalArgumentException.class.getName() + ": invalid arg",
                "\tat org.sample.Helper.help(Helper.java:30)",
                "\t... 1 common frames omitted"
        ));
    }

    @Test
    public void testFindNumberOfCommonFrames_EdgeCases() throws Exception {
        Method findMethod = ThrowableToStringArray.class
                .getDeclaredMethod("findNumberOfCommonFrames", StackTraceElement[].class, StackTraceElement[].class);
        findMethod.setAccessible(true);

        // Case 1: parentSTE == null → 0
        int count = (int) findMethod.invoke(null,
                new StackTraceElement[]{new StackTraceElement("A","m", "A.java",1)},
                null);
        assertThat(count, is(0));

        // Case 2: both arrays empty → 0
        count = (int) findMethod.invoke(null,
                new StackTraceElement[0],
                new StackTraceElement[0]);
        assertThat(count, is(0));

        // Case 3: no common frames → 0
        StackTraceElement[] ste1 = {
                new StackTraceElement("X","a","X.java",1),
                new StackTraceElement("Y","b","Y.java",2)
        };
        StackTraceElement[] ste2 = {
                new StackTraceElement("A","c","A.java",3),
                new StackTraceElement("B","d","B.java",4)
        };
        count = (int) findMethod.invoke(null, ste1, ste2);
        assertThat(count, is(0));

        // Case 4: full match → length of shorter array
        StackTraceElement[] ste3 = {
                new StackTraceElement("C","e","C.java",5),
                new StackTraceElement("D","f","D.java",6)
        };
        StackTraceElement[] ste4 = {
                new StackTraceElement("X","a","X.java",1),
                new StackTraceElement("C","e","C.java",5),
                new StackTraceElement("D","f","D.java",6)
        };
        count = (int) findMethod.invoke(null, ste4, ste3);
        assertThat(count, is(2));

        // Case 5: partial match at the end
        StackTraceElement[] ste5 = {
                new StackTraceElement("P","p","P.java",7),
                new StackTraceElement("Q","q","Q.java",8),
                new StackTraceElement("R","r","R.java",9)
        };
        StackTraceElement[] ste6 = {
                new StackTraceElement("X","x","X.java",10),
                new StackTraceElement("Q","q","Q.java",8),
                new StackTraceElement("R","r","R.java",9)
        };
        count = (int) findMethod.invoke(null, ste5, ste6);
        assertThat(count, is(2));
    }

    @Test
    public void testFormatFirstLine_WithAndWithoutParent() throws Exception {
        Method fmtMethod = ThrowableToStringArray.class
                .getDeclaredMethod("formatFirstLine", Throwable.class, StackTraceElement[].class);
        fmtMethod.setAccessible(true);

        Throwable tNoMsg = new NullPointerException();
        String line = (String) fmtMethod.invoke(null, tNoMsg, null);
        assertThat(line, is(NullPointerException.class.getName()));

        Throwable tWithMsg = new IllegalStateException("bad state");
        line = (String) fmtMethod.invoke(null, tWithMsg, null);
        assertThat(line, is(IllegalStateException.class.getName() + ": bad state"));

        // With a parent → prefix should be CoreConstants.CAUSED_BY
        line = (String) fmtMethod.invoke(null, tWithMsg, new StackTraceElement[0]);
        assertThat(line, is(CoreConstants.CAUSED_BY + IllegalStateException.class.getName() + ": bad state"));
    }

    @Test
    public void testConvert_ThrowableWithEmptyStackTrace() throws Exception {
        Throwable empty = new Exception("empty");
        empty.setStackTrace(new StackTraceElement[0]);

        String[] result = ThrowableToStringArray.convert(empty);

        // Only the first line should be present; no "\tat ..." lines, no omitted frames.
        assertThat(result.length, is(1));
        assertThat(result[0], is(Exception.class.getName() + ": empty"));
    }

    @Test
    public void testConvert_NullMessageAndCause() throws Exception {
        Throwable t = new RuntimeException();
        t.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("Z","z","Z.java",100)
        });

        String[] result = ThrowableToStringArray.convert(t);

        // First line should contain only the class name (no colon)
        assertThat(result[0], is(RuntimeException.class.getName()));
        assertThat(result[1], is("\tat Z.z(Z.java:100)"));
    }
}
