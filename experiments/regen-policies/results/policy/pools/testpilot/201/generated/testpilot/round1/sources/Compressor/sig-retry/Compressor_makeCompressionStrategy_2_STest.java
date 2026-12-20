package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Compressor#makeCompressionStrategy(CompressionMode)}.
 * The test verifies that the correct {@link CompressionStrategy} implementation
 * is returned for each {@link CompressionMode} and that {@code NONE}
 * results in a {@code null} strategy.
 */
public class Compressor_makeCompressionStrategy_2_STest {

    @Test
    public void testMakeCompressionStrategy() throws Exception {
        // The Compressor constructor requires a CompressionMode; the value does not
        // affect the behaviour of makeCompressionStrategy, so we can pass any mode.
        Compressor compressor = new Compressor(CompressionMode.NONE);

        // GZIP mode – should return a GZIPCompressionStrategy instance
        CompressionStrategy gzipStrategy = compressor.makeCompressionStrategy(CompressionMode.GZIP);
        assertNotNull("GZIP strategy must not be null", gzipStrategy);
        assertThat(gzipStrategy.getClass().getSimpleName(),
                Matchers.is("GZIPCompressionStrategy"));
        assertTrue("Strategy must implement CompressionStrategy",
                gzipStrategy instanceof CompressionStrategy);

        // ZIP mode – should return a ZipCompressionStrategy instance
        CompressionStrategy zipStrategy = compressor.makeCompressionStrategy(CompressionMode.ZIP);
        assertNotNull("ZIP strategy must not be null", zipStrategy);
        assertThat(zipStrategy.getClass().getSimpleName(),
                Matchers.is("ZipCompressionStrategy"));
        assertTrue("Strategy must implement CompressionStrategy",
                zipStrategy instanceof CompressionStrategy);

        // NONE mode – should return null (no compression)
        CompressionStrategy noneStrategy = compressor.makeCompressionStrategy(CompressionMode.NONE);
        assertNull("NONE mode must yield a null strategy", noneStrategy);
    }
}
