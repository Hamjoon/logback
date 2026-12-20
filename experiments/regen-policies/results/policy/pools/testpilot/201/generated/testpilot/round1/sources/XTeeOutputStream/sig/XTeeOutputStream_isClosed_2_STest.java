package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.XTeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link XTeeOutputStream#isClosed()}.
 */
public class XTeeOutputStream_isClosed_2_STest {

    @Test
    public void testIsClosed() throws IOException {
        // Arrange: create two mock OutputStreams
        OutputStream out1 = Mockito.mock(OutputStream.class);
        OutputStream out2 = Mockito.mock(OutputStream.class);

        // Act: create the XTeeOutputStream and verify initial state
        XTeeOutputStream xtee = new XTeeOutputStream(out1, out2);
        assertThat("Initially the stream should not be closed", xtee.isClosed(), is(false));

        // Act: write some data (optional, just to ensure normal operation)
        xtee.write('a');
        xtee.flush();

        // Assert: still not closed
        assertThat("After write/flush the stream should still be open", xtee.isClosed(), is(false));

        // Act: close the XTeeOutputStream
        xtee.close();

        // Assert: isClosed() now returns true
        assertThat("After close the stream should report closed", xtee.isClosed(), is(true));

        // Verify that the underlying streams were closed exactly once
        Mockito.verify(out1, Mockito.times(1)).close();
        Mockito.verify(out2, Mockito.times(1)).close();
    }
}
