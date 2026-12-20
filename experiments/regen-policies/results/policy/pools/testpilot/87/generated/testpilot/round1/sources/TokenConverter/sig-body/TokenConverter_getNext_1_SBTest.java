package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class TokenConverter_getNext_1_SBTest {

    @Test
    public void testGetNext() throws Exception {
        // Create two TokenConverter instances that will invoke real methods
        TokenConverter first = Mockito.mock(TokenConverter.class, Mockito.CALLS_REAL_METHODS);
        TokenConverter second = Mockito.mock(TokenConverter.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to set the private/protected 'next' field of the first instance
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // Verify that getNext returns the instance we set
        assertSame("getNext should return the TokenConverter assigned to the 'next' field",
                second, first.getNext());
    }
}
