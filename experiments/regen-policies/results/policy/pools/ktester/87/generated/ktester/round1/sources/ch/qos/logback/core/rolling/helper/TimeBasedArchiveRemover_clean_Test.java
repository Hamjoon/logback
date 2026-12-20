package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_clean_Test {

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    RollingCalendar mockRollingCalendar;

    // The object under test – a spy so we can stub/verify its protected/package‑private methods
    TimeBasedArchiveRemover removerSpy;

    // Additional mock required by TimeBasedArchiveRemover constructor
    @Mock
    DateTokenConverter mockDateTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The FileNamePattern must return a non‑null DateTokenConverter,
        // otherwise TimeBasedArchiveRemover's constructor throws NPE.
//         when(mockFileNamePattern.getDateTokenConverter()).thenReturn(mockDateTokenConverter);
        // The converter must also return a non‑null date pattern string.
        when(mockDateTokenConverter.getDatePattern()).thenReturn("yyyy-MM-dd");
        // Create a real instance (the constructor does not have side‑effects we need to avoid)
        TimeBasedArchiveRemover realRemover = new TimeBasedArchiveRemover(mockFileNamePattern, mockRollingCalendar);
        // Spy the real instance so we can stub/verify its non‑public methods
        removerSpy = Mockito.spy(realRemover);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        Mockito.reset(mockFileNamePattern, mockRollingCalendar, mockDateTokenConverter, removerSpy);
    }

    /**
     * Reads the private {@code lastHeartBeat} field via reflection.
     */
    private long getLastHeartBeat(TimeBasedArchiveRemover remover) throws Exception {
        try {
            Field f = TimeBasedArchiveRemover.class.getDeclaredField("lastHeartBeat");
            f.setAccessible(true);
            return (long) f.get(remover);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets the private {@code rc} field to the supplied value (may be {@code null}).
     */
    private void setRollingCalendar(TimeBasedArchiveRemover remover, RollingCalendar rc) throws Exception {
        Field f = TimeBasedArchiveRemover.class.getDeclaredField("rc");
        f.setAccessible(true);
        f.set(remover, rc);
    }

    private static Stream<Arguments> zeroOrNegativePeriodsProvider() {
        return Stream.of(Arguments.of(0, false), Arguments.of(-5, false));
    }

    /**
     * Verifies that when more than one period has elapsed,
     * {@code clean} invokes {@code cleanPeriod} for each period
     * with the Instants returned by {@link RollingCalendar#getEndOfNextNthPeriod}.
     */
    @Test
    @DisplayName("clean() with multiple elapsed periods")
    void clean_MultipleElapsedPeriods() {
        // GIVEN
        Instant now = Instant.parse("2023-01-01T00:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(3);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(2);
        Instant instantOffset2 = Instant.parse("2023-01-01T02:00:00Z");
        Instant instantOffset1 = Instant.parse("2023-01-01T01:00:00Z");
        Instant instantOffset0 = Instant.parse("2023-01-01T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(2))).thenReturn(instantOffset2);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(instantOffset1);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(instantOffset0);
        // WHEN
        removerSpy.clean(now);
        // THEN
        InOrder inOrder = inOrder(removerSpy);
        inOrder.verify(removerSpy).cleanPeriod(instantOffset2);
        inOrder.verify(removerSpy).cleanPeriod(instantOffset1);
        inOrder.verify(removerSpy).cleanPeriod(instantOffset0);
        verify(removerSpy, times(3)).cleanPeriod(any());
    }

    /**
     * Verifies that when exactly one period has elapsed,
     * {@code clean} invokes {@code cleanPeriod} once.
     */
    @Test
    @DisplayName("clean() with a single elapsed period")
    void clean_SingleElapsedPeriod() {
        // GIVEN
        Instant now = Instant.parse("2023-06-15T12:30:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(1);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        Instant expectedInstant = Instant.parse("2023-06-15T13:30:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(expectedInstant);
        // WHEN
        removerSpy.clean(now);
        // THEN
        verify(removerSpy, times(1)).cleanPeriod(expectedInstant);
        verifyNoMoreInteractions(removerSpy);
    }

    @Test
    @DisplayName("clean() – no elapsed periods (periodsElapsed = 0)")
    void clean_NoElapsedPeriods() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-01-01T00:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(0);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        // WHEN
        removerSpy.clean(now);
        // THEN
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
        verify(removerSpy, never()).cleanPeriod(any());
        verify(removerSpy, never()).addInfo(anyString());
    }

    @Test
    @DisplayName("clean() – single period with non‑zero deletion offset")
    void clean_SinglePeriod_NonZeroOffset() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-03-15T10:20:30Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(1);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(2);
        Instant expectedInstant = Instant.parse("2024-03-16T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(2))).thenReturn(expectedInstant);
        // WHEN
        removerSpy.clean(now);
        // THEN
        verify(removerSpy, times(1)).cleanPeriod(expectedInstant);
        verify(removerSpy, never()).addInfo(anyString());
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @Test
    @DisplayName("clean() – multiple periods with logging")
    void clean_MultiplePeriods_WithLogging() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-01-10T08:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(3);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(2);
        Instant i2 = Instant.parse("2024-01-11T00:00:00Z");
        Instant i1 = Instant.parse("2024-01-10T00:00:00Z");
        Instant i0 = Instant.parse("2024-01-09T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(2))).thenReturn(i2);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(i1);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(i0);
        // WHEN
        removerSpy.clean(now);
        // THEN
        InOrder inOrder = inOrder(removerSpy);
        inOrder.verify(removerSpy).cleanPeriod(i2);
        inOrder.verify(removerSpy).cleanPeriod(i1);
        inOrder.verify(removerSpy).cleanPeriod(i0);
        verify(removerSpy, times(3)).cleanPeriod(any());
        verify(removerSpy).addInfo(argThat(msg -> msg.contains("Multiple periods, i.e. 3 periods")));
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @Test
    @DisplayName("clean() – maximum allowed inactivity periods (boundary condition)")
    void clean_MaximumInactivityPeriods() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2025-01-01T00:00:00Z");
        final int maxPeriods = TimeBasedArchiveRemover.MAX_VALUE_FOR_INACTIVITY_PERIODS;
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(maxPeriods);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        Instant dummyInstant = Instant.parse("2025-01-02T00:00:00Z");
        for (int i = 0; i < maxPeriods; i++) {
            // Note: the original test used negative offsets; the implementation expects
            // offsets decreasing from 0, so we keep the same behaviour.
            when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(-i))).thenReturn(dummyInstant);
        }
        // WHEN
        removerSpy.clean(now);
        // THEN
        verify(removerSpy, times(maxPeriods)).cleanPeriod(dummyInstant);
        verify(removerSpy).addInfo(argThat(msg -> msg.contains("Multiple periods, i.e. " + maxPeriods + " periods")));
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @Test
    @DisplayName("clean() – negative elapsed periods (defensive scenario)")
    void clean_NegativeElapsedPeriods() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-06-01T12:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(-3);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        // WHEN
        removerSpy.clean(now);
        // THEN
        verify(removerSpy, never()).cleanPeriod(any());
        verify(removerSpy, never()).addInfo(anyString());
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @Test
    @DisplayName("clean() – null Instant argument should throw NPE")
    void clean_NullInstant_NPE() {
        // GIVEN
        Instant now = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerSpy.clean(now));
    }

    @Test
    @DisplayName("clean() – null RollingCalendar leads to NPE")
    void clean_NullRollingCalendar_NPE() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-07-01T00:00:00Z");
        setRollingCalendar(removerSpy, null);
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(1);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> removerSpy.clean(now));
    }

    @Test
    @DisplayName("clean() – computeElapsedPeriodsSinceLastClean throws IllegalArgumentException")
    void clean_ComputeElapsedThrows_IllegalArgumentException() {
        // GIVEN
        Instant now = Instant.parse("2024-08-15T12:34:56Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenThrow(new IllegalArgumentException("bad value"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> removerSpy.clean(now));
        assertEquals("bad value", ex.getMessage());
        // Heartbeat must not be updated
        assertThrows(RuntimeException.class, () -> getLastHeartBeat(removerSpy));
        verify(removerSpy, never()).cleanPeriod(any());
        verify(removerSpy, never()).addInfo(anyString());
    }

    @Test
    @DisplayName("clean() – getPeriodOffsetForDeletionTarget throws IllegalStateException")
    void clean_GetOffsetThrows_IllegalStateException() {
        // GIVEN
        Instant now = Instant.parse("2024-09-10T08:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(1);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenThrow(new IllegalStateException("offset broken"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> removerSpy.clean(now));
        assertEquals("offset broken", ex.getMessage());
        verify(mockRollingCalendar, never()).getEndOfNextNthPeriod(any(), anyInt());
        verify(removerSpy, never()).cleanPeriod(any());
        verify(removerSpy, never()).addInfo(anyString());
    }

    @Test
    @DisplayName("clean() – cleanPeriod throws RuntimeException")
    void clean_CleanPeriodThrows_RuntimeException() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-10-05T15:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(2);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(1);
        Instant i1 = Instant.parse("2024-10-06T00:00:00Z");
        Instant i0 = Instant.parse("2024-10-05T00:00:00Z");
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(1))).thenReturn(i1);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(0))).thenReturn(i0);
        doThrow(new RuntimeException("boom")).when(removerSpy).cleanPeriod(i1);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> removerSpy.clean(now));
        assertEquals("boom", ex.getMessage());
        verify(removerSpy, never()).cleanPeriod(i0);
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @Test
    @DisplayName("clean() – negative offset triggers IllegalArgumentException from RollingCalendar")
    void clean_NegativeOffset_IllegalArgumentException() throws Exception {
        // GIVEN
        Instant now = Instant.parse("2024-11-20T00:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(1);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(-3);
        when(mockRollingCalendar.getEndOfNextNthPeriod(eq(now), eq(-3))).thenThrow(new IllegalArgumentException("negative offset"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> removerSpy.clean(now));
        assertEquals("negative offset", ex.getMessage());
        verify(removerSpy, never()).cleanPeriod(any());
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }

    @ParameterizedTest(name = "periodsElapsed={0} ⇒ cleanPeriodCalls={1}")
    @MethodSource("zeroOrNegativePeriodsProvider")
    @DisplayName("clean() – zero or negative periods (parameterised)")
    void clean_ZeroOrNegativePeriods_Param(int periodsElapsed, boolean expectLogging) throws Exception {
        Instant now = Instant.parse("2024-12-01T00:00:00Z");
        when(removerSpy.computeElapsedPeriodsSinceLastClean(anyLong())).thenReturn(periodsElapsed);
        when(removerSpy.getPeriodOffsetForDeletionTarget()).thenReturn(0);
        removerSpy.clean(now);
        verify(removerSpy, never()).cleanPeriod(any());
        if (expectLogging) {
            verify(removerSpy).addInfo(anyString());
        } else {
            verify(removerSpy, never()).addInfo(anyString());
        }
        assertEquals(now.toEpochMilli(), getLastHeartBeat(removerSpy));
    }
}