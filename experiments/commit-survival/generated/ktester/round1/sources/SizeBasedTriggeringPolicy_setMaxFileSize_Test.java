package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setMaxFileSize_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    private FileSize newMaxSize;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new SizeBasedTriggeringPolicy<>();
        // Example size: 5 MB (used by the non‑parameterised tests)
        newMaxSize = new FileSize(5L * 1024 * 1024);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references – helps GC in larger test suites
        policy = null;
        newMaxSize = null;
    }

    /**
     * Provides arguments for {@link #testSetMaxFileSizeParameterized(FileSize, String)}.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>The {@link FileSize} instance to pass to {@code setMaxFileSize}</li>
     *   <li>A textual description used only for readability in the test name</li>
     * </ul>
     */
    private static Stream<Arguments> maxFileSizeProvider() {
        return Stream.of(// Positive normal size – 1 MiB
        Arguments.of(new FileSize(1024L * 1024L), "1 MiB positive size"), // Zero size
        Arguments.of(new FileSize(0L), "zero size"), // Very large size – Long.MAX_VALUE
        Arguments.of(new FileSize(Long.MAX_VALUE), "Long.MAX_VALUE size"), // Null value – no validation performed by the setter
        Arguments.of(null, "null size"));
    }

    @Test
    void setMaxFileSize_shouldReplaceInternalFileSize() {
        // Given – the policy is freshly instantiated (default max size is 10 MB)
        FileSize defaultSize = policy.getMaxFileSize();
        assertNotNull(defaultSize, "Default maxFileSize should not be null");
        assertEquals(10L * 1024 * 1024, defaultSize.getSize(), "Default maxFileSize should be 10 MB");
        // When – we set a new max file size
        policy.setMaxFileSize(newMaxSize);
        // Then – the internal field should reflect the new value
        FileSize actualSize = policy.getMaxFileSize();
        assertNotNull(actualSize, "After setting, maxFileSize should not be null");
        assertSame(newMaxSize, actualSize, "The maxFileSize reference should be the one supplied to setMaxFileSize");
        assertEquals(newMaxSize.getSize(), actualSize.getSize(), "The numeric value of maxFileSize should match the supplied value");
    }

    @Test
    void setMaxFileSize_withZeroSize_shouldAcceptValue() {
        // Given
        FileSize zeroSize = new FileSize(0L);
        // When
        policy.setMaxFileSize(zeroSize);
        // Then
        assertEquals(0L, policy.getMaxFileSize().getSize(), "Policy should store a zero size when set");
    }

    @Test
    void setMaxFileSize_withNegativeSize_shouldStoreNegativeValue() {
        // Given
        FileSize negativeSize = new FileSize(-1L);
        // When
        policy.setMaxFileSize(negativeSize);
        // Then
        assertEquals(-1L, policy.getMaxFileSize().getSize(), "Policy should store the negative size as provided");
    }

    @ParameterizedTest(name = "setMaxFileSize({1}) should be reflected by getMaxFileSize()")
    @MethodSource("maxFileSizeProvider")
    void testSetMaxFileSizeParameterized(FileSize inputSize, String description) {
        // -------------------------------------------------
        // Given – a fresh policy (handled by @BeforeEach)
        // -------------------------------------------------
        // No extra arrangement needed; 'inputSize' may be null.
        // -------------------------------------------------
        // When – invoke the setter with the supplied value
        // -------------------------------------------------
        policy.setMaxFileSize(inputSize);
        // -------------------------------------------------
        // Then – the getter must return the exact same reference
        // -------------------------------------------------
        FileSize returned = policy.getMaxFileSize();
        if (inputSize == null) {
            // The contract (as exercised by the JSON case) allows null.
            assertNull(returned, "Getter should return null when setter was given null");
        } else {
            assertNotNull(returned, "Getter should not return null for non‑null input");
            assertSame(inputSize, returned, "Getter should return the exact instance supplied to the setter");
            assertEquals(inputSize.getSize(), returned.getSize(), "Numeric value should match the value set");
        }
    }
}