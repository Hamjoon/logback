package ch.qos.logback.core.encoder;

import ch.qos.logback.core.LayoutBase;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_getCharset_3_STest {

    @Test
    public void testGetCharset() {
        // Create the encoder instance (raw type to avoid generic boilerplate)
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // 1. No charset nor layout set → should return null
        assertNull("Charset should be null when neither charset nor layout is configured",
                encoder.getCharset());

        // 2. Set a layout that supplies a charset (UTF‑8)
        @SuppressWarnings("unchecked")
        LayoutBase<Object> layout = mock(LayoutBase.class);
        Charset layoutCharset = Charset.forName("UTF-8");
        when(layout.getCharset()).thenReturn(layoutCharset);
        encoder.setLayout(layout);

        // Now getCharset should delegate to the layout's charset
        assertEquals("Encoder should return the charset provided by its layout",
                layoutCharset, encoder.getCharset());

        // 3. Explicitly set a charset on the encoder (ISO‑8859‑1)
        Charset explicitCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(explicitCharset);

        // The explicit charset must take precedence over the layout's charset
        assertEquals("Explicit charset set on encoder must override layout charset",
                explicitCharset, encoder.getCharset());
    }
}
