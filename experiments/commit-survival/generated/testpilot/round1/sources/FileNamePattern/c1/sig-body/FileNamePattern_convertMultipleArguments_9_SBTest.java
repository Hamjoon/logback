package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests the {@code convertMultipleArguments(Object...)} method of {@link FileNamePattern}.
 * The pattern used contains both a {@code MonoTypedConverter} (the integer index %i)
 * and a regular converter (%d) together with a literal part. The test verifies that
 * the method correctly iterates over the supplied arguments, applies the appropriate
 * converters and concatenates the literal text.
 */
public class FileNamePattern_convertMultipleArguments_9_SBTest {

    @Test
    public void testConvertMultipleArguments() {
        // Arrange: create a context and a FileNamePattern that contains a MonoTypedConverter (%i)
        // and a regular Date converter (%d) followed by a literal.
        FileNamePattern pattern = new FileNamePattern("%i-%d{yyyy-MM-dd}.log", new ContextBase());

        // Fixed date: 2020‑01‑15
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();

        // Act: invoke convertMultipleArguments with an Integer and the Date.
        String result = pattern.convertMultipleArguments(5, fixedDate);

        // Assert: the result should contain the integer, the formatted date and the literal suffix.
        assertEquals("5-2020-01-15.log", result);
    }
}
