package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.File;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_rollover_Test {

    /**
     * Instance under test
     */
    private TimeBasedRollingPolicy<Object> policy;

    /**
     * Mocks for collaborators
     */
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy;

    @Mock
    private Compressor mockCompressor;

    @Mock
    private ArchiveRemover mockArchiveRemover;

    @Mock
    private Future<?> mockFuture;

    @Mock
    private RenameUtil mockRenameUtil;

    /**
     * Simple data holder for the parameterised tests.
     */
    private static final class Params {

        final CompressionMode compressionMode;

        final File parentsRawFileProperty;

        final ArchiveRemover archiveRemover;

        final String description;

        final boolean expectRename;

        final boolean expectAsyncCompress;

        final boolean expectRenameAndCompress;

        final boolean expectCleanAsync;

        final Class<? extends Throwable> expectedException;

        Params(CompressionMode compressionMode, File parentsRawFileProperty, ArchiveRemover archiveRemover, String description, boolean expectRename, boolean expectAsyncCompress, boolean expectRenameAndCompress, boolean expectCleanAsync, Class<? extends Throwable> expectedException) {
            this.compressionMode = compressionMode;
            this.parentsRawFileProperty = parentsRawFileProperty;
            this.archiveRemover = archiveRemover;
            this.description = description;
            this.expectRename = expectRename;
            this.expectAsyncCompress = expectAsyncCompress;
            this.expectRenameAndCompress = expectRenameAndCompress;
            this.expectCleanAsync = expectCleanAsync;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TimeBasedRollingPolicy<>();
        // inject the mocked naming policy (package‑private, so we can set it directly)
        policy.timeBasedFileNamingAndTriggeringPolicy = mockNamingPolicy;
        // default behaviour for the naming policy
        when(mockNamingPolicy.getElapsedPeriodsFileName()).thenReturn("/tmp/rolled.log");
        when(mockNamingPolicy.getCurrentTime()).thenReturn(System.currentTimeMillis());
        // inject a mock RenameUtil – the real implementation touches the file system
        setField(policy, "renameUtil", mockRenameUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid thread leaks
        policy.stop();
    }

    /**
     * Helper to set private / package‑private fields via reflection
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Utility to read a field value via reflection (used in assertions).
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Params> compressionNoneScenarios() {
        return Stream.of(new Params(CompressionMode.NONE, new File("/tmp/parent.log"), null, "NONE + parent + no archive", true, false, false, false, null), new Params(CompressionMode.NONE, new File("/tmp/parent.log"), mock(ArchiveRemover.class), "NONE + parent + archive", true, false, false, true, null), new Params(CompressionMode.NONE, null, null, "NONE + no parent + no archive", false, false, false, false, null), new Params(CompressionMode.NONE, null, mock(ArchiveRemover.class), "NONE + no parent + archive", false, false, false, true, null));
    }

    private static Stream<Params> compressionOtherScenarios() {
        return Stream.of(// parent == null
        new Params(CompressionMode.GZ, null, null, "GZ + no parent + no archive", false, true, false, false, null), new Params(CompressionMode.GZ, null, mock(ArchiveRemover.class), "GZ + no parent + archive", false, true, false, true, null), // parent != null
        new Params(CompressionMode.GZ, new File("/tmp/parent.log"), null, "GZ + parent + no archive", false, false, true, false, null), new Params(CompressionMode.GZ, new File("/tmp/parent.log"), mock(ArchiveRemover.class), "GZ + parent + archive", false, false, true, true, null), // same set for ZIP to ensure the enum handling is generic
        new Params(CompressionMode.ZIP, null, null, "ZIP + no parent + no archive", false, true, false, false, null), new Params(CompressionMode.ZIP, null, mock(ArchiveRemover.class), "ZIP + no parent + archive", false, true, false, true, null), new Params(CompressionMode.ZIP, new File("/tmp/parent.log"), null, "ZIP + parent + no archive", false, false, true, false, null), new Params(CompressionMode.ZIP, new File("/tmp/parent.log"), mock(ArchiveRemover.class), "ZIP + parent + archive", false, false, true, true, null));
    }

    /**
     * Scenario: compression mode is NONE and there is no parent raw file property.
     * Expected: no rename is performed and no compression is triggered.
     */
    @Test
    void rollover_whenNoCompressionAndNoParentsRawFileProperty_doesNothing() throws Exception {
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        assertDoesNotThrow(() -> policy.rollover());
        assertNull(getField(policy, "compressor"));
    }

    /**
     * Scenario: compression mode is GZ, there is no parent raw file property.
     * Expected: asyncCompress is invoked with the elapsed file name.
     */
//     @Test
//     void rollover_whenCompressionAndNoParentsRawFileProperty_compressesAsync() throws Exception {
//         setField(policy, "compressionMode", CompressionMode.GZ);
//         setField(policy, "compressor", mockCompressor);
//         when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn((Future<?>) mockFuture);
//         setField(policy, "parentsRawFileProperty", null);
//         policy.rollover();
//         verify(mockCompressor, times(1)).asyncCompress(eq("/tmp/rolled.log"), eq("/tmp/rolled.log"), eq("rolled.log"));
//     }

    /**
     * Scenario: compression mode is GZ, a parent raw file property is present.
     * Expected: renameRawAndAsyncCompress is called (delegated to the private method).
     * We verify the interaction by spying on the policy instance.
     */
//     @Test
//     void rollover_whenCompressionAndParentsRawFileProperty_renamesAndCompresses() throws Exception {
//         setField(policy, "compressionMode", CompressionMode.GZ);
//         setField(policy, "compressor", mockCompressor);
//         when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn((Future<?>) mockFuture);
//         setField(policy, "parentsRawFileProperty", new File("/tmp/parent.log"));
//         TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
//         doReturn(mockFuture).when(spyPolicy).renameRawAndAsyncCompress(anyString(), anyString());
//         spyPolicy.rollover();
//         verify(spyPolicy, times(1)).renameRawAndAsyncCompress(eq("/tmp/rolled.log"), eq("rolled.log"));
//     }

    /**
     * Scenario: an ArchiveRemover is configured.
     * Expected: cleanAsynchronously is invoked with the current instant.
     */
//     @Test
//     void rollover_whenArchiveRemoverPresent_triggersAsyncClean() throws Exception {
//         setField(policy, "compressionMode", CompressionMode.NONE);
//         setField(policy, "parentsRawFileProperty", null);
//         setField(policy, "archiveRemover", mockArchiveRemover);
//         when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn((Future<?>) mockFuture);
//         policy.rollover();
//         ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
//         verify(mockArchiveRemover, times(1)).cleanAsynchronously(instantCaptor.capture());
//         long expectedMillis = mockNamingPolicy.getCurrentTime();
//         assertEquals(expectedMillis, instantCaptor.getValue().toEpochMilli());
//     }

    /* --------------------------------------------------------------
     *  Parameterized tests covering the matrix above
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("compressionNoneScenarios")
//     void rollover_CompressionNone_VariousParentsAndArchive(Params p) throws Exception {
//         setField(policy, "compressionMode", p.compressionMode);
//         setField(policy, "parentsRawFileProperty", p.parentsRawFileProperty);
//         setField(policy, "archiveRemover", p.archiveRemover);
//         if (p.expectedException != null) {
//             assertThrows(p.expectedException, () -> policy.rollover());
//             return;
//         } else {
//             assertDoesNotThrow(() -> policy.rollover());
//         }
//         // rename behaviour
//         if (p.expectRename) {
//             verify(mockRenameUtil, times(1)).rename(eq(p.parentsRawFileProperty), eq(new File("/tmp/rolled.log")));
//         } else {
//             verify(mockRenameUtil, never()).rename(any(), any());
//         }
//         // compression behaviour
//         if (p.expectAsyncCompress) {
//             verify(mockCompressor, times(1)).asyncCompress(eq("/tmp/rolled.log"), eq("/tmp/rolled.log"), eq("rolled.log"));
//             assertSame(mockFuture, getField(policy, "compressionFuture"));
//         } else {
//             assertNull(getField(policy, "compressionFuture"));
//         }
//         // rename‑and‑compress behaviour
//         if (p.expectRenameAndCompress) {
//             TimeBasedRollingPolicy<Object> spy = spy(policy);
//             doReturn(mockFuture).when(spy).renameRawAndAsyncCompress(anyString(), anyString());
//             setField(spy, "compressionMode", p.compressionMode);
//             setField(spy, "parentsRawFileProperty", p.parentsRawFileProperty);
//             setField(spy, "archiveRemover", p.archiveRemover);
//             spy.rollover();
//             verify(spy, times(1)).renameRawAndAsyncCompress(eq("/tmp/rolled.log"), eq("rolled.log"));
//             assertSame(mockFuture, getField(spy, "compressionFuture"));
//         }
//         // archive removal behaviour
//         if (p.expectCleanAsync) {
//             verify(p.archiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
//             assertSame(mockFuture, getField(policy, "cleanUpFuture"));
//         } else {
//             assertNull(getField(policy, "cleanUpFuture"));
//         }
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("compressionOtherScenarios")
//     void rollover_CompressionOther_VariousParentsAndArchive(Params p) throws Exception {
//         setField(policy, "compressionMode", p.compressionMode);
//         setField(policy, "parentsRawFileProperty", p.parentsRawFileProperty);
//         setField(policy, "archiveRemover", p.archiveRemover);
//         setField(policy, "compressor", mockCompressor);
//         when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn((Future<?>) mockFuture);
//         if (p.expectedException != null) {
//             assertThrows(p.expectedException, () -> policy.rollover());
//             return;
//         } else {
//             assertDoesNotThrow(() -> policy.rollover());
//         }
//         if (p.expectRename) {
//             verify(mockRenameUtil, times(1)).rename(eq(p.parentsRawFileProperty), eq(new File("/tmp/rolled.log")));
//         } else {
//             verify(mockRenameUtil, never()).rename(any(), any());
//         }
//         if (p.expectAsyncCompress) {
//             verify(mockCompressor, times(1)).asyncCompress(eq("/tmp/rolled.log"), eq("/tmp/rolled.log"), eq("rolled.log"));
//             assertSame(mockFuture, getField(policy, "compressionFuture"));
//         } else {
//             assertNull(getField(policy, "compressionFuture"));
//         }
//         if (p.expectRenameAndCompress) {
//             TimeBasedRollingPolicy<Object> spy = spy(policy);
//             doReturn(mockFuture).when(spy).renameRawAndAsyncCompress(anyString(), anyString());
//             setField(spy, "compressionMode", p.compressionMode);
//             setField(spy, "parentsRawFileProperty", p.parentsRawFileProperty);
//             setField(spy, "archiveRemover", p.archiveRemover);
//             spy.rollover();
//             verify(spy, times(1)).renameRawAndAsyncCompress(eq("/tmp/rolled.log"), eq("rolled.log"));
//             assertSame(mockFuture, getField(spy, "compressionFuture"));
//         }
//         if (p.expectCleanAsync) {
//             verify(p.archiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
//             assertSame(mockFuture, getField(policy, "cleanUpFuture"));
//         } else {
//             assertNull(getField(policy, "cleanUpFuture"));
//         }
//     }

    @Test
    void rollover_nullNamingPolicy_throws_NullPointerException() {
        setField(policy, "timeBasedFileNamingAndTriggeringPolicy", null);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void rollover_namingPolicyReturnsNullFileName_throws_NullPointerException() {
        when(mockNamingPolicy.getElapsedPeriodsFileName()).thenReturn(null);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void rollover_compressionEnabledButCompressorNull_throws_NullPointerException() {
        setField(policy, "compressionMode", CompressionMode.GZ);
        setField(policy, "parentsRawFileProperty", null);
        setField(policy, "compressor", null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void rollover_archiveRemoverThrowsRuntimeException_propagates() {
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        setField(policy, "archiveRemover", mockArchiveRemover);
        when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.rollover());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void rollover_renameRawAndAsyncCompressThrowsRolloverFailure_propagates() throws Exception {
        setField(policy, "compressionMode", CompressionMode.ZIP);
        setField(policy, "parentsRawFileProperty", new File("/tmp/parent.log"));
        setField(policy, "compressor", mockCompressor);
        TimeBasedRollingPolicy<Object> spy = spy(policy);
        doThrow(new RolloverFailure("forced failure")).when(spy).renameRawAndAsyncCompress(anyString(), anyString());
        RolloverFailure failure = assertThrows(RolloverFailure.class, spy::rollover);
        assertEquals("forced failure", failure.getMessage());
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks for fields after successful execution
     * -------------------------------------------------------------- */
//     @Test
//     void rollover_successfulCompressionSetsCompressionFuture() throws Exception {
//         setField(policy, "compressionMode", CompressionMode.GZ);
//         setField(policy, "parentsRawFileProperty", null);
//         setField(policy, "compressor", mockCompressor);
//         when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn((Future<?>) mockFuture);
//         policy.rollover();
//         assertSame(mockFuture, getField(policy, "compressionFuture"));
//         assertNull(getField(policy, "cleanUpFuture"));
//     }

//     @Test
//     void rollover_successfulArchiveRemovalSetsCleanUpFuture() throws Exception {
//         setField(policy, "compressionMode", CompressionMode.NONE);
//         setField(policy, "parentsRawFileProperty", null);
//         setField(policy, "archiveRemover", mockArchiveRemover);
//         when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn((Future<?>) mockFuture);
//         policy.rollover();
//         assertSame(mockFuture, getField(policy, "cleanUpFuture"));
//         assertNull(getField(policy, "compressionFuture"));
//     }
}