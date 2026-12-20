package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Create the object under test
        DirectJson dj = new DirectJson();

        // Mock the internal buffer (assumed to be a java.nio.ByteBuffer)
        ByteBuffer bufferMock = Mockito.mock(ByteBuffer.class);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, bufferMock);

        // Retrieve the byte constants used by DirectJson
        Field escField = DirectJson.class.getDeclaredField("ESCAPE");
        Field nlField = DirectJson.class.getDeclaredField("NEWLINE");
        Field lbField = DirectJson.class.getDeclaredField("LINEBREAK");
        Field tabField = DirectJson.class.getDeclaredField("TAB");
        escField.setAccessible(true);
        nlField.setAccessible(true);
        lbField.setAccessible(true);
        tabField.setAccessible(true);
        byte ESCAPE = escField.getByte(dj);
        byte NEWLINE = nlField.getByte(dj);
        byte LINEBREAK = lbField.getByte(dj);
        byte TAB = tabField.getByte(dj);

        // Build a string that exercises all branches:
        //   backslash, newline, carriage return, tab,
        //   a non‑ASCII character (©, U+00A9),
        //   a normal ASCII character ('A'),
        //   a control character (0x01) which should be ignored.
        String testStr = "\\\n\r\t\u00A9A\u0001";

        // Invoke the method under test
        dj.writeRaw(testStr);

        // Verify that the buffer received the expected calls in order
        InOrder inOrder = Mockito.inOrder(bufferMock);
        // backslash -> ESCAPE
        inOrder.verify(bufferMock).put(ESCAPE);
        // newline -> NEWLINE
        inOrder.verify(bufferMock).put(NEWLINE);
        // carriage return -> LINEBREAK
        inOrder.verify(bufferMock).put(LINEBREAK);
        // tab -> TAB
        inOrder.verify(bufferMock).put(TAB);
        // © (U+00A9) -> UTF‑8 bytes 0xC2 0xA9
        byte[] copyrightBytes = "\u00A9".getBytes(StandardCharsets.UTF_8);
        inOrder.verify(bufferMock).put(copyrightBytes);
        // 'A' -> byte value of 'A'
        inOrder.verify(bufferMock).put((byte) 'A');

        // No further interactions (the control character should be ignored)
        inOrder.verifyNoMoreInteractions();
    }
}
