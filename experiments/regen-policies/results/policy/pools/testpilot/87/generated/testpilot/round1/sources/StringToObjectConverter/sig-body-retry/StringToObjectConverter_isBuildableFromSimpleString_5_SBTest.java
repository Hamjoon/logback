package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_isBuildableFromSimpleString_5_SBTest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Arrange: create converter using the no‑argument constructor
        StringToObjectConverter converter = new StringToObjectConverter();

        // Act & Assert: the method should return false as per its current implementation
        assertFalse("isBuildableFromSimpleString() should return false", converter.isBuildableFromSimpleString());
    }
}
