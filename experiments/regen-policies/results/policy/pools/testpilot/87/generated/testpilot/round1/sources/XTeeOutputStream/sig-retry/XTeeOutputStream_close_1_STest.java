package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.PrintStream;
import java.io.IOException;

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Mock the two PrintStream instances that XTeeOutputStream expects
        PrintStream out1 = Mockito.mock(PrintStream.class);
        PrintStream out2 = Mockito.mock(PrintStream.class);

        // Create the XTeeOutputStream with the mocked PrintStreams
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);

        // Close the XTeeOutputStream – according to the contract only the first
        // stream should be closed.
        xtee.close();

        // Verify that the first stream was closed and the second one was not.
        Mockito.verify(out1).close();
        Mockito.verify(out2, Mockito.never()).close();
    }
}
