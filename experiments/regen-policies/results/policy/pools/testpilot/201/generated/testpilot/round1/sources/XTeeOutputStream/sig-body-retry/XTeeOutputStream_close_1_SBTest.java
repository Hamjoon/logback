package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link XTeeOutputStream#close()} method.
 */
public class XTeeOutputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock OutputStream that will be wrapped by a PrintStream
        OutputStream mockOut1 = Mockito.mock(OutputStream.class);
        PrintStream mockPrintStream = new PrintStream(mockOut1);

        // Create a second mock OutputStream
        OutputStream mockOut2 = Mockito.mock(OutputStream.class);

        // Create the XTeeOutputStream under test (constructor expects a PrintStream and an OutputStream)
        XTeeOutputStream xtee = new XTeeOutputStream(mockPrintStream, mockOut2);

        // Act: invoke close()
        xtee.close();

        // Assert: both underlying streams must have been closed
        Mockito.verify(mockOut1, Mockito.times(1)).close();
        Mockito.verify(mockOut2, Mockito.times(1)).close();

        // Assert: the internal 'closed' flag must be true
        Field closedField = XTeeOutputStream.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        boolean closedValue = (Boolean) closedField.get(xtee);
        assertTrue("XTeeOutputStream should report itself as closed", closedValue);
    }
}
