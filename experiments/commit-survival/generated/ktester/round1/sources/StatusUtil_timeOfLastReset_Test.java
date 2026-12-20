package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.CoreConstants;

@ExtendWith(MockitoExtension.class)
class StatusUtil_timeOfLastReset_Test {

    @Mock
    StatusManager // dependency of StatusUtil
    statusManager;

    @InjectMocks
    StatusUtil // class under test, created with the mocked StatusManager
    statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates the mocks and injects them.
        // Ensure the mock is clean before each test.
        reset(statusManager);
    }

    private static Stream<Arguments> multipleResetScenarios() {
        // Scenario 1: two resets, the later one is at the end of the list.
        Status resetOld = mock(Status.class);
        when(resetOld.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(resetOld.getTimestamp()).thenReturn(1622547700000L);
        Status resetNew = mock(Status.class);
        when(resetNew.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(resetNew.getTimestamp()).thenReturn(1622547800000L);
        List<Status> list1 = new ArrayList<>();
        list1.add(resetOld);
        // most recent – should be returned
        list1.add(resetNew);
        // Scenario 2: three resets, the most recent is not the last element.
        Status resetA = mock(Status.class);
        when(resetA.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(resetA.getTimestamp()).thenReturn(1622547600000L);
        Status resetB = mock(Status.class);
        when(resetB.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(resetB.getTimestamp()).thenReturn(1622547700000L);
        Status resetC = mock(Status.class);
        when(resetC.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(resetC.getTimestamp()).thenReturn(1622547750000L);
        Status nonReset = mock(Status.class);
        when(nonReset.getMessage()).thenReturn("some other message");
        when(nonReset.getTimestamp()).thenReturn(1622547800000L);
        List<Status> list2 = new ArrayList<>();
        list2.add(resetA);
        list2.add(resetB);
        // later non‑reset should be ignored
        list2.add(nonReset);
        // most recent reset (closest to end)
        list2.add(resetC);
        return Stream.of(Arguments.of(list1, 1622547800000L, "multiple resets – last element is the most recent"), Arguments.of(list2, 1622547750000L, "multiple resets with later non‑reset – should pick the reset closest to the end"));
    }

    @Test
    void emptyStatusListShouldResultInNotFound_whenListIsNull() {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(null);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "When the status list is null the method must return -1");
    }

    @Test
    void emptyStatusListShouldResultInNotFound_whenListIsEmpty() {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "When the status list is empty the method must return -1");
    }

    @Test
    void withoutResetsStatusUtilShouldReturnNotFound() {
        // given – a list that contains statuses but none with the reset prefix
        Status s1 = mock(Status.class);
        lenient().when(s1.getMessage()).thenReturn("some info");
        lenient().when(s1.getTimestamp()).thenReturn(1000L);
        Status s2 = mock(Status.class);
        lenient().when(s2.getMessage()).thenReturn("another info");
        lenient().when(s2.getTimestamp()).thenReturn(2000L);
        List<Status> list = new ArrayList<>();
        list.add(s1);
        list.add(s2);
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "If no reset message is present the method must return -1");
    }

    @Test
    void statusListShouldReturnLastResetTime() {
        // given – three statuses, the middle one is a reset message
        Status info1 = mock(Status.class);
        lenient().when(info1.getMessage()).thenReturn("first info");
        lenient().when(info1.getTimestamp()).thenReturn(1000L);
        long resetTimestamp = System.currentTimeMillis();
        Status reset = mock(Status.class);
        when(reset.getMessage()).thenReturn(CoreConstants.RESET_MSG_PREFIX);
        when(reset.getTimestamp()).thenReturn(resetTimestamp);
        Status info2 = mock(Status.class);
        lenient().when(info2.getMessage()).thenReturn("last info");
        lenient().when(info2.getTimestamp()).thenReturn(resetTimestamp + 10_000L);
        List<Status> list = new ArrayList<>();
        // index 0
        list.add(info1);
        // index 1 – this is the reset we expect to be found
        list.add(reset);
        // index 2
        list.add(info2);
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertTrue(result >= resetTimestamp, "The returned timestamp should be the reset timestamp or a later one (if another reset appears later)");
        assertEquals(resetTimestamp, result, "The method must return the timestamp of the most recent reset message");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("multipleResetScenarios")
    void shouldReturnTimestampOfMostRecentReset(List<Status> statusList, long expectedTimestamp, String description) {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(expectedTimestamp, result, "Expected the timestamp of the most recent reset according to the scenario");
    }

    @Test
    void whenStatusUtilSmIsNull_timeOfLastResetThrowsNullPointerException() throws Exception {
        // Use reflection to nullify the injected StatusManager (field name: sm)
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(statusUtil, null);
        // No need to stub the mock – the method will attempt to call sm.getCopyOfStatusList()
        // and should throw NPE.
        assertThrows(NullPointerException.class, () -> statusUtil.timeOfLastReset(), "If the internal StatusManager (sm) is null, a NullPointerException must be thrown");
    }

    @Test
    void whenStatusListContainsNullElement_timeOfLastResetThrowsNullPointerException() {
        // given – list with a valid status followed by a null entry
        Status valid = mock(Status.class);
        lenient().when(valid.getMessage()).thenReturn("valid");
        lenient().when(valid.getTimestamp()).thenReturn(123L);
        List<Status> list = new ArrayList<>();
        list.add(valid);
        // this will cause NPE when the method accesses getMessage()
        list.add(null);
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.timeOfLastReset(), "A null element inside the status list should cause a NullPointerException");
    }

    @Test
    void whenStatusManagerThrowsIllegalStateException_timeOfLastResetPropagatesIt() {
        // given – mock throws IllegalStateException
        when(statusManager.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> statusUtil.timeOfLastReset(), "Exceptions from StatusManager must propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }
}
