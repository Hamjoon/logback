package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import java.io.OutputStream;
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

        // XTeeOutputStream delegates to TeeOutputStream; use the constructor that accepts two streams
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);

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
