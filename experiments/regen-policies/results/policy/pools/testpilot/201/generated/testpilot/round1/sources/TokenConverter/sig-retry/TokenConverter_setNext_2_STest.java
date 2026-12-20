package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setNext(TokenConverter)}.
 */
public class TokenConverter_setNext_2_STest {

    @Test
    public void testSetNext() throws Exception {
        // Create a concrete instance of the abstract TokenConverter.
        // The TokenConverter class requires an int argument in its constructor,
        // so we provide a dummy value (e.g., 0) here.
        TokenConverter converter = new TokenConverter(0) {
            @Override
            public String convert(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Mock a next TokenConverter
        TokenConverter next = Mockito.mock(TokenConverter.class);

        // Invoke the method under test
        converter.setNext(next);

        // Verify that the private 'next' field now references the mock
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(converter);

        assertSame("The next TokenConverter should be set correctly", next, actualNext);
    }
}
