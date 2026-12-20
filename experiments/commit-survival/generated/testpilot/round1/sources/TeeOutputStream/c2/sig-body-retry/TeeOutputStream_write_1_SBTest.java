package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.PrintStream;

public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // Scenario 1: target PrintStream is non‑null
        PrintStream mockPS = mock(PrintStream.class);
        TeeOutputStream tee1 = new TeeOutputStream(mockPS);

        int byteValue = 'A'; // 65
        tee1.write(byteValue);

        // Verify that the byte was written to the internal buffer
        byte[] copy1 = tee1.getCopy();               // internal ByteArrayOutputStream snapshot
        assertEquals(1, copy1.length);
        assertEquals(byteValue, copy1[0] & 0xFF);

        // Verify that the byte was forwarded to the target PrintStream
        verify(mockPS, times(1)).write(byteValue);
        verifyNoMoreInteractions(mockPS);

        // Scenario 2: target PrintStream is null
        TeeOutputStream tee2 = new TeeOutputStream(null);

        tee2.write(byteValue);

        // Verify that the byte was written only to the internal buffer
        byte[] copy2 = tee2.getCopy();
        assertEquals(1, copy2.length);
        assertEquals(byteValue, copy2[0] & 0xFF);
        // No exception should be thrown and nothing else to verify
    }
}
