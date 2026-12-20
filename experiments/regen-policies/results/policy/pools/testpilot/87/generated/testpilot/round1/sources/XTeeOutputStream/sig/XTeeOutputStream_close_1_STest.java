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

public class XTeeOutputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        OutputStream out1 = Mockito.mock(OutputStream.class);
        OutputStream out2 = Mockito.mock(OutputStream.class);
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);
        xtee.close();
        Mockito.verify(out1).close();
        Mockito.verify(out2, Mockito.never()).close();
    }
}
