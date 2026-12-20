package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.PrintStream;
import java.io.IOException;

/**
 * Tests for {@link TeeOutputStream#write(int)}.
 */
public class TeeOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: create two mock PrintStreams (the constructor of TeeOutputStream expects PrintStream)
        PrintStream out1 = Mockito.mock(PrintStream.class);
        PrintStream out2 = Mockito.mock(PrintStream.class);

        // Create the TeeOutputStream that forwards to both mocks
        TeeOutputStream tee = new TeeOutputStream(out1, out2);

        // Act: write a single byte value
        int byteValue = 0xAB; // 171 decimal, within 0‑255 range
        tee.write(byteValue);

        // Assert: each underlying stream received exactly one write with the same value
        Mockito.verify(out1, Mockito.times(1)).write(byteValue);
        Mockito.verify(out2, Mockito.times(1)).write(byteValue);

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(out1, out2);
    }
}
