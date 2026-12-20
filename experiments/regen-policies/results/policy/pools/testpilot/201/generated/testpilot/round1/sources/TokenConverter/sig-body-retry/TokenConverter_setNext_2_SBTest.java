package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code setNext(TokenConverter)} method of {@link TokenConverter}.
 * The test verifies that the private {@code next} field is correctly assigned
 * when the method is invoked.
 */
public class TokenConverter_setNext_2_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create a concrete instance of the (likely abstract) TokenConverter.
        // The real TokenConverter has a constructor that takes an int argument,
        // so we pass a dummy value (e.g., 0) here.
        TokenConverter converter = new TokenConverter(0) {
            @Override
            public String convert(String token) {
                // Minimal implementation – simply return the token unchanged.
                return token;
            }
        };

        // Create a mock TokenConverter to be used as the "next" element.
        TokenConverter mockNext = Mockito.mock(TokenConverter.class);

        // Invoke the method under test.
        converter.setNext(mockNext);

        // Use reflection to access the private 'next' field and verify it was set.
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actualNext = nextField.get(converter);

        assertSame(
            "The 'next' field should reference the object passed to setNext()",
            mockNext,
            actualNext
        );
    }
}
