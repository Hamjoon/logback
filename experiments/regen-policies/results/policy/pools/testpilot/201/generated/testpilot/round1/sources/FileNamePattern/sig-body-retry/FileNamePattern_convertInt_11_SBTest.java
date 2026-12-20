package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertInt_11_SBTest {

    @Test
    public void testConvertInt() {
        // Arrange: create a simple context required by FileNamePattern
        Context context = new ContextBase();

        // Case 1: pattern without padding – expect the integer inserted into the pattern
        FileNamePattern patternNoPad = new FileNamePattern("log-%i.log", context);
        String resultNoPad = patternNoPad.convertInt(7);
        assertEquals("log-7.log", resultNoPad);

        // Case 2: pattern with zero‑padding of width 3 – expect left‑padded result
        FileNamePattern patternPad = new FileNamePattern("log-%i{000}.log", context);
        String resultPad = patternPad.convertInt(7);
        assertEquals("log-007.log", resultPad);
    }
}
