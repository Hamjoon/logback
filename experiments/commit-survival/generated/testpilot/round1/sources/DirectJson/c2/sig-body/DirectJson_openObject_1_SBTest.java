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

        // Replace the private 'buffer' field with a Mockito mock so we can verify interaction.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // The buffer type in DirectJson is a CharBuffer (as used in the source comment).
        CharBuffer mockBuffer = Mockito.mock(CharBuffer.class);
        // CharBuffer.put(char) returns the buffer itself, so stub that behaviour.
        Mockito.when(mockBuffer.put(ArgumentMatchers.anyChar())).thenReturn(mockBuffer);

        // Inject the mock into the DirectJson instance.
        bufferField.set(directJson, mockBuffer);

        // Retrieve the expected constant value (OPEN_OBJ) via reflection.
        Field openObjField = DirectJson.class.getDeclaredField("OPEN_OBJ");
        openObjField.setAccessible(true);
        char expectedChar = (char) openObjField.get(null); // static field, instance = null

        // Exercise the method under test.
        directJson.openObject();

        // Verify that the buffer received exactly one put() call with the expected character.
        Mockito.verify(mockBuffer, Mockito.times(1)).put(expectedChar);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockBuffer);
    }
}
