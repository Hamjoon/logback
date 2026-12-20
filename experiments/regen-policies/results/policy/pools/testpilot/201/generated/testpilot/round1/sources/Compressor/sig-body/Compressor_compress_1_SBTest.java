package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link Compressor#compress(String, String, String)} method.
 * The test verifies that when a non‑null {@link CompressionStrategy} is
 * returned by {@code makeCompressionStrategy}, the strategy receives the
 * correct context and the expected arguments are passed to its {@code compress}
 * method.
 */
public class Compressor_compress_1_SBTest {

    @Test
    public void testCompress() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final String originalFileName = "test.log";
        final String compressedFileName = "test.log.gz";
        final String innerEntryName = "test.log";

        // Mock the CompressionStrategy that the Compressor will delegate to.
        CompressionStrategy mockStrategy = Mockito.mock(CompressionStrategy.class);

        // Mock a Context – the Compressor will forward this to the strategy.
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of Compressor that returns our mock strategy
        // and mock context.  The class under test is abstract only in the
        // makeCompressionStrategy method, so we override it here.
        Compressor compressor = new Compressor() {
            @Override
            protected CompressionStrategy makeCompressionStrategy(String compressionMode) {
                // Ignore the compressionMode – always return the mock.
                return mockStrategy;
            }

            @Override
            public Context getContext() {
                // Return the mocked context.
                return mockContext;
            }
        };

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        compressor.compress(originalFileName, compressedFileName, innerEntryName);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the strategy received the correct context.
        Mockito.verify(mockStrategy).setContext(mockContext);

        // Verify that the strategy's compress method was invoked with the exact
        // arguments supplied to the Compressor.
        Mockito.verify(mockStrategy).compress(originalFileName, compressedFileName, innerEntryName);
    }
}
