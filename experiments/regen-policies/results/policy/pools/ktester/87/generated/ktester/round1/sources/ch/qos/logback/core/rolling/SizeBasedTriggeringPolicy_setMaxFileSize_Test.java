package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setMaxFileSize_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment
        policy = null;
    }

    /**
     * Supplies a small set of diverse {@link FileSize} instances for the
     *  parameterized test above.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> fileSizeProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new FileSize(0L), 0L), org.junit.jupiter.params.provider.Arguments.of(new FileSize(1L * 1024 * 1024), 1L * 1024 * 1024), org.junit.jupiter.params.provider.Arguments.of(FileSize.valueOf("2KB"), 2048L), // expectedSize ignored for null
        org.junit.jupiter.params.provider.Arguments.of(null, 0L));
    }

    @Test
    void setMaxFileSize_updatesInternalState() {
        // given: a new FileSize instance (e.g., 5 MB)
        long fiveMegabytes = 5L * 1024 * 1024;
        FileSize newSize = new FileSize(fiveMegabytes);
        // when: the setter is invoked
        policy.setMaxFileSize(newSize);
        // then: the getter should return the same FileSize instance (or an equal one)
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should not be null after setting a value");
        // FileSize exposes its underlying long value via getSize()
        assertEquals(fiveMegabytes, returned.getSize(), "maxFileSize should reflect the value supplied to setMaxFileSize");
    }

    @Test
    void setMaxFileSize_allowsNullValue() {
        // given: a null reference
        FileSize nullSize = null;
        // when: the setter is called with null
        policy.setMaxFileSize(nullSize);
        // then: the getter should also return null
        assertNull(policy.getMaxFileSize(), "maxFileSize should be null after setting a null value");
    }

    @Test
    void setMaxFileSize_zeroSizeIsAccepted() {
        // given: a FileSize representing 0 bytes
        FileSize zeroSize = new FileSize(0L);
        // when: we set it
        policy.setMaxFileSize(zeroSize);
        // then: the getter returns a FileSize with size 0
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should not be null when set to zero");
        assertEquals(0L, returned.getSize(), "maxFileSize should be zero after setting a zero‑size FileSize");
    }

    @Test
    void setMaxFileSize_multipleSuccessiveUpdates_lastValueWins() {
        // given: three different FileSize instances
        // 1 MiB
        FileSize first = new FileSize(1L * 1024 * 1024);
        // 3 MiB
        FileSize second = new FileSize(3L * 1024 * 1024);
        // 7 MiB
        FileSize third = new FileSize(7L * 1024 * 1024);
        // when: we invoke the setter three times
        policy.setMaxFileSize(first);
        policy.setMaxFileSize(second);
        policy.setMaxFileSize(third);
        // then: the getter reflects the last assigned value
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should not be null after updates");
        assertEquals(third.getSize(), returned.getSize(), "maxFileSize should equal the last assigned FileSize (7 MiB)");
    }

    @Test
    void setMaxFileSize_veryLargeSize_isStoredCorrectly() {
        // given: the maximum long value as a file size
        FileSize huge = new FileSize(Long.MAX_VALUE);
        // when: we set it
        policy.setMaxFileSize(huge);
        // then: the getter returns the same value
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should not be null for huge size");
        assertEquals(Long.MAX_VALUE, returned.getSize(), "maxFileSize should retain Long.MAX_VALUE after setting");
    }

    @Test
    void setMaxFileSize_stringBasedFileSize_isHandledCorrectly() {
        // given: a FileSize created from a textual representation ("2KB")
        // 2048 bytes
        FileSize fromString = FileSize.valueOf("2KB");
        // when: we set it
        policy.setMaxFileSize(fromString);
        // then: the getter returns a FileSize equal to 2048 bytes
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should not be null for string‑based value");
        assertEquals(2048L, returned.getSize(), "maxFileSize should equal 2 KB (2048 bytes) after setting from string");
    }

    @Test
    void setMaxFileSize_afterStartInvocation_isUnchanged() {
        // given: a specific max size
        // 4 MiB
        FileSize size = new FileSize(4L * 1024 * 1024);
        policy.setMaxFileSize(size);
        // when: the policy lifecycle is started
        policy.start();
        // then: the stored maxFileSize remains unchanged
        FileSize returned = policy.getMaxFileSize();
        assertNotNull(returned, "maxFileSize should still be non‑null after start()");
        assertEquals(size.getSize(), returned.getSize(), "maxFileSize should remain 4 MiB after start() invocation");
    }

    @ParameterizedTest(name = "[{index}] setMaxFileSize({0})")
    @MethodSource("fileSizeProvider")
    void setMaxFileSize_parameterized(FileSize input, long expectedSize) {
        // when
        policy.setMaxFileSize(input);
        // then
        FileSize result = policy.getMaxFileSize();
        if (input == null) {
            assertNull(result, "Expected null after setting null");
        } else {
            assertNotNull(result, "Result should not be null");
            assertEquals(expectedSize, result.getSize(), "Stored size should match the provided FileSize");
        }
    }
}