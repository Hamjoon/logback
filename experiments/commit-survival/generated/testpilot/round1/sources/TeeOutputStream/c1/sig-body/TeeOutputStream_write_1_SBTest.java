package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // ----- Scenario 1: target PrintStream is non‑null -----
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        PrintStream mockPrintStream = Mockito.mock(PrintStream.class);
        TeeOutputStream tee1 = new TeeOutputStream(baos1, mockPrintStream);

        int testByte = 'A'; // 65
        tee1.write(testByte);

        // Verify that the byte was written to the internal ByteArrayOutputStream
        byte[] result1 = baos1.toByteArray();
        assertThat("ByteArrayOutputStream should contain exactly one byte", result1, arrayWithSize(1));
        assertEquals("Byte written to baos should match the input", (byte) testByte, result1[0]);

        // Verify that the byte was also written to the target PrintStream
        Mockito.verify(mockPrintStream, Mockito.times(1)).write(testByte);

        // ----- Scenario 2: target PrintStream is null -----
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        TeeOutputStream tee2 = new TeeOutputStream(baos2, null);

        tee2.write(testByte);

        // Verify that the byte was written only to the internal ByteArrayOutputStream
        byte[] result2 = baos2.toByteArray();
        assertThat("ByteArrayOutputStream should contain exactly one byte when target is null", result2, arrayWithSize(1));
        assertEquals("Byte written to baos should match the input even when target is null", (byte) testByte, result2[0]);
        // No interaction to verify for a null target – just ensure no exception was thrown
    }
}
