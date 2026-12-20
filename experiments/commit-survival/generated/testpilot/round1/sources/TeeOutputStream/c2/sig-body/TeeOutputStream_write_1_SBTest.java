package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import static org.mockito.Mockito.*;

public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // Scenario 1: target PrintStream is non‑null
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        PrintStream mockPS = Mockito.mock(PrintStream.class);
        TeeOutputStream tee1 = new TeeOutputStream(baos1, mockPS);

        int byteValue = 'A'; // 65
        tee1.write(byteValue);

        // Verify that the byte was written to the internal ByteArrayOutputStream
        assertEquals(1, baos1.size());
        assertEquals(byteValue, baos1.toByteArray()[0] & 0xFF);

        // Verify that the byte was forwarded to the target PrintStream
        verify(mockPS, times(1)).write(byteValue);
        verifyNoMoreInteractions(mockPS);

        // Scenario 2: target PrintStream is null
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        TeeOutputStream tee2 = new TeeOutputStream(baos2, null);

        tee2.write(byteValue);

        // Verify that the byte was written only to the internal ByteArrayOutputStream
        assertEquals(1, baos2.size());
        assertEquals(byteValue, baos2.toByteArray()[0] & 0xFF);
        // No exception should be thrown and nothing else to verify
    }
}
