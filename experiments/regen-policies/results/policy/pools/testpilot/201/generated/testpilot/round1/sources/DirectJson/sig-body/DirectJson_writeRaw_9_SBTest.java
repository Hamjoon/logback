package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeRaw_9_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson instance and inject a mocked ByteBuffer
        DirectJson directJson = new DirectJson();

        ByteBuffer mockBuffer = Mockito.mock(ByteBuffer.class);
        // DirectJson has a private field named "buffer" that stores the ByteBuffer.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, mockBuffer);

        byte[] payload = new byte[] { 10, 20, 30, 40 };

        // Act: invoke the method under test
        directJson.writeRaw(payload);

        // Assert: verify that the mocked buffer received the exact byte array via put(...)
        Mockito.verify(mockBuffer, Mockito.times(1)).put(payload);
    }
}
