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
        // Create a concrete instance of the abstract TokenConverter.
        // The real TokenConverter has a constructor that requires an int argument
        // (the token type). We pass a dummy value (0) because the value is not
        // relevant for this test.
        TokenConverter converter = new TokenConverter(0) {
            /**
             * The abstract {@code convert} method in the real TokenConverter
             * expects a {@code StringBuilder} and a {@code String} token.
             * For the purpose of this test we simply append the token to the
             * supplied {@code StringBuilder}.
             */
            @Override
            public void convert(StringBuilder sb, String token) {
                sb.append(token);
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
        assertSame(
            "The next TokenConverter should be the mock instance set via setNext()",
            nextMock,
            actualNext
        );
    }
}
