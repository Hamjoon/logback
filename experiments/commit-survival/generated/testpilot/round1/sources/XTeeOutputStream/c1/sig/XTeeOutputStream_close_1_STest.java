package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create two mocked OutputStreams
        OutputStream out1 = Mockito.mock(OutputStream.class);
        OutputStream out2 = Mockito.mock(OutputStream.class);

        // Act: create the XTeeOutputStream and close it
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);
        xtee.close();

        // Assert: both underlying streams must have been closed exactly once
        Mockito.verify(out1, Mockito.times(1)).close();
        Mockito.verify(out2, Mockito.times(1)).close();
    }
}
