package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeBoolean_20_STest {

    @Test
    public void testWriteBoolean() {
        // Act & Assert: write true
        DirectJson directJsonTrue = new DirectJson();
        directJsonTrue.writeBoolean(true);
        assertEquals("true", directJsonTrue.toString());

        // Act & Assert: write false
        DirectJson directJsonFalse = new DirectJson();
        directJsonFalse.writeBoolean(false);
        assertEquals("false", directJsonFalse.toString());
    }
}
