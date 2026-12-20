package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#hasIntegerTokenCOnverter()}.
 */
public class FileNamePattern_hasIntegerTokenCOnverter_8_STest {

    @Test
    public void testHasIntegerTokenCOnverter() {
        // Create a mock Context – the FileNamePattern only needs it for internal parsing,
        // we do not rely on any real Context behaviour in this test.
        Context mockContext = Mockito.mock(Context.class);

        // Pattern that contains the integer token %i – should return true.
        FileNamePattern patternWithInt = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", mockContext);
        assertTrue("Pattern with %i should report having an integer token converter",
                patternWithInt.hasIntegerTokenCOnverter());

        // Pattern that does NOT contain the integer token – should return false.
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.log", mockContext);
        assertFalse("Pattern without %i should report not having an integer token converter",
                patternWithoutInt.hasIntegerTokenCOnverter());

        // Additional sanity check: a pattern with %i embedded in literal text should still be detected.
        FileNamePattern patternEmbedded = new FileNamePattern("archive-%i-%d{yyyyMMdd}.zip", mockContext);
        assertTrue("Pattern with embedded %i should report having an integer token converter",
                patternEmbedded.hasIntegerTokenCOnverter());
    }
}
