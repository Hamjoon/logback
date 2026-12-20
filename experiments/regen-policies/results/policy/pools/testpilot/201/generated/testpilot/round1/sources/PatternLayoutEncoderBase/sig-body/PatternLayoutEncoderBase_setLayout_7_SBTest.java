package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PatternLayoutEncoderBase_setLayout_7_SBTest {

    @Test
    public void testSetLayout() {
        // Create a concrete instance of the abstract class via an anonymous subclass
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {};

        // Mock a Layout instance – its actual behavior is irrelevant for this test
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        try {
            // The method under test should always throw UnsupportedOperationException
            encoder.setLayout(mockLayout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // Verify that the exception message contains the runtime class name of the encoder
            assertThat(e.getMessage(),
                    Matchers.containsString("one cannot set the layout of " + encoder.getClass().getName()));
        }
    }
}
