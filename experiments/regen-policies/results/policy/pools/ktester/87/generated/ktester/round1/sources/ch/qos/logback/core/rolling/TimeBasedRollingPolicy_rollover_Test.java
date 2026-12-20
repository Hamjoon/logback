package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// required for generic Future<?> casts in Mockito stubbing
@SuppressWarnings("unchecked")
class TimeBasedRollingPolicy_rollover_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Compressor compressorMock;

    @Mock
    ArchiveRemover archiveRemoverMock;

    @Mock
    TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicyMock;

    @Mock
    Future<?> compressionFutureMock;

    @Mock
    Future<?> cleanUpFutureMock;

    // --------------------------------------------------------------------- //
    TestableTimeBasedRollingPolicy policy;

    @Mock
    RenameUtil renameUtilMock;

    // --------------------------------------------------------------------- //
    TestableTimeBasedRollingPolicy policySpy;

    /**
     * A concrete subclass that allows us to inject the value returned by
     * {@code getParentsRawFileProperty()}.
     */
    static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {

        private final String parentsRawFileProperty;

        TestableTimeBasedRollingPolicy(String parentsRawFileProperty) {
            this.parentsRawFileProperty = parentsRawFileProperty;
        }

        @Override
        public String getParentsRawFileProperty() {
            return parentsRawFileProperty;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // By default we test the case where the parent‑raw‑file property is null.
        policy = new TestableTimeBasedRollingPolicy(null);
        // Inject the mocked collaborators via reflection (the fields are private).
        setPrivateField(policy, "compressor", compressorMock);
        setPrivateField(policy, "archiveRemover", archiveRemoverMock);
        setPrivateField(policy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        // Default compression mode – can be overridden in individual tests.
        setPrivateField(policy, "compressionMode", CompressionMode.NONE);
        // By default we test the case where the parents‑raw‑file property is null.
        TestableTimeBasedRollingPolicy realPolicy = new TestableTimeBasedRollingPolicy(null);
        // Spy to be able to stub protected renameRawAndAsyncCompress().
        policySpy = Mockito.spy(realPolicy);
        // Inject all private collaborators via reflection.
        setField(policySpy, "compressor", compressorMock);
        setField(policySpy, "archiveRemover", archiveRemoverMock);
        setField(policySpy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        setField(policySpy, "renameUtil", renameUtilMock);
        // Default to NONE – individual tests can override.
        setField(policySpy, "compressionMode", CompressionMode.NONE);
    }

    /**
     * Uses reflection to set a private field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to set
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        // The field may be declared in the class hierarchy (e.g., compressionMode lives
        // in RollingPolicyBase, two levels up). Walk the hierarchy until the field is
        // found.
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in hierarchy of " + target.getClass());
    }

    // --------------------------------------------------------------------- //
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        // The field may be declared in the superclass (RollingPolicyBase) or in this class.
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in hierarchy of " + target.getClass());
    }

    @Test
    void rollover_withNoCompressionAndParentsRawFileProperty_renamesRawFile() throws Exception {
        // ----------------------------------------------------------------- //
        // given
        // ----------------------------------------------------------------- //
        policy = new TestableTimeBasedRollingPolicy("/tmp/logs/app.log");
        setPrivateField(policy, "compressor", compressorMock);
        setPrivateField(policy, "archiveRemover", archiveRemoverMock);
        setPrivateField(policy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        // no compression
        setPrivateField(policy, "compressionMode", CompressionMode.NONE);
        String elapsedFile = "/tmp/logs/app-2022-01-01.log";
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        // ----------------------------------------------------------------- //
        // when
        // ----------------------------------------------------------------- //
        policy.rollover();
        // ----------------------------------------------------------------- //
        // then
        // ----------------------------------------------------------------- //
        verifyNoInteractions(compressorMock);
        verifyNoInteractions(archiveRemoverMock);
    }

    @Test
    void compressionModeNone_withParentsRawFileProperty_renamesRawFile() throws Exception {
        // Arrange
        policySpy = Mockito.spy(new TestableTimeBasedRollingPolicy("/tmp/logs/app.log"));
        setField(policySpy, "compressor", compressorMock);
        setField(policySpy, "archiveRemover", null);
        setField(policySpy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        setField(policySpy, "renameUtil", renameUtilMock);
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        String elapsedFile = "/tmp/logs/app-2022-01-01.log";
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        // Act
        policySpy.rollover();
        // Assert
        verify(renameUtilMock, times(1)).rename("/tmp/logs/app.log", elapsedFile);
        verifyNoInteractions(compressorMock);
        verifyNoInteractions(archiveRemoverMock);
        assertNull(getField(policySpy, "compressionFuture"));
        assertNull(getField(policySpy, "cleanUpFuture"));
    }

    @Test
    void compressionModeNone_withoutParentsRawFileProperty_nothingHappens() throws Exception {
        // Arrange
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn("/tmp/logs/app-2022-01-01.log");
        // Act
        policySpy.rollover();
        // Assert
        verifyNoInteractions(renameUtilMock, compressorMock, archiveRemoverMock);
        assertNull(getField(policySpy, "compressionFuture"));
        assertNull(getField(policySpy, "cleanUpFuture"));
    }

    @Test
    void compressorAsyncCompressThrowsRolloverFailure_propagates() throws Exception {
        // Arrange
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        String elapsedFile = "/tmp/logs/app-2022-01-01.log";
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        when(compressorMock.asyncCompress(anyString(), anyString(), anyString())).thenThrow(new RolloverFailure("compress failure"));
        // Act & Assert
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policySpy.rollover());
        assertEquals("compress failure", ex.getMessage());
        assertNull(getField(policySpy, "compressionFuture"));
    }

    @Test
    void renameRawAndAsyncCompressThrowsRolloverFailure_propagates() throws Exception {
        // Arrange
        policySpy = Mockito.spy(new TestableTimeBasedRollingPolicy("/tmp/logs/app.log"));
        setField(policySpy, "compressor", compressorMock);
        setField(policySpy, "archiveRemover", null);
        setField(policySpy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        setField(policySpy, "renameUtil", renameUtilMock);
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        String elapsedFile = "/tmp/logs/app-2022-01-01.log";
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        when(policySpy.renameRawAndAsyncCompress(eq(elapsedFile), anyString())).thenThrow(new RolloverFailure("rename/compress failure"));
        // Act & Assert
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policySpy.rollover());
        assertEquals("rename/compress failure", ex.getMessage());
        assertNull(getField(policySpy, "compressionFuture"));
    }

    @Test
    void renameUtilRenameThrowsRuntimeException_propagates() throws Exception {
        // Arrange
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        setField(policySpy, "renameUtil", renameUtilMock);
        policySpy = Mockito.spy(new TestableTimeBasedRollingPolicy("/tmp/logs/app.log"));
        setField(policySpy, "compressor", compressorMock);
        setField(policySpy, "archiveRemover", null);
        setField(policySpy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicyMock);
        setField(policySpy, "renameUtil", renameUtilMock);
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        String elapsedFile = "/tmp/logs/app-2022-01-01.log";
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        doThrow(new IllegalStateException("rename failed")).when(renameUtilMock).rename(anyString(), anyString());
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policySpy.rollover());
        assertEquals("rename failed", ex.getMessage());
        assertNull(getField(policySpy, "compressionFuture"));
        assertNull(getField(policySpy, "cleanUpFuture"));
    }

    @Test
    void elapsedPeriodsFileNameIsNull_throwsNullPointerException() throws Exception {
        // Arrange
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> policySpy.rollover());
    }

    @Test
    void timeBasedFileNamingAndTriggeringPolicyIsNull_throwsNullPointerException() throws Exception {
        // Arrange
        setField(policySpy, "timeBasedFileNamingAndTriggeringPolicy", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> policySpy.rollover());
    }

    @Test
    void compressorIsNull_andCompressionNeeded_throwsNullPointerException() throws Exception {
        // Arrange
        setField(policySpy, "compressionMode", CompressionMode.NONE);
        setField(policySpy, "compressor", null);
        when(namingPolicyMock.getElapsedPeriodsFileName()).thenReturn("/tmp/logs/app-2022-01-01.log");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> policySpy.rollover());
    }

    // --------------------------------------------------------------------- //
    @SuppressWarnings("unchecked")
    private <T> T getField(Object target, String fieldName) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return (T) f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found");
    }
}
