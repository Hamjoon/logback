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
 * Tests the {@link XTeeOutputStream#close()} implementation.
 * The test verifies that:
 * <ul>
 *   <li>The internal {@code closed} flag is set to {@code true}.</li>
 *   <li>The underlying output streams are closed exactly once.</li>
 * </ul>
 */
public class XTeeOutputStream_close_1_SBTest {

    @Test
    public void testClose() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange: create two mock OutputStreams and the XTeeOutputStream under test
        OutputStream out1 = Mockito.mock(OutputStream.class);
        OutputStream out2 = Mockito.mock(OutputStream.class);
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);

        // Act: invoke close()
        xtee.close();

        // Assert 1: the internal 'closed' flag must be true
        Field closedField = XTeeOutputStream.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        boolean closedFlag = (boolean) closedField.get(xtee);
        assertTrue("XTeeOutputStream should report closed = true after close()", closedFlag);

        // Assert 2: both underlying streams must have been closed exactly once
        Mockito.verify(out1, Mockito.times(1)).close();
        Mockito.verify(out2, Mockito.times(1)).close();
    }
}
