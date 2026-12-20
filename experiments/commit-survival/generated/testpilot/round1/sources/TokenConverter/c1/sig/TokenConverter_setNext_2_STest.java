package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@link TokenConverter#setNext(TokenConverter)} method.
 */
public class TokenConverter_setNext_2_STest {

    @Test
    public void testSetNext() throws Exception {
        // Create a concrete instance of the abstract TokenConverter
        TokenConverter converter = new TokenConverter() {
            @Override
            public String convert(String token) {
                return token; // simple pass‑through implementation
            }
        };

        // Create a mock TokenConverter to be set as the next element
        TokenConverter nextMock = Mockito.mock(TokenConverter.class);

        // Invoke the method under test
        converter.setNext(nextMock);

        // Use reflection to access the private/protected 'next' field
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        TokenConverter actualNext = (TokenConverter) nextField.get(converter);

        // Verify that the field was correctly updated
        assertSame("The next TokenConverter should be the mock instance set via setNext()", nextMock, actualNext);
    }
}
