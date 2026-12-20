package ch.qos.logback.core.helpers;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import java.util.concurrent.ExecutionException;

class ThrowableToStringArray_convert_Test {

    private StringWriter sw;

    private PrintWriter pw;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh StringWriter/PrintWriter pair for each test
        sw = new StringWriter();
        pw = new PrintWriter(sw);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the writer is flushed and closed after each test
        pw.flush();
        pw.close();
    }

    /**
     * Helper that compares the string array produced by {@code ThrowableToStringArray.convert}
     * with the standard {@code Throwable.printStackTrace} output.
     */
    private void verify(Throwable t) {
        // Capture the standard stack‑trace representation
        t.printStackTrace(pw);
        // make sure everything is written to the StringWriter
        pw.flush();
        // Convert the throwable using the method under test
        String[] converted = ThrowableToStringArray.convert(t);
        // Re‑assemble the array into a single string (adding the line separator after each line)
        StringBuilder sb = new StringBuilder();
        for (String line : converted) {
            sb.append(line);
            sb.append(CoreConstants.LINE_SEPARATOR);
        }
        // The JDK prints "Caused by: ..." and may replace repeated frames with
        // " ... N more".  The original test replaces the phrase "common frames omitted"
        // with "more" to keep the comparison stable across JDK versions.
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
        // first element must be the exception's toString()
        assertEquals(e.toString(), result[0], "First element should be exception's toString()");
        // there must be at least one stack‑trace line after the header
        assertTrue(result.length >= 2, "Array length should be >= 2");
        // every subsequent line must start with "\tat "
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
        // ExecutionException does not have a public constructor taking a String,
        // so we create it with a cause that carries the desired message.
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
        // explicit empty trace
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
        // create circular reference: a's cause is b
        a.initCause(b);
        // The method should either throw an IllegalStateException (or similar) or return
        // a result that contains a circular‑reference marker. We accept both.
        try {
            String[] result = ThrowableToStringArray.convert(a);
            // If we get here, ensure we did not loop forever and that a marker is present.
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
        // suppressed's cause points back to outer, forming a cycle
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
        // make the cause refer to itself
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
