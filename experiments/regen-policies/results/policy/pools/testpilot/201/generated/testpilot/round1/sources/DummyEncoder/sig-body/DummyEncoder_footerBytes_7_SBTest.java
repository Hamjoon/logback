package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DummyEncoder_footerBytes_7_SBTest {

    @Test
    public void testFooterBytes() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // 1. When fileFooter is null the method must return null
        Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        footerField.set(encoder, null);
        assertNull("footerBytes() should return null when fileFooter is null", encoder.footerBytes());

        // 2. When fileFooter is set the method must return the encoded bytes
        String expectedFooter = "TestFooter123";
        footerField.set(encoder, expectedFooter);
        byte[] result = encoder.footerBytes();
        assertNotNull("footerBytes() should not return null when fileFooter is set", result);
        assertArrayEquals("footerBytes() should return the encoded bytes of fileFooter",
                expectedFooter.getBytes(), result);
    }
}
