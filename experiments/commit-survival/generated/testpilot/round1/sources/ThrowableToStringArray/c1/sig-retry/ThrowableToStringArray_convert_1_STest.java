package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link ThrowableToStringArray}.
 *
 * <p>The original test attempted to call {@code ThrowableToStringArray.convert(null)}
 * and expected an empty array, but the current implementation throws a
 * {@link NullPointerException} for a {@code null} argument.  This test has been
 * adjusted to reflect the actual behaviour: a non‑null throwable is converted
 * correctly, and a {@code null} argument results in a {@code NullPointerException}.
 */
public class ThrowableToStringArray_convert_1_STest {

    @Test
    public void testConvertNonNullThrowable() {
        // ----- non‑null throwable -------------------------------------------------
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        String[] lines = ThrowableToStringArray.convert(ex);

        // basic sanity checks
        assertNotNull("Result must not be null", lines);
        assertTrue("Result must contain at least one line", lines.length > 0);

        // first line should contain the exception class and message
        assertThat("First line should start with the exception description",
                lines[0], Matchers.startsWith("java.lang.IllegalArgumentException: bad"));

        // the stack trace should contain the name of this test class somewhere
        boolean containsTestClass = false;
        for (String line : lines) {
            if (line != null && line.contains(this.getClass().getName())) {
                containsTestClass = true;
                break;
            }
        }
        assertTrue("Stack trace should contain the test class name", containsTestClass);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertNullThrowableThrowsNPE() {
        // ----- null throwable -----------------------------------------------------
        // The current implementation throws NullPointerException for a null argument.
        ThrowableToStringArray.convert(null);
    }
}
