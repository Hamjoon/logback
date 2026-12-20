package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionStrategy;
import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Compressor_compress_1_SBDTest {

    @Test
    public void testCompress() {
        // Arrange – create a mock CompressionStrategy
        CompressionStrategy mockStrategy = Mockito.mock(CompressionStrategy.class);

        // Create a Compressor that returns the mock strategy regardless of the mode
        Compressor compressor = new Compressor(Compressor.CompressionMode.GZIP) {
            @Override
            protected CompressionStrategy makeCompressionStrategy(String compressionMode) {
                // ignore the supplied mode and return the mock
                return mockStrategy;
            }
        };

        // Provide a context (required for setContext call)
        ContextBase context = new ContextBase();
        compressor.setContext(context);

        String originalFile = "original.log";
        String compressedFile = "original.log.gz";
        String innerEntryName = "original.log";

        // Act – invoke the method under test
        compressor.compress(originalFile, compressedFile, innerEntryName);

        // Assert – verify that the compressor delegated correctly
        Mockito.verify(mockStrategy).setContext(context);
        Mockito.verify(mockStrategy).compress(originalFile, compressedFile, innerEntryName);
    }
}
