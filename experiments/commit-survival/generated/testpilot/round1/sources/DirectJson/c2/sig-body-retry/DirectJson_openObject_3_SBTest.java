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
 *
 * The original test tried to mock {@link java.nio.ByteBuffer}, which is a sealed
 * class and cannot be mocked with plain Mockito.  This fixed version uses a real
 * {@link ByteBuffer} instance and verifies its contents after the method call,
 * while still spying on {@link DirectJson} to ensure the internal helper methods
 * are invoked.
 */
public class DirectJson_openObject_3_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a real DirectJson instance and spy on it so we can verify
        //    internal method calls while still executing the real logic.
        // --------------------------------------------------------------------
        DirectJson realDirectJson = new DirectJson();
        DirectJson directJson = Mockito.spy(realDirectJson);

        // --------------------------------------------------------------------
        // 2. Prepare a real ByteBuffer and inject it into the DirectJson instance
        //    via reflection.  The buffer size is generous for the test data.
        // --------------------------------------------------------------------
        ByteBuffer realBuffer = ByteBuffer.allocate(1024);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, realBuffer);

        // --------------------------------------------------------------------
        // 3. Retrieve the constant that represents the opening brace '{'.
        // --------------------------------------------------------------------
        Field openObjField = DirectJson.class.getDeclaredField("OPEN_OBJ");
        openObjField.setAccessible(true);
        byte openObjByte = openObjField.getByte(null); // static field

        // --------------------------------------------------------------------
        // 4. Define the key we will pass to openObject().
        // --------------------------------------------------------------------
        String testKey = "myKey";

        // --------------------------------------------------------------------
        // 5. Invoke the method under test.
        // --------------------------------------------------------------------
        directJson.openObject(testKey);

        // --------------------------------------------------------------------
        // 6. Verify that the helper methods were called with the expected arguments.
        // --------------------------------------------------------------------
        Mockito.verify(directJson).writeString(testKey);
        Mockito.verify(directJson).writeEntrySep();

        // --------------------------------------------------------------------
        // 7. Examine the buffer content.  After the call the buffer's position
        //    points just after the last written byte, so we flip it to read from
        //    the beginning.
        // --------------------------------------------------------------------
        realBuffer.flip(); // prepare for reading
        byte[] written = new byte[realBuffer.remaining()];
        realBuffer.get(written);

        // The last byte written must be the OPEN_OBJ constant.
        assertThat("The last byte should be the opening object marker",
                written[written.length - 1], Matchers.is(openObjByte));
    }
}
