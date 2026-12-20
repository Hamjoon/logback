package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() {
        // Normal, non‑null filename
        String expected = "mylog.txt";
        OnFileStatusListener listener = new OnFileStatusListener(expected);
        assertEquals("The filename returned should match the one supplied to the constructor",
                     expected, listener.getFilename());

        // Edge case: null filename
        OnFileStatusListener nullListener = new OnFileStatusListener((String) null);
        assertNull("When constructed with null, getFilename() should return null",
                   nullListener.getFilename());
    }
}
