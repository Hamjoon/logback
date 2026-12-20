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
        // Mock a Context – the actual implementation is not needed for this test.
        Context mockContext = Mockito.mock(Context.class);

        // Pattern that contains an integer token (%i) – should return true.
        FileNamePattern withIntToken = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", mockContext);
        assertTrue("Pattern with %i should report having an integer token converter",
                withIntToken.hasIntegerTokenCOnverter());

        // Pattern that does NOT contain an integer token – should return false.
        FileNamePattern withoutIntToken = new FileNamePattern("log-%d{yyyy-MM-dd}.log", mockContext);
        assertFalse("Pattern without %i should report not having an integer token converter",
                withoutIntToken.hasIntegerTokenCOnverter());
    }
}
