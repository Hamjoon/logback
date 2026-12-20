package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Create the object under test
        DirectJson dj = new DirectJson();

        // Mock the internal ByteBuffer
        ByteBuffer mockBuffer = Mockito.mock(ByteBuffer.class);
        // Stub the fluent returns so that chained calls do not throw NPE
        Mockito.when(mockBuffer.put(Mockito.anyByte())).thenReturn(mockBuffer);
        Mockito.when(mockBuffer.put(Mockito.any(byte[].class))).thenReturn(mockBuffer);

        // Inject the mock buffer via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, mockBuffer);

        // Retrieve the constant byte values used by DirectJson
        Field escField = DirectJson.class.getDeclaredField("ESCAPE");
        escField.setAccessible(true);
        byte ESCAPE = (Byte) escField.get(null);

        Field nlField = DirectJson.class.getDeclaredField("NEWLINE");
        nlField.setAccessible(true);
        byte NEWLINE = (Byte) nlField.get(null);

        Field lbField = DirectJson.class.getDeclaredField("LINEBREAK");
        lbField.setAccessible(true);
        byte LINEBREAK = (Byte) lbField.get(null);

        Field tabField = DirectJson.class.getDeclaredField("TAB");
        tabField.setAccessible(true);
        byte TAB = (Byte) tabField.get(null);

        // Build a test string containing all relevant cases
        //   \\  -> ESCAPE
        //   \n  -> NEWLINE
        //   \r  -> LINEBREAK
        //   \t  -> TAB
        //   ©   -> UTF‑8 bytes (0xC2 0xA9)
        //   A   -> plain ASCII > 0x1F
        //   \u0001 -> control char (should be ignored)
        //   B   -> plain ASCII > 0x1F
        String testStr = "\\\n\r\t\u00A9A\u0001B";

        // Execute the method under test
        dj.writeRaw(testStr);

        // Verify the exact sequence of buffer.put calls
        InOrder inOrder = Mockito.inOrder(mockBuffer);
        inOrder.verify(mockBuffer).put(ESCAPE);
        inOrder.verify(mockBuffer).put(NEWLINE);
        inOrder.verify(mockBuffer).put(LINEBREAK);
        inOrder.verify(mockBuffer).put(TAB);
        // © encoded using the platform default charset (assumed UTF‑8)
        byte[] copyrightBytes = "\u00A9".getBytes(); // typically { (byte)0xC2, (byte)0xA9 }
        inOrder.verify(mockBuffer).put(Mockito.eq(copyrightBytes));
        inOrder.verify(mockBuffer).put((byte) 'A');
        // control character \u0001 is ignored – no interaction expected
        inOrder.verify(mockBuffer).put((byte) 'B');
        inOrder.verifyNoMoreInteractions();
    }
}
