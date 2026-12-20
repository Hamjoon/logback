package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_openArray_4_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Create a real DirectJson instance
        DirectJson realJson = new DirectJson();

        // Replace its internal buffer with a mock ByteBuffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer mockBuffer = Mockito.mock(ByteBuffer.class);
        bufferField.set(realJson, mockBuffer);

        // Spy on the DirectJson instance to intercept writeString and writeEntrySep
        DirectJson jsonSpy = Mockito.spy(realJson);
        // Prevent the real implementations from executing (they would try to write to the real buffer)
        Mockito.doNothing().when(jsonSpy).writeString(Mockito.anyString());
        Mockito.doNothing().when(jsonSpy).writeEntrySep();

        // Retrieve the value of the private static final OPEN_ARR constant
        Field openArrField = DirectJson.class.getDeclaredField("OPEN_ARR");
        openArrField.setAccessible(true);
        byte openArrByte = (Byte) openArrField.get(null);

        // Call the method under test
        String testKey = "myKey";
        jsonSpy.openArray(testKey);

        // Verify that writeString was called with the correct argument
        Mockito.verify(jsonSpy, Mockito.times(1)).writeString(testKey);
        // Verify that writeEntrySep was called exactly once
        Mockito.verify(jsonSpy, Mockito.times(1)).writeEntrySep();
        // Verify that the buffer received the OPEN_ARR byte
        Mockito.verify(mockBuffer, Mockito.times(1)).put(openArrByte);
    }
}
