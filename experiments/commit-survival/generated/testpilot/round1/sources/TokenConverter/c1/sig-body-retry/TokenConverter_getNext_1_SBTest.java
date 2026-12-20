package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link TokenConverter#getNext()}.
 */
public class TokenConverter_getNext_1_SBTest {

    @Test
    public void testGetNext() throws Exception {
        // TokenConverter requires an int argument in its constructor.
        // The actual value is irrelevant for this test, so we use 0.
        TokenConverter converter = new TokenConverter(0);
        TokenConverter expectedNext = new TokenConverter(0);

        // Use reflection to set the private 'next' field of the first instance.
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(converter, expectedNext);

        // Verify that getNext() returns the instance we set.
        TokenConverter actualNext = converter.getNext();
        assertSame(
                "getNext() should return the TokenConverter assigned to the 'next' field",
                expectedNext,
                actualNext
        );
    }
}
