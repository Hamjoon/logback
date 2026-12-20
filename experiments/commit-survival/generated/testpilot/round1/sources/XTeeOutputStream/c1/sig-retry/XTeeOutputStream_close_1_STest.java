package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mocked OutputStream and wrap it in a PrintStream
        OutputStream mockedOut = Mockito.mock(OutputStream.class);
        PrintStream printStream = new PrintStream(mockedOut);

        // Act: create the XTeeOutputStream with the PrintStream and close it
        XTeeOutputStream xtee = new XTeeOutputStream(printStream);
        xtee.close();

        // Assert: the underlying OutputStream must have been closed exactly once
        Mockito.verify(mockedOut, Mockito.times(1)).close();
    }
}
