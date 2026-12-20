package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link XTeeOutputStream#close()} method.
 */
public class XTeeOutputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create two mock OutputStreams
        OutputStream mockOut1 = Mockito.mock(OutputStream.class);
        OutputStream mockOut2 = Mockito.mock(OutputStream.class);

        // Create the XTeeOutputStream under test
        XTeeOutputStream xtee = new XTeeOutputStream(mockOut1, mockOut2);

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
