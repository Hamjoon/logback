package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#openObject(String)}.
 */
public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Create a spy of DirectJson so we can verify internal method calls.
        DirectJson directJson = Mockito.spy(new DirectJson());

        // Mock the internal ByteBuffer that DirectJson uses to write bytes.
        ByteBuffer mockBuffer = Mockito.mock(ByteBuffer.class);

        // Inject the mock buffer into the DirectJson instance via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, mockBuffer);

        // Retrieve the value of the OPEN_OBJ constant (the byte that represents '{').
        Field openObjField = DirectJson.class.getDeclaredField("OPEN_OBJ");
        openObjField.setAccessible(true);
        byte openObjByte = openObjField.getByte(null); // static field

        // The string we will pass to openObject.
        String testKey = "myKey";

        // Invoke the method under test.
        directJson.openObject(testKey);

        // Verify that writeString was called with the exact argument.
        Mockito.verify(directJson).writeString(testKey);

        // Verify that writeEntrySep was called.
        Mockito.verify(directJson).writeEntrySep();

        // Verify that the buffer received the OPEN_OBJ byte.
        Mockito.verify(mockBuffer).put(openObjByte);
    }
}
