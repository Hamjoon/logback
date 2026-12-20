package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class Compressor_toString_4_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the (likely abstract) Compressor.
        Compressor compressor = new Compressor() {
            @Override
            public void compress(File src, File dest) throws IOException {
                // No‑op implementation – we only need an instance to test toString().
            }

            @Override
            public void setContext(ch.qos.logback.core.Context context) {
                // Delegate to the super implementation.
                super.setContext(context);
            }

            @Override
            public void start() {
                // No‑op start.
            }

            @Override
            public void stop() {
                // No‑op stop.
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        // The toString() implementation should return the fully‑qualified class name.
        String expected = compressor.getClass().getName();
        String actual = compressor.toString();

        assertEquals("Compressor.toString() should return the class name", expected, actual);
    }
}
