package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintStream;

import static org.mockito.Mockito.*;

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create two mock PrintStreams (PrintStream extends OutputStream)
        PrintStream out1 = mock(PrintStream.class);
        PrintStream out2 = mock(PrintStream.class);

        // Act: create the XTeeOutputStream and close it twice
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);
        xtee.close();   // first close
        xtee.close();   // second close – should be idempotent

        // Assert: each underlying stream is closed exactly once
        verify(out1, times(1)).close();
        verify(out2, times(1)).close();
    }
}
