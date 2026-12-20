package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class DummyEncoder_setFileFooter_11_STest {

    @Test
    public void testSetFileFooter() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a normal string is stored correctly
        String footer = "MyFileFooter";
        encoder.setFileFooter(footer);

        Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        Object storedFooter = footerField.get(encoder);
        assertEquals("The fileFooter field should contain the value passed to setFileFooter()", footer, storedFooter);

        // Verify that passing null clears the field
        encoder.setFileFooter(null);
        Object clearedFooter = footerField.get(encoder);
        assertNull("The fileFooter field should be null after setting a null value", clearedFooter);
    }
}
