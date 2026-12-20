package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SBDTest {

    @Test
    public void testGetDatePattern() {
        // Create the converter – at this point the internal datePattern field has not been initialised.
        DateTokenConverter converter = new DateTokenConverter();

        // The contract of getDatePattern() is to return the current pattern (null before start).
        assertNull("datePattern must be null before the converter is started", converter.getDatePattern());

        // Supply a custom pattern via the option list that the converter expects.
        List<String> options = Collections.singletonList("yyyy/MM/dd HH:mm:ss");
        // DynamicConverter (super‑class) implements OptionHandler, exposing setOptionList().
        ((DynamicConverter<?>) converter).setOptionList(options);

        // Initialise the converter – this parses the option and stores it in the private field.
        converter.start();

        // After start() the getter must return exactly the pattern we supplied.
        assertEquals("yyyy/MM/dd HH:mm:ss", converter.getDatePattern());
    }
}
