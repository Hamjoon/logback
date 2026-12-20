package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code setLayout(Layout<E>)} method of {@link PatternLayoutEncoderBase}.
 * The method is expected to throw an {@link UnsupportedOperationException}
 * with a specific message.
 */
public class PatternLayoutEncoderBase_setLayout_7_SBTest {

    @Test
    public void testSetLayout() {
        // Create a concrete (anonymous) instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {};

        // Mock a Layout – its actual behavior is irrelevant because the method should never use it.
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        try {
            // The method under test should reject any attempt to set a layout.
            encoder.setLayout(mockLayout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify that the exception message matches the contract.
            String expectedMessage = "one cannot set the layout of " + encoder.getClass().getName();
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
