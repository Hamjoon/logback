package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class DateTokenConverter_convert_3_STest {

    @Test
    public void testConvert() {
        // Arrange: create a DateTokenConverter instance.
        DateTokenConverter converter = new DateTokenConverter();

        // Act: invoke convert with a null Instant (cast to resolve overload ambiguity).
        String result = converter.convert((Instant) null);

        // Assert: the result should be the empty string defined by CoreConstants.
        assertEquals(CoreConstants.EMPTY_STRING, result);
    }
}
