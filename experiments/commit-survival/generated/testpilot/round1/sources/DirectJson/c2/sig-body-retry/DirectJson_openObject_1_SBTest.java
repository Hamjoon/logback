package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.lang.reflect.Field;
import java.nio.CharBuffer;

/**
 * Test for {@link DirectJson#openObject()}.
 * The method should delegate a single character (the opening brace) to the internal buffer.
 */
public class DirectJson_openObject_1_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Create a real DirectJson instance (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Replace the private 'buffer' field with a Mockito spy so we can verify interaction.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // CharBuffer is abstract, so we create a concrete instance and spy on it.
        CharBuffer realBuffer = CharBuffer.allocate(10); // enough space for the test
        CharBuffer spyBuffer = Mockito.spy(realBuffer);

        // Inject the spy into the DirectJson instance.
        bufferField.set(directJson, spyBuffer);

        // Retrieve the expected constant value (OPEN_OBJ) via reflection.
        Field openObjField = DirectJson.class.getDeclaredField("OPEN_OBJ");
        openObjField.setAccessible(true);
        char expectedChar = (char) openObjField.get(null); // static field, instance = null

        // Exercise the method under test.
        directJson.openObject();

        // Verify that the buffer received exactly one put() call with the expected character.
        Mockito.verify(spyBuffer, Mockito.times(1)).put(expectedChar);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(spyBuffer);

        // Additionally, assert that the character was really written into the buffer.
        spyBuffer.flip(); // prepare for reading
        assertThat(spyBuffer.remaining(), is(1));
        assertThat(spyBuffer.get(), is(expectedChar));
    }
}
