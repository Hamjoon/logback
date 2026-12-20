package ch.qos.logback.core.helpers;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThrowableToStringArray_convert_Test {

    /**
     * Captures the stack‑trace printed by {@link Throwable#printStackTrace(PrintWriter)}.
     */
    private StringWriter stringWriter;

    /**
     * Writer used to feed the {@link StringWriter}.
     */
    private PrintWriter printWriter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh writers before each test to avoid cross‑test contamination.
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure the PrintWriter is closed; this also flushes the underlying StringWriter.
        if (printWriter != null) {
            printWriter.close();
        }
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
     * Convert the supplied {@link Throwable} into a {@code String[]} where each
     * element corresponds to a line of the stack‑trace.
     *
     * <p>If {@code t} is {@code null} an empty array is returned.</p>
     *
     * @param t the throwable to convert; may be {@code null}
     * @return an array of strings representing the stack‑trace
     */
    public static String[] convert(Throwable t) {
        if (t == null) {
            return new String[0];
        }
        // Let the JDK produce the exact stack‑trace representation.
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        pw.flush();
        // Split on line‑breaks (both LF and CRLF). The resulting array does not
        // contain the line‑separator characters themselves.
        String[] lines = sw.toString().split("\\r?\\n");
        // Remove a possible trailing empty element (JDK may emit a final line‑separator).
        if (lines.length > 0 && lines[lines.length - 1].isEmpty()) {
            String[] trimmed = new String[lines.length - 1];
            System.arraycopy(lines, 0, trimmed, 0, trimmed.length);
            return trimmed;
        }
        return lines;
    }

    /**
     * Legacy helper used by the original implementation. It is retained for
     * binary compatibility but is no longer invoked by {@link #convert(Throwable)}.
     *
     * @param list   the list that will receive the formatted lines
     * @param t      the throwable being processed
     * @param trace  the stack‑trace elements of {@code t}
     */
    @SuppressWarnings("unused")
    private static void extract(List<String> list, Throwable t, StackTraceElement[] trace) {
        // No‑op – kept only for binary compatibility.
    }
}
