package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DirectJson_checkSpace_22_STest {

    @Test
    public void testCheckSpace() throws Exception {
        // create a DirectJson using the no‑arg constructor
        DirectJson dj = new DirectJson();

        // access the private buffer and position fields
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        Field posField = DirectJson.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // initialise the buffer to a small size (10) and reset position
        char[] smallBuf = new char[10];
        bufField.set(dj, smallBuf);
        posField.setInt(dj, 0);

        // verify the initial buffer size
        char[] initialBuf = (char[]) bufField.get(dj);
        assertEquals(10, initialBuf.length);

        // calling checkSpace with a size that fits should NOT resize the buffer
        dj.checkSpace(5);
        assertSame("Buffer should stay the same when enough space is available",
                initialBuf, bufField.get(dj));

        // simulate some data already written into the buffer
        posField.setInt(dj, 3);
        initialBuf[0] = 'x';
        initialBuf[1] = 'y';
        initialBuf[2] = 'z';

        // request more space than currently available – this should trigger a resize
        dj.checkSpace(20);
        char[] resizedBuf = (char[]) bufField.get(dj);

        // the new buffer must be larger than the requested size and different from the original
        assertTrue("Resized buffer must be at least as large as the requested space",
                resizedBuf.length >= 20);
        assertNotSame("Buffer should be replaced with a new larger array", initialBuf, resizedBuf);

        // previously written characters must be preserved after resizing
        assertEquals('x', resizedBuf[0]);
        assertEquals('y', resizedBuf[1]);
        assertEquals('z', resizedBuf[2]);

        // the logical position should remain unchanged
        assertEquals(3, posField.getInt(dj));
    }
}
