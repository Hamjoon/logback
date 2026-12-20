package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_STest {

    @Test
    public void testToRegex() {
        // mock a Context – the implementation does not use it for the regex conversion
        Context ctx = Mockito.mock(Context.class);

        // 1. Simple literal pattern – the dot does not need to be escaped in the resulting regex
        FileNamePattern literalPattern = new FileNamePattern("simple.log", ctx);
        String literalRegex = literalPattern.toRegex();
        assertEquals("simple.log", literalRegex);

        // 2. Pattern containing a date conversion – the date format should be turned into a digit regex
        FileNamePattern datePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", ctx);
        String dateRegex = datePattern.toRegex();
        // Expected: "log-" + four digits + "-" + two digits + "-" + two digits + ".log"
        assertEquals("log-\\d{4}-\\d{2}-\\d{2}\\.log", dateRegex);
    }
}
