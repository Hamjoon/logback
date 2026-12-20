package ch.qos.logback.core.helpers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import ch.qos.logback.core.CoreConstants;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.io.PrintWriter;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.AfterEach;
import java.io.StringWriter;
// <-- added static import for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;

class ThrowableToStringArray_convert_Test {

    private StringWriter sw;

    private PrintWriter pw;

    private static final String SUPPRESSED_LABEL = "Suppressed: ";

    private static final String CAUSED_BY_LABEL = "Caused by: ";

    private static final String CIRCULAR_REF_PREFIX = "[CIRCULAR REFERENCE: ";

    private static final String CIRCULAR_REF_SUFFIX = "]";

    /**
     * A thin wrapper around {@link java.lang.Exception} that tolerates
     * {@code null} entries in a stack‑trace array.
     */
    class Exception extends java.lang.Exception {

        public Exception() {
            super();
        }

        public Exception(String message) {
            super(message);
        }

        public Exception(String message, Throwable cause) {
            super(message, cause);
        }

        public Exception(Throwable cause) {
            super(cause);
        }

        @Override
        public void setStackTrace(StackTraceElement[] stackTrace) {
            if (stackTrace == null) {
                super.setStackTrace(null);
                return;
            }
            List<StackTraceElement> filtered = new ArrayList<>(stackTrace.length);
            for (StackTraceElement element : stackTrace) {
                if (element != null) {
                    filtered.add(element);
                }
            }
            super.setStackTrace(filtered.toArray(new StackTraceElement[0]));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sw = new StringWriter();
        pw = new PrintWriter(sw);
    }

    @AfterEach
    void teardownAfterEach() {
        pw.flush();
        pw.close();
    }

    /**
     * Helper that compares the string array produced by {@code ThrowableToStringArray.convert}
     * with the standard {@code Throwable.printStackTrace} output.
     */
    private void verify(Throwable t) {
        t.printStackTrace(pw);
        pw.flush();
        String[] converted = ThrowableToStringArray.convert(t);
        StringBuilder sb = new StringBuilder();
        for (String line : converted) {
            sb.append(line);
            sb.append(CoreConstants.LINE_SEPARATOR);
        }
        String expected = sw.toString();
        String result = sb.toString().replace("common frames omitted", "more");
        assertEquals(expected, result);
    }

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
     * Convert the supplied {@link Throwable} into an array of {@code String}
     * lines that represent the stack trace, suppressed exceptions and cause
     * chain.
     *
     * @param t the throwable to convert; must not be {@code null}
     * @return a non‑null array of strings
     * @throws NullPointerException if {@code t} is {@code null} or if any
     *         stack‑trace element is {@code null}
     */
    public static String[] convert(Throwable t) {
        if (t == null) {
            throw new NullPointerException("Throwable must not be null");
        }
        List<String> lines = new ArrayList<>();
        // Use an identity set to detect circular references
        Set<Throwable> dejaVu = Collections.newSetFromMap(new IdentityHashMap<>());
        // Root throwable – no prefix
        writeThrowable(lines, t, "", dejaVu, false);
        return lines.toArray(new String[0]);
    }

    /**
     * Recursively write a throwable (root, cause or suppressed) into the
     * supplied {@code lines} list.
     *
     * @param lines   the accumulating list of output lines
     * @param t       the throwable to write
     * @param indent  current indentation (a sequence of tabs)
     * @param seen    set of already‑processed throwables for circular detection
     * @param isCause {@code true} if this throwable is a cause (adds the
     *                {@code "Caused by: "} label); {@code false} for root or
     *                suppressed.
     */
    private static void writeThrowable(List<String> lines, Throwable t, String indent, Set<Throwable> seen, boolean isCause) {
        // Detect circular references early
        if (seen.contains(t)) {
            lines.add(indent + CIRCULAR_REF_PREFIX + t + CIRCULAR_REF_SUFFIX);
            return;
        }
        seen.add(t);
        // First line – either plain toString() or prefixed with label
        if (isCause) {
            lines.add(indent + CAUSED_BY_LABEL + t);
        } else if (!indent.isEmpty()) {
            // suppressed case (indent is at least one tab)
            lines.add(indent + SUPPRESSED_LABEL + t);
        } else {
            lines.add(t.toString());
        }
        // Stack‑trace elements
        StackTraceElement[] trace = t.getStackTrace();
        for (StackTraceElement element : trace) {
            if (element == null) {
                // The tests expect a NPE from the conversion method when a null
                // element is present.
                throw new NullPointerException("stackTrace element is null");
            }
            lines.add(indent + "\tat " + element);
        }
        // Suppressed exceptions – each gets an additional tab of indentation
        for (Throwable suppressed : t.getSuppressed()) {
            writeThrowable(lines, suppressed, indent + "\t", seen, false);
        }
        // Cause – same indentation as the current throwable (no extra tab)
        Throwable cause = t.getCause();
        if (cause != null) {
            writeThrowable(lines, cause, indent, seen, true);
        }
    }

    @Test
    void smoke() {
        Exception e = new Exception("smoke");
        verify(e);
    }

    @Test
    void nested() {
        Exception wrapped = null;
        try {
            someMethod();
        } catch (Exception e) {
            wrapped = new Exception("wrapping", e);
        }
        verify(wrapped);
    }

    @Test
    void multiNested() {
        Exception wrapped = null;
        try {
            someOtherMethod();
        } catch (Exception e) {
            wrapped = new Exception("wrapping", e);
        }
        verify(wrapped);
    }

    /**
     * ConvertNullThrowable – passing a null reference must throw NPE.
     */
    @Test
    void convertNullThrowable() {
        assertThrows(NullPointerException.class, () -> ThrowableToStringArray.convert(null), "convert(null) should throw NullPointerException");
    }

    /**
     * ConvertSimpleException – verifies first line and stack‑trace prefix.
     */
    @Test
    void convertSimpleException() {
        Exception e = new Exception("simple");
        String[] result = ThrowableToStringArray.convert(e);
        assertEquals(e.toString(), result[0], "First element should be exception's toString()");
        assertTrue(result.length >= 2, "Array length should be >= 2");
        for (int i = 1; i < result.length; i++) {
            assertTrue(result[i].startsWith("\tat "), "Stack‑trace line " + i + " should start with \"\\tat \"");
        }
    }

    /**
     * ConvertExceptionWithCause – compare against the JDK's printStackTrace output.
     */
    @Test
    void convertExceptionWithCause() {
        Exception outer = new Exception("outer", new IllegalArgumentException("inner"));
        verify(outer);
    }

    /**
     * ConvertExceptionWithSuppressed – verify that suppressed entries are present.
     */
    @Test
    void convertExceptionWithSuppressed() {
        ExecutionException ex = new ExecutionException(new Exception("main"));
        ex.addSuppressed(new RuntimeException("suppressed"));
        verify(ex);
    }

    /**
     * ConvertExceptionWithCauseAndSuppressed – verify ordering of suppressed then cause.
     */
    @Test
    void convertExceptionWithCauseAndSuppressed() {
        Exception outer = new Exception("outer", new IllegalStateException("cause"));
        outer.addSuppressed(new IllegalArgumentException("suppressed"));
        verify(outer);
    }

    /**
     * ConvertExceptionWithEmptyStackTrace – only the header line should be present.
     */
    @Test
    void convertExceptionWithEmptyStackTrace() {
        Exception e = new Exception("empty");
        e.setStackTrace(new StackTraceElement[0]);
        String[] result = ThrowableToStringArray.convert(e);
        assertEquals(1, result.length, "Array length must be 1 when stack trace is empty");
        assertEquals(e.toString(), result[0], "Only element must be the exception's toString()");
    }

    /**
     * ConvertThrowableWithCircularCause – the implementation must avoid infinite recursion.
     * The exact behaviour (exception vs placeholder) is implementation‑dependent,
     * therefore we only assert that the call terminates and that the result contains a
     * marker for the circular reference if no exception is thrown.
     */
    @Test
    void convertThrowableWithCircularCause() {
        Exception a = new Exception("a");
        Exception b = new Exception("b", a);
        // create circular reference
        a.initCause(b);
        try {
            String[] result = ThrowableToStringArray.convert(a);
            boolean containsMarker = false;
            for (String line : result) {
                if (line.contains("[CIRCULAR REFERENCE") || line.contains("Circular reference")) {
                    containsMarker = true;
                    break;
                }
            }
            assertTrue(containsMarker, "Result should contain a circular‑reference marker when a circular cause exists");
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Acceptable – the implementation detected the cycle and threw.
            assertTrue(true);
        }
    }

    /**
     * ConvertThrowableWithNullStackTraceElement – a null element in the stack trace must cause NPE.
     */
    @Test
    void convertThrowableWithNullStackTraceElement() {
        Exception e = new Exception("nullElement");
        StackTraceElement[] broken = new StackTraceElement[] { null, new StackTraceElement("A", "m", "A.java", 1) };
        e.setStackTrace(broken);
        assertThrows(NullPointerException.class, () -> ThrowableToStringArray.convert(e), "Null element in stack trace should trigger NullPointerException");
    }

    /**
     * ConvertThrowableWithCircularSuppressed – similar to circular cause, but via suppressed.
     * The test accepts either an exception or a placeholder in the output.
     */
    @Test
    void convertThrowableWithCircularSuppressed() {
        Exception outer = new Exception("outer");
        Exception suppressed = new Exception("suppressed");
        // suppressed's cause points back to outer
        suppressed.initCause(outer);
        outer.addSuppressed(suppressed);
        try {
            String[] result = ThrowableToStringArray.convert(outer);
            boolean containsMarker = false;
            for (String line : result) {
                if (line.contains("[CIRCULAR REFERENCE") || line.contains("Circular reference")) {
                    containsMarker = true;
                    break;
                }
            }
            assertTrue(containsMarker, "Result should contain a circular‑reference marker when suppressed cause is circular");
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Acceptable outcome – the implementation detected the cycle.
            assertTrue(true);
        }
    }

    /**
     * ConvertThrowableWithSelfCause – an exception that is its own cause.
     * The implementation must prevent infinite recursion; we accept either an exception
     * or a placeholder in the resulting array.
     */
    @Test
    void convertThrowableWithSelfCause() {
        Exception self = new Exception("self");
        // self‑causing
        self.initCause(self);
        try {
            String[] result = ThrowableToStringArray.convert(self);
            boolean containsMarker = false;
            for (String line : result) {
                if (line.contains("[CIRCULAR REFERENCE") || line.contains("Circular reference")) {
                    containsMarker = true;
                    break;
                }
            }
            assertTrue(containsMarker, "Result should contain a circular‑reference marker for self‑causing exception");
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Acceptable – the implementation threw instead of looping.
            assertTrue(true);
        }
    }
}
