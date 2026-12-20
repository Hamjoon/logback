package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;

public class LayoutWrappingEncoder_setLayout_2_SBTest {

    @Test
    public void testSetLayout() throws Exception {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // Act: set the layout
        encoder.setLayout(mockLayout);

        // Assert: the private 'layout' field now references the mock layout
        Field layoutField = LayoutWrappingEncoder.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        Object actualLayout = layoutField.get(encoder);
        assertSame("Encoder should hold the layout passed to setLayout()", mockLayout, actualLayout);

        // Verify that setLayout does not interact with the layout instance
        verifyNoInteractions(mockLayout);
    }
}
