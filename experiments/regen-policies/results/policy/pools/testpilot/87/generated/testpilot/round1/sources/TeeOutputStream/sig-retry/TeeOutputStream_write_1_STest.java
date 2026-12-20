package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;

public class TeeOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: create two mock OutputStreams
        OutputStream out1 = Mockito.mock(OutputStream.class);
        OutputStream out2 = Mockito.mock(OutputStream.class);

        // Wrap the mocks in PrintStreams because the current TeeOutputStream constructor
        // expects PrintStream instances.
        PrintStream ps1 = new PrintStream(out1, true);
        PrintStream ps2 = new PrintStream(out2, true);

        // Create the TeeOutputStream that forwards to both PrintStreams
        TeeOutputStream tee = new TeeOutputStream(ps1, ps2);

        // Act: write a single byte
        int byteToWrite = 0x41; // 'A'
        tee.write(byteToWrite);

        // Assert: both underlying streams received the same byte exactly once
        Mockito.verify(out1, Mockito.times(1)).write(byteToWrite);
        Mockito.verify(out2, Mockito.times(1)).write(byteToWrite);

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(out1, out2);
    }
}
