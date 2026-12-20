package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PostCompileProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#setPostCompileProcessor(PostCompileProcessor)}.
 */
public class PatternLayoutBase_setPostCompileProcessor_3_SBTest {

    /**
     * Verifies that the {@code setPostCompileProcessor} method stores the supplied
     * {@link PostCompileProcessor} instance and that it can be retrieved later.
     * The test uses a concrete anonymous subclass that exposes the protected
     * {@code postCompileProcessor} field via a public getter.
     */
    @Test
    public void testSetPostCompileProcessor() {
        // Create a concrete PatternLayoutBase instance with a public accessor.
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            private static final long serialVersionUID = 1L;

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return Collections.emptyMap();
            }

            public PostCompileProcessor<String> getPostCompileProcessor() {
                return this.postCompileProcessor;
            }
        };

        // Mock a PostCompileProcessor.
        @SuppressWarnings("unchecked")
        PostCompileProcessor<String> mockProcessor = Mockito.mock(PostCompileProcessor.class);

        // Set the mock processor.
        layout.setPostCompileProcessor(mockProcessor);

        // Verify that the internal field now references the mock.
        assertSame(
                "The postCompileProcessor should be the mock instance set via setter",
                mockProcessor,
                layout.getPostCompileProcessor()
        );

        // Also verify that setting a null processor clears the field.
        layout.setPostCompileProcessor(null);
        assertNull(
                "Setting null should clear the postCompileProcessor field",
                layout.getPostCompileProcessor()
        );
    }
}
