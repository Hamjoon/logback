package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}.
 *
 * The original test tried to call {@code getNextSequenceNumber()} on the
 * {@link SequenceNumberGenerator} and on {@link ContextBase}. Those methods are
 * not part of the public API in the version of Logback used for the kata, which
 * caused compilation errors. The test has been simplified to verify only the
 * contract of the setter/getter pair.
 */
public class ContextBase_setSequenceNumberGenerator_28_STest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase instance and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = Mockito.mock(SequenceNumberGenerator.class);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the getter should return the same instance that was set
        assertSame(
                "The generator returned by getSequenceNumberGenerator should be the one that was set",
                mockGenerator,
                context.getSequenceNumberGenerator()
        );
    }
}
