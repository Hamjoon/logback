package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.io.PrintStream;

import static org.mockito.Mockito.*;

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mocked PrintStream for the primary stream
        // and a mocked OutputStream for the secondary stream.
        PrintStream primary = mock(PrintStream.class);
        OutputStream secondary = mock(OutputStream.class);

        // Act: create the XTeeOutputStream and close it.
        XTeeOutputStream xtee = new XTeeOutputStream(primary, secondary);
        xtee.close();

        // Assert: only the primary stream should be closed.
        verify(primary, times(1)).close();
        verify(secondary, never()).close();
    }
}
