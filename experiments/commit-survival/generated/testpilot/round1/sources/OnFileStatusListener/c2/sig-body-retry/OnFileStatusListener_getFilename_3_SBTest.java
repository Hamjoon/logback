package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class OnFileStatusListener_getFilename_3_SBTest {

    @Test
    public void testGetFilename() {
        // Normal, non‑null filename
        String expected = "mylog.txt";
        OnFileStatusListener listener = new OnFileStatusListener(); // uses the no‑arg constructor
        listener.setFile(expected); // set the filename via the provided setter
        assertEquals("The filename returned should match the one supplied to the setter",
                     expected, listener.getFilename());

        // Edge case: null filename
        OnFileStatusListener nullListener = new OnFileStatusListener();
        nullListener.setFile(null); // explicitly set a null filename
        assertNull("When set to null, getFilename() should return null",
                   nullListener.getFilename());
    }
}
