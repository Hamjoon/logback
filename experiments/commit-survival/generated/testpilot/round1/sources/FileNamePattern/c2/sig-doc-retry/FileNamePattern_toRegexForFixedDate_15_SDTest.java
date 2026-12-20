package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class FileNamePattern_toRegexForFixedDate_15_SDTest {

    @Test
    public void testToRegexForFixedDate() {
        // given
        String patternStr = "log-%d{yyyy-MM-dd}.%i.log";
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern(patternStr, context);

        // a known instant (UTC) that will be formatted by the %d conversion
        Instant instant = Instant.parse("2022-12-31T00:00:00Z");

        // when
        String regex = fileNamePattern.toRegexForFixedDate(instant);

        // then
        // Expected regex:
        //   literal "log-"
        //   fixed date "2022-12-31"
        //   literal "."
        //   index placeholder becomes a capturing group for one or more digits
        //   literal ".log"
        // The implementation of toRegexForFixedDate does not escape the literal '.' characters,
        // therefore the expected pattern reflects that behaviour.
        String expected = "log-2022-12-31.(\\d+).log";
        assertEquals("The generated regex does not match the expected pattern.", expected, regex);
    }
}
