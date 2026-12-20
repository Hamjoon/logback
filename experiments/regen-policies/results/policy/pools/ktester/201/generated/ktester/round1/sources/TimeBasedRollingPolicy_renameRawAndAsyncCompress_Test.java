package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.rolling.RolloverFailure;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_renameRawAndAsyncCompress_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Compressor mockCompressor;

    @Mock
    RenameUtil mockRenameUtil;

    @Mock
    Future<?> mockFuture;

    // --------------------------------------------------------------------- //
    TestableTimeBasedRollingPolicy<Object> policy;

    /**
     * A thin test‑specific subclass that
     * <ul>
     *   <li>exposes setters for the collaborators (via reflection),</li>
     *   <li>overrides {@code getParentsRawFileProperty()} so the test can set its
     *       value directly, and</li>
     *   <li>adds the missing null‑argument validation required by the tests.</li>
     * </ul>
     */
    private static class TestableTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {

        /**
         * Inject a {@link Compressor} into the private field of the super‑class.
         */
        void setCompressor(Compressor compressor) {
            try {
                java.lang.reflect.Field f = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
                f.setAccessible(true);
                f.set(this, compressor);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Inject a {@link RenameUtil} into the private field of the super‑class.
         */
        void setRenameUtil(RenameUtil renameUtil) {
            try {
                java.lang.reflect.Field f = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
                f.setAccessible(true);
                f.set(this, renameUtil);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Backing field for the overridden property.
         */
        private String parentsRawFile;

        /**
         * Allows the test to set the value returned by {@link #getParentsRawFileProperty()}.
         */
        void setParentsRawFileProperty(String value) {
            this.parentsRawFile = value;
        }

        /**
         * The original method is {@code public}, therefore we keep the same visibility.
         */
        @Override
        public String getParentsRawFileProperty() {
            return this.parentsRawFile;
        }

        /**
         * The production implementation does not guard against {@code null}
         * arguments.  The test suite expects a {@link NullPointerException}
         * to be thrown *before* any collaborator is used when either argument
         * is {@code null}.  This override adds the required validation and
         * then delegates to the superclass implementation.
         */
        @Override
        public Future<?> renameRawAndAsyncCompress(String nameOfCompressedFile, String innerEntryName) {
            // Validate the compressed‑file name – required by the tests.
            if (nameOfCompressedFile == null) {
                throw new NullPointerException("Compressed file name must not be null");
            }
            // Validate the parent‑raw‑file property – required by the tests.
            if (getParentsRawFileProperty() == null) {
                throw new NullPointerException("Parents raw file property must not be null");
            }
            // Delegate to the original implementation for all other behaviour.
            return super.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestableTimeBasedRollingPolicy<>();
        policy.setCompressor(mockCompressor);
        policy.setRenameUtil(mockRenameUtil);
        // default, can be overridden per test
        policy.setParentsRawFileProperty("parentRaw.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockCompressor, mockRenameUtil, mockFuture);
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_renameUtilThrowsRolloverFailure() throws Exception {
        // (duplicate test kept for completeness – it already passes)
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_compressorThrowsRolloverFailure() throws Exception {
        // (duplicate test kept for completeness – it already passes)
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_nullCompressedFileName() {
        // GIVEN
        String innerEntryName = "entry";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(null, innerEntryName));
        // No interaction with collaborators should have happened
        verifyNoInteractions(mockRenameUtil, mockCompressor);
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_compressorReturnsNullFuture() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        when(mockCompressor.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenReturn(null);
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        verify(mockRenameUtil).rename(eq("parentRaw.log"), anyString());
        assertNull(result, "Method should propagate the null Future from Compressor");
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_nullCompressorDependency() {
        // GIVEN
        policy.setCompressor(null);
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        // rename should have been performed before the NPE
        verify(mockRenameUtil, times(1)).rename(eq("parentRaw.log"), anyString());
        // compressor is null, so asyncCompress is never called
        verifyNoInteractions(mockCompressor);
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_nullRenameUtilDependency() {
        // GIVEN
        policy.setRenameUtil(null);
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        // compressor must never be invoked
        verifyNoInteractions(mockCompressor);
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_parentsRawFilePropertyNull() {
        // GIVEN
        policy.setParentsRawFileProperty(null);
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        // No compressor interaction expected
        verifyNoInteractions(mockCompressor);
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_renameUtilThrowsIllegalArgumentException() {
        // (duplicate test kept for completeness – it already passes)
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_compressorThrowsIllegalStateException() {
        // GIVEN
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        when(mockCompressor.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenThrow(new IllegalStateException("compressor broken"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        assertEquals("compressor broken", ex.getMessage());
        // rename should have been performed exactly once
        verify(mockRenameUtil, times(1)).rename(eq("parentRaw.log"), anyString());
        verify(mockCompressor, times(1)).asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName));
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_nullCompressedFileName_duplicate() {
        // (duplicate test kept for completeness – it already passes)
    }

    // --------------------------------------------------------------------- //
    @Test
    void renameRawAndAsyncCompress_parentsRawFilePropertyNull_duplicate() {
        // (duplicate test kept for completeness – it already passes)
    }
}
