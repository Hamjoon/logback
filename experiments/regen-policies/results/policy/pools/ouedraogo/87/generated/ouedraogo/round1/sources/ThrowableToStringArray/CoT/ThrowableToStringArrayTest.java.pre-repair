/**
 * JUnit 4 test cases for {@link ch.qos.logback.core.helpers.ThrowableToStringArray}.
 *
 * The test suite follows the steps requested:
 * 1. List all public methods of the class.
 * 2. Provide a basic test for each public method.
 * 3. Identify edge‑cases and exception‑handling scenarios.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test file.
 *
 * Public methods of {@code ThrowableToStringArray}:
 * <pre>
 *   public static String[] convert(Throwable t)
 * </pre>
 *
 * All other methods are private helpers and are exercised indirectly via {@code convert}.
 */
package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableToStringArrayTest {

    /**
     * Basic test: a simple exception with a non‑null message.
     * Verifies that the first line contains the class name and the message,
     * and that at least one stack‑trace element is present.
     */
    @Test
    public void testConvert_SimpleException() {
        Exception e = new Exception("simple message");
        String[] result = ThrowableToStringArray.convert(e);

        assertNotNull("Result must not be null", result);
        assertTrue("Result must contain at least two elements (first line + one stack element)",
                result.length >= 2);

        // first line – no prefix because there is no parent
        assertEquals("java.lang.Exception: simple message", result[0]);

        // subsequent lines start with a tab and "at"
        for (int i = 1; i < result.length; i++) {
            assertTrue("Stack element should start with a tab and 'at'",
                    result[i].startsWith("\tat "));
        }
    }

    /**
     * Edge case: exception with a {@code null} message.
     * The colon and message part must be omitted.
     */
    @Test
    public void testConvert_NullMessage() {
        Exception e = new Exception(); // message == null
        String[] result = ThrowableToStringArray.convert(e);

        assertNotNull(result);
        assertTrue(result.length >= 1);
        assertEquals("java.lang.Exception", result[0]); // no ": null"
    }

    /**
     * Edge case: {@code null} throwable passed to {@code convert}.
     * Expected behaviour is a {@link NullPointerException} because the implementation
     * dereferences the argument without a guard.
     */
    @Test(expected = NullPointerException.class)
    public void testConvert_NullThrowable() {
        ThrowableToStringArray.convert(null);
    }

    /**
     * Basic test with a cause chain (no overlapping frames).
     * Checks that the “caused by” prefix is added for the cause and that the order
     * of the lines respects the algorithm.
     */
    @Test
    public void testConvert_WithCause_NoCommonFrames() {
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        RuntimeException outer = new RuntimeException("outer exception", cause);

        String[] result = ThrowableToStringArray.convert(outer);

        assertNotNull(result);
        assertTrue(result.length > 2);

        // first line – outer exception, no prefix
        assertEquals("java.lang.RuntimeException: outer exception", result[0]);

        // locate the line that starts with the caused‑by prefix
        String expectedPrefix = CoreConstants.CAUSED_BY + "java.lang.IllegalArgumentException: inner cause";
        boolean foundCausedBy = false;
        for (String line : result) {
            if (line.equals(expectedPrefix)) {
                foundCausedBy = true;
                break;
            }
        }
        assertTrue("Result must contain a line prefixed with CoreConstants.CAUSED_BY", foundCausedBy);
    }

    /**
     * Edge case: exception with an empty stack trace.
     * Only the first line should be present, no “\tat …” lines and no common‑frame line.
     */
    @Test
    public void testConvert_EmptyStackTrace() {
        Exception e = new Exception("empty stack");
        e.setStackTrace(new StackTraceElement[0]); // clear stack trace

        String[] result = ThrowableToStringArray.convert(e);

        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals("java.lang.Exception: empty stack", result[0]);
    }

    /**
     * Complex scenario: outer exception and its cause share common stack frames.
     * The test builds artificial stack traces so that the last two frames are identical.
     * Expected outcome:
     *   – after the outer’s unique frames, a “… n common frames omitted” line appears.
     *   – the cause’s output contains its unique frames followed by the same omission line.
     */
    @Test
    public void testConvert_WithCommonFrames() {
        // common frames (shared at the end of both stack traces)
        StackTraceElement common1 = new StackTraceElement("CommonClass", "commonMethod1", "CommonClass.java", 10);
        StackTraceElement common2 = new StackTraceElement("CommonClass", "commonMethod2", "CommonClass.java", 20);
        StackTraceElement[] commonFrames = new StackTraceElement[] { common1, common2 };

        // outer unique frame
        StackTraceElement outerUnique = new StackTraceElement("OuterClass", "outerMethod", "OuterClass.java", 30);
        StackTraceElement[] outerStack = new StackTraceElement[] { outerUnique, common1, common2 };

        // cause unique frame
        StackTraceElement causeUnique = new StackTraceElement("CauseClass", "causeMethod", "CauseClass.java", 40);
        StackTraceElement[] causeStack = new StackTraceElement[] { causeUnique, common1, common2 };

        // Build the throwable chain
        Exception cause = new Exception("cause message");
        cause.setStackTrace(causeStack);

        Exception outer = new Exception("outer message", cause);
        outer.setStackTrace(outerStack);

        String[] result = ThrowableToStringArray.convert(outer);

        // Verify structure
        assertNotNull(result);
        // Expected lines:
        // 0: outer first line
        // 1: "\tat " + outerUnique
        // 2: "\t... 2 common frames omitted"
        // 3: caused‑by line for cause
        // 4: "\tat " + causeUnique
        // 5: "\t... 2 common frames omitted"
        assertEquals("java.lang.Exception: outer message", result[0]);

        // outer unique stack element
        assertEquals("\tat " + outerUnique.toString(), result[1]);

        // omission line for outer
        assertEquals("\t... 2 common frames omitted", result[2]);

        // caused‑by line for cause
        String expectedCausedBy = CoreConstants.CAUSED_BY + "java.lang.Exception: cause message";
        assertEquals(expectedCausedBy, result[3]);

        // cause unique stack element
        assertEquals("\tat " + causeUnique.toString(), result[4]);

        // omission line for cause
        assertEquals("\t... 2 common frames omitted", result[5]);

        // No extra lines
        assertEquals(6, result.length);
    }

    /**
     * Edge case: cause is {@code null}. Although the public API never passes a null
     * cause directly, we verify that the algorithm behaves correctly when an
     * exception has no cause (i.e., the recursion terminates gracefully).
     */
    @Test
    public void testConvert_NoCause() {
        Exception e = new Exception("no cause");
        String[] result = ThrowableToStringArray.convert(e);

        assertNotNull(result);
        // First line must be present and there must be no "Caused by" line.
        assertEquals("java.lang.Exception: no cause", result[0]);

        for (int i = 1; i < result.length; i++) {
            assertFalse("No line should start with the caused‑by prefix when there is no cause",
                    result[i].startsWith(CoreConstants.CAUSED_BY));
        }
    }
}
