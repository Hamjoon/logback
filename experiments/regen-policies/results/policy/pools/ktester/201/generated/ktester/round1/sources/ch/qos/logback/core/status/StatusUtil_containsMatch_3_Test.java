package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_3_Test {

    /**
     * Mocked StatusManager that will be injected into the StatusUtil under test.
     */
    @Mock
    StatusManager statusManager;

    /**
     * The class under test – created with the mocked StatusManager.
     */
    StatusUtil statusUtil;

    /**
     * A reusable list that the mock will return; each test can modify its contents.
     */
    List<Status> statusList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for every test to avoid cross‑test contamination.
        statusList = new ArrayList<>();
        // Configure the mock to return the current list whenever the util asks for it.
        when(statusManager.getCopyOfStatusList()).thenAnswer(invocation -> new ArrayList<>(statusList));
        // Build the StatusUtil with the mocked manager.
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions happened.
        verifyNoMoreInteractions(statusManager);
    }

    /**
     * Verifies that a matching INFO status makes {@code containsMatch(int, String)} return {@code true}.
     */
    @Test
    void whenInfoStatusMatchesRegex_thenContainsMatchReturnsTrue() {
        // given
        statusList.add(new InfoStatus("operation completed successfully", this));
        // when
        boolean result = statusUtil.containsMatch(Status.INFO, "operation.*success");
        // then
        assertTrue(result);
        verify(statusManager).getCopyOfStatusList();
    }

    /**
     * Verifies that a status of a different level does not satisfy the search even if the message matches.
     */
    @Test
    void whenLevelDiffersFromStatusLevel_thenContainsMatchReturnsFalse() {
        // given – a WARN status whose message would match the regex
        statusList.add(new WarnStatus("potential problem detected", this));
        // when – we ask for an INFO level match
        boolean result = statusUtil.containsMatch(Status.INFO, "potential.*problem");
        // then
        assertFalse(result);
        verify(statusManager).getCopyOfStatusList();
    }

    /**
     * Verifies that a non‑matching regex yields {@code false} even when a status of the correct level exists.
     */
    @Test
    void whenRegexDoesNotMatchMessage_thenContainsMatchReturnsFalse() {
        // given
        statusList.add(new ErrorStatus("fatal error: out of memory", this));
        // when – looking for INFO level with a regex that does not match the ERROR message
        boolean result = statusUtil.containsMatch(Status.ERROR, "disk.*failure");
        // then
        assertFalse(result);
        verify(statusManager).getCopyOfStatusList();
    }

    /**
     * Verifies that an empty status list results in {@code false}.
     */
    @Test
    void whenStatusListIsEmpty_thenContainsMatchReturnsFalse() {
        // given – statusList is already empty
        // when
        boolean result = statusUtil.containsMatch(Status.WARN, ".*");
        // then
        assertFalse(result);
        verify(statusManager).getCopyOfStatusList();
    }

    /**
     * Verifies that the method works with the {@code CoreConstants.RESET_MSG_PREFIX}
     * which is a typical logback reset message.
     */
    @Test
    void whenResetMessageMatchesRegex_thenContainsMatchReturnsTrue() {
        // given
        statusList.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX + " - reset performed", this));
        // when – we look for INFO level messages that start with the reset prefix
        boolean result = statusUtil.containsMatch(Status.INFO, CoreConstants.RESET_MSG_PREFIX + ".*");
        // then
        assertTrue(result);
        verify(statusManager).getCopyOfStatusList();
    }

    /**
     * {@code containsMatch(int, String)} should throw {@link NullPointerException}
     * when the supplied regular expression is {@code null}. This mirrors the
     * behaviour of {@link java.util.regex.Pattern#compile(String)} which is used
     * internally.
     */
    @Test
    void whenRegexIsNull_thenContainsMatchThrowsNullPointerException() {
        // The method is expected to fail fast before any interaction with the mock.
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(Status.INFO, null));
        // No verification of the mock is required – {@code verifyNoMoreInteractions}
        // in {@code @AfterEach} will confirm that the mock was not touched.
    }
}