package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class XTeeOutputStream_close_1_SBTest {

    @Test
    public void testClose() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange: create two mocked OutputStreams
        OutputStream out1 = mock(OutputStream.class);
        OutputStream out2 = mock(OutputStream.class);

        // The XTeeOutputStream constructor expects a PrintStream.
        // Wrap the first mocked OutputStream in a PrintStream.
        PrintStream primary = new PrintStream(out1);

        // Create the XTeeOutputStream with the primary PrintStream.
        XTeeOutputStream xtee = new XTeeOutputStream(primary);

        // Add the second stream to the tee.
        xtee.addOutputStream(out2);

        // Act: close the XTeeOutputStream
        xtee.close();

        // Assert: both underlying streams must have been closed
        verify(out1, times(1)).close();
        verify(out2, times(1)).close();

        // Assert: the private 'closed' flag must be true after close()
        Field closedField = XTeeOutputStream.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        boolean closed = (Boolean) closedField.get(xtee);
        assertTrue("XTeeOutputStream should report closed = true after close()", closed);
    }
}
