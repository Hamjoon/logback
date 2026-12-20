package ch.qos.logback.core.helpers;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

class ThrowableToStringArray_convert_Test {

    /**
     * Captures the stack‑trace printed by {@link Throwable#printStackTrace(PrintWriter)}.
     */
//     private StringWriter sw;

    /**
     * Writer used to feed the captured stack‑trace to {@link StringWriter}.
     */
//     private PrintWriter pw;

    private static final String INDENT = "\t";

    private static final String SUPPRESSED_PREFIX = "Suppressed: ";

    private static final String CAUSED_BY_PREFIX = "Caused by: ";

//     @BeforeEach
    void setupBeforeEach() {
        // Create fresh writers for each test to avoid cross‑test contamination.
//         sw = new StringWriter();
//         pw = new PrintWriter(sw);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the PrintWriter; StringWriter does not need explicit closing.
        pw.close();
    }

    /**
     * Verifies that {@link ThrowableToStringArray#convert(Throwable)} produces
     * a string array that, when concatenated with line separators, matches
     * the standard {@link Throwable#printStackTrace(PrintWriter)} output.
     *
     * @param t the throwable to be converted and verified
     */
//     private void verify(Throwable t) {
//         // Produce the canonical stack‑trace string.
//         t.printStackTrace(pw);
//         // ensure all data is written to the StringWriter
//         pw.flush();
//         // Convert the throwable using the method under test.
//         String[] array = ThrowableToStringArray.convert(t);
//         // Re‑assemble the array into a single string using the same line separator.
//         StringBuilder sb = new StringBuilder();
//         for (String line : array) {
//             sb.append(line);
//             sb.append(CoreConstants.LINE_SEPARATOR);
//         }
//         // The JDK may emit "... common frames omitted" for nested exceptions.
//         // The original test normalises this to "more" for a deterministic comparison.
//         String expected = sw.toString();
//         String actual = sb.toString().replace("common frames omitted", "more");
//         assertEquals(expected, actual);
//     }

    private void someMethod() throws Exception {
        throw new Exception("someMethod");
    }

    private void someOtherMethod() throws Exception {
        try {
            someMethod();
        } catch (Exception e) {
            throw new Exception("someOtherMethod", e);
        }
    }

    /**
     * Convert the supplied {@link Throwable} into an array of strings.
     *
     * @param t the throwable to convert; may be {@code null}
     * @return a non‑null array containing the formatted stack trace
     */
    public static String[] convert(Throwable t) {
        if (t == null) {
            return new String[0];
        }
        List<String> lines = new ArrayList<>();
        Set<Throwable> seen = new HashSet<>();
        // top‑level throwable: no prefix, stack lines are indented with a single tab
        extract(t, lines, seen, "", INDENT, null);
        return lines.toArray(new String[0]);
    }

    /**
     * Recursive helper that appends the formatted representation of {@code t}
     * (including its suppressed exceptions and its cause) to {@code out}.
     *
     * @param t            the throwable to format
     * @param out          accumulator for the resulting lines
     * @param seen         set used to detect cycles in the cause chain
     * @param firstPrefix  prefix for the first line (e.g. "", "Caused by: ", "\tSuppressed: ")
     * @param stackIndent  prefix for each stack‑trace element line (e.g. "\t", "\t\t")
     * @param parentTrace  the stack trace of the parent throwable; used to compute
     *                     common frames (may be {@code null})
     */
    private static void extract(Throwable t, List<String> out, Set<Throwable> seen, String firstPrefix, String stackIndent, StackTraceElement[] parentTrace) {
        // Cycle detection – stop processing if we have already seen this throwable.
        if (!seen.add(t)) {
            out.add("[Cyclic cause detected]");
            return;
        }
        // First line – may throw if t.toString() is broken; let it propagate.
        out.add(firstPrefix + t.toString());
        // Stack‑trace elements with common‑frame collapsing.
        StackTraceElement[] trace = t.getStackTrace();
        int commonFrames = (parentTrace == null) ? 0 : countCommonFrames(trace, parentTrace);
        int uniqueFrames = trace.length - commonFrames;
        for (int i = 0; i < uniqueFrames; i++) {
            out.add(stackIndent + "at " + trace[i].toString());
        }
        if (commonFrames > 0) {
            out.add(stackIndent + "... " + commonFrames + " more");
        }
        // Suppressed exceptions – each printed with an additional level of indentation.
        for (Throwable sup : t.getSuppressed()) {
            extract(sup, out, seen, stackIndent + SUPPRESSED_PREFIX, stackIndent + INDENT, trace);
        }
        // Cause – printed with the "Caused by: " prefix (no extra indentation).
        Throwable cause = t.getCause();
        if (cause != null) {
            extract(cause, out, seen, CAUSED_BY_PREFIX, INDENT, trace);
        }
    }

    /**
     * Count the number of identical stack‑trace elements starting from the end
     * of both arrays (i.e. common frames).
     */
    private static int countCommonFrames(StackTraceElement[] trace, StackTraceElement[] parent) {
        int i = trace.length - 1;
        int j = parent.length - 1;
        int count = 0;
        while (i >= 0 && j >= 0 && trace[i].equals(parent[j])) {
            count++;
            i--;
            j--;
        }
        return count;
    }

    /**
     * Returns the string representation of the throwable.  This method is
     * deliberately simple so that any exception thrown from {@code toString()}
     * propagates to the caller.
     */
    private static String formatFirstLine(Throwable t) {
        return t.toString();
    }

//     @Test
//     void smoke() {
//         Exception e = new Exception("smoke");
//         verify(e);
//     }

//     @Test
//     void nested() {
//         Exception wrapped = null;
//         try {
//             someMethod();
//         } catch (Exception e) {
//             wrapped = new Exception("wrapping", e);
//         }
//         assertNotNull(wrapped, "The nested exception should have been created");
//         verify(wrapped);
//     }

//     @Test
//     void multiNested() {
//         Exception wrapped = null;
//         try {
//             someOtherMethod();
//         } catch (Exception e) {
//             wrapped = new Exception("wrapping", e);
//         }
//         assertNotNull(wrapped, "The multi‑nested exception should have been created");
//         verify(wrapped);
//     }

    /**
     * 1️⃣ Null input must yield an empty array.
     */
//     @Test
//     void nullInput() {
//         String[] result = ThrowableToStringArray.convert(null);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(0, result.length, "Null input should produce an empty array");
//     }

    /**
     * 2️⃣ Simple exception with a handcrafted stack trace.
     */
//     @Test
//     void simpleException() {
//         Exception e = new Exception("simple");
//         e.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Foo", "methodA", "Foo.java", 10), new StackTraceElement("com.example.Bar", "methodB", "Bar.java", 20) });
//         String[] expected = new String[] { "java.lang.Exception: simple", "\tat com.example.Foo.methodA(Foo.java:10)", "\tat com.example.Bar.methodB(Bar.java:20)" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(e));
//     }

    /**
     * 3️⃣ Exception that has a cause – also checks common‑frame collapsing.
     */
//     @Test
//     void exceptionWithCause() {
//         Exception cause = new IllegalArgumentException("inner");
//         cause.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.CauseClass", "causeMethod", "CauseClass.java", 30), new StackTraceElement("com.example.Shared", "sharedMethod", "Shared.java", 40) });
//         Exception outer = new Exception("outer");
//         outer.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.OuterClass", "outerMethod", "OuterClass.java", 50), new StackTraceElement("com.example.Shared", "sharedMethod", "Shared.java", 40) });
//         outer.initCause(cause);
//         String[] expected = new String[] { "java.lang.Exception: outer", "\tat com.example.OuterClass.outerMethod(OuterClass.java:50)", "\tat com.example.Shared.sharedMethod(Shared.java:40)", "Caused by: java.lang.IllegalArgumentException: inner", "\tat com.example.CauseClass.causeMethod(CauseClass.java:30)", "\t... 1 more" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(outer));
//     }

    /**
     * 4️⃣ Exception with two suppressed exceptions.
     */
//     @Test
//     void exceptionWithSuppressed() {
//         Exception main = new Exception("main");
//         Exception sup1 = new RuntimeException("suppressed1");
//         Exception sup2 = new RuntimeException("suppressed2");
//         sup1.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Sup1", "run", "Sup1.java", 11) });
//         sup2.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Sup2", "run", "Sup2.java", 22) });
//         main.addSuppressed(sup1);
//         main.addSuppressed(sup2);
//         main.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Main", "execute", "Main.java", 33) });
//         String[] expected = new String[] { "java.lang.Exception: main", "\tat com.example.Main.execute(Main.java:33)", "\tSuppressed: java.lang.RuntimeException: suppressed1", "\t\tat com.example.Sup1.run(Sup1.java:11)", "\tSuppressed: java.lang.RuntimeException: suppressed2", "\t\tat com.example.Sup2.run(Sup2.java:22)" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(main));
//     }

    /**
     * 5️⃣ Exception that has both suppressed exceptions and a cause.
     */
//     @Test
//     void exceptionWithCauseAndSuppressed() {
//         Exception outer = new Exception("outer");
//         Exception cause = new IllegalStateException("cause");
//         Exception suppressed = new java.io.IOException("suppressed");
//         suppressed.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Sup", "run", "Sup.java", 99) });
//         outer.addSuppressed(suppressed);
//         cause.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Cause", "doIt", "Cause.java", 77) });
//         outer.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.Outer", "doWork", "Outer.java", 55) });
//         outer.initCause(cause);
//         String[] expected = new String[] { "java.lang.Exception: outer", "\tat com.example.Outer.doWork(Outer.java:55)", "\tSuppressed: java.io.IOException: suppressed", "\t\tat com.example.Sup.run(Sup.java:99)", "Caused by: java.lang.IllegalStateException: cause", "\tat com.example.Cause.doIt(Cause.java:77)" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(outer));
//     }

    /**
     * 6️⃣ Cycle in the cause chain must be detected and broken.
     */
//     @Test
//     void cyclicCause() {
//         Exception a = new Exception("A");
//         Exception b = new Exception("B");
//         a.initCause(b);
//         // create a cycle
//         b.initCause(a);
//         String[] expected = new String[] { "java.lang.Exception: A", "Caused by: java.lang.Exception: B", "[Cyclic cause detected]" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(a));
//     }

    /**
     * 7️⃣ Common‑frame collapsing between child and parent stack traces.
     */
//     @Test
//     void commonFramesCollapse() {
//         Exception parent = new Exception("parent");
//         parent.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.A", "m1", "A.java", 1), new StackTraceElement("com.example.B", "m2", "B.java", 2), new StackTraceElement("com.example.C", "m3", "C.java", 3) });
//         Exception child = new Exception("child");
//         child.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.example.X", "mx", "X.java", 10), new StackTraceElement("com.example.B", "m2", "B.java", 2), new StackTraceElement("com.example.C", "m3", "C.java", 3) });
//         child.initCause(parent);
//         String[] expected = new String[] { "java.lang.Exception: child", "\tat com.example.X.mx(X.java:10)", "\tat com.example.B.m2(B.java:2)", "\tat com.example.C.m3(C.java:3)", "Caused by: java.lang.Exception: parent", "\tat com.example.A.m1(A.java:1)", "\t... 2 more" };
//         assertArrayEquals(expected, ThrowableToStringArray.convert(child));
//     }

    /**
     * 8️⃣ If {@code Throwable.toString()} throws, the exception must propagate.
     */
//     @Test
//     void toStringException() {
//         Throwable broken = new Throwable() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("toString failure");
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ThrowableToStringArray.convert(broken));
//         assertEquals("toString failure", thrown.getMessage(), "The original RuntimeException from toString() should be propagated");
//     }
}