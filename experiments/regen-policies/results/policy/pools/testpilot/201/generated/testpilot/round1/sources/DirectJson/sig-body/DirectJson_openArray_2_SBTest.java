package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#openArray()}.
 */
public class DirectJson_openArray_2_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: create a DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.openArray();

        // Access the private 'buffer' field
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);

        // Extract the first byte that was written by openArray()
        byte actualFirstByte;
        if (bufferObj instanceof ByteBuffer) {
            ByteBuffer byteBuffer = (ByteBuffer) bufferObj;
            // Ensure we read from the beginning of the buffer
            byteBuffer.flip();
            actualFirstByte = byteBuffer.get();
        } else {
            // Fallback for custom buffer implementations that expose an underlying byte[]
            Method arrayMethod = bufferObj.getClass().getMethod("array");
            byte[] array = (byte[]) arrayMethod.invoke(bufferObj);
            actualFirstByte = array[0];
        }

        // Retrieve the expected constant value (OPEN_ARR)
        Field openArrField = DirectJson.class.getDeclaredField("OPEN_ARR");
        openArrField.setAccessible(true);
        byte expectedFirstByte = openArrField.getByte(null); // static field, instance is null

        // Assert: the buffer should contain the OPEN_ARR byte as its first element
        assertEquals("The first byte written by openArray() should be OPEN_ARR",
                     expectedFirstByte, actualFirstByte);
    }
}
