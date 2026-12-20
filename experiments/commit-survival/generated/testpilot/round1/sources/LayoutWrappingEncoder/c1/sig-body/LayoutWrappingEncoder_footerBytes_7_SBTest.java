package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() {
        // Scenario 1: layout is null -> footerBytes should return null
        LayoutWrappingEncoder<Object> encoderWithNoLayout = new LayoutWrappingEncoder<>();
        assertNull("footerBytes() must return null when layout is not set", encoderWithNoLayout.footerBytes());

        // Scenario 2: layout provides both presentation and file footers
        @SuppressWarnings("unchecked")
        Layout<Object> layoutMock = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(layoutMock.getPresentationFooter()).thenReturn("presFooter");
        Mockito.when(layoutMock.getFileFooter()).thenReturn("fileFooter");

        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layoutMock);

        byte[] footerBytes = encoder.footerBytes();
        assertNotNull("footerBytes() must not be null when layout provides footers", footerBytes);

        String footerString = new String(footerBytes);
        // The encoder concatenates presentationFooter then fileFooter without any separator
        assertEquals("presFooterfileFooter", footerString);
    }
}
