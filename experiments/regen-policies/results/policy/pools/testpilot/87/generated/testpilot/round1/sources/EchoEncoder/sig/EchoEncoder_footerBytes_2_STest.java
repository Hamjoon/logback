package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EchoEncoder_footerBytes_2_STest {

    @Test
    public void testFooterBytes() {
        // EchoEncoder does not define a footer, so the method should return null.
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] footer = encoder.footerBytes();
        assertThat("footerBytes() should return null when no footer is defined", footer, Matchers.nullValue());
    }
}
