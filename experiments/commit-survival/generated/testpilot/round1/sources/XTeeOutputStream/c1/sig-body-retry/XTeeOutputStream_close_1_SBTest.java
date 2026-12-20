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
        // arrange – create a mocked PrintStream and a mocked OutputStream
        PrintStream primary = mock(PrintStream.class);
        OutputStream secondary = mock(OutputStream.class);

        // act – create the XTeeOutputStream and close it
        XTeeOutputStream xtee = new XTeeOutputStream(primary, secondary);
        xtee.close();

        // assert – both underlying streams must have been closed
        verify(primary, times(1)).close();
        verify(secondary, times(1)).close();

        // assert – the internal 'closed' flag must be true
        Field closedField = XTeeOutputStream.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        boolean closedValue = (boolean) closedField.get(xtee);
        assertTrue("XTeeOutputStream should report itself as closed", closedValue);
    }
}
