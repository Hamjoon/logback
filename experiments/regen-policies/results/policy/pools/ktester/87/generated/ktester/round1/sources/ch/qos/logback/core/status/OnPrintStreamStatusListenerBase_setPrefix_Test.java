package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setPrefix_Test {

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            // Returning {@code null} is acceptable for the tests that only verify
            // the behaviour of {@code setPrefix}. The method is never invoked.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        listener = new TestListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the GC in long test suites.
        listener = null;
    }

    private static Stream<String> provideNormalAndEmptyStrings() {
        // normal non‑empty and empty string
        return Stream.of("LOG", "");
    }

    private static Stream<String> provideLongString() {
        String longStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        return Stream.of(longStr);
    }

    @Test
    @DisplayName("setPrefix stores the supplied value and getPrefix returns it")
    void setPrefixStoresValue() {
        // given
        String expectedPrefix = "my-prefix";
        // when
        listener.setPrefix(expectedPrefix);
        // then
        assertEquals(expectedPrefix, listener.getPrefix(), "The prefix returned by getPrefix() should match the value set via setPrefix()");
    }

    @Test
    @DisplayName("setPrefix accepts null without throwing")
    void setPrefixAcceptsNull() {
        // given
        String expectedPrefix = null;
        // when
        listener.setPrefix(expectedPrefix);
        // then
        assertNull(listener.getPrefix(), "When null is supplied, getPrefix() should return null");
    }

    @ParameterizedTest(name = "[{index}] prefix=''{0}''")
    @MethodSource("provideNormalAndEmptyStrings")
    @DisplayName("setPrefix stores typical and empty strings correctly")
    void setPrefix_NormalAndEmptyStrings(String prefix) {
        // when
        listener.setPrefix(prefix);
        // then
        assertEquals(prefix, listener.getPrefix(), () -> "Expected getPrefix() to return the same string that was set: '" + prefix + "'");
    }

    @ParameterizedTest(name = "[{index}] long prefix length={0}")
    @MethodSource("provideLongString")
    @DisplayName("setPrefix stores a very long string without truncation")
    void setPrefix_LongString(String longPrefix) {
        // when
        listener.setPrefix(longPrefix);
        // then
        assertEquals(longPrefix, listener.getPrefix(), "The long prefix should be stored unchanged");
    }

    @Test
    @DisplayName("setPrefix stores a whitespace‑only string unchanged")
    void setPrefix_WhitespaceOnly() {
        // given
        String whitespace = "   \t\n";
        // when
        listener.setPrefix(whitespace);
        // then
        assertEquals(whitespace, listener.getPrefix(), "Whitespace‑only strings must be stored exactly as supplied");
    }

    @Test
    @DisplayName("setPrefix overrides a previously set value")
    void setPrefix_OverridePrevious() {
        // first assignment
        listener.setPrefix("FIRST");
        assertEquals("FIRST", listener.getPrefix(), "Initial prefix should be 'FIRST'");
        // second assignment – should replace the first one
        listener.setPrefix("SECOND");
        assertEquals("SECOND", listener.getPrefix(), "After overriding, prefix should be 'SECOND'");
    }

    @Test
    @DisplayName("setPrefix works before, during and after lifecycle changes")
    void setPrefix_AfterLifecycleChanges() {
        // 1. set prefix before start
        listener.setPrefix("BEFORE_START");
        assertEquals("BEFORE_START", listener.getPrefix(), "Prefix set before start must be retained");
        // 2. start the listener – should not affect the stored prefix
        listener.start();
        assertTrue(listener.isStarted(), "Listener should report started");
        assertEquals("BEFORE_START", listener.getPrefix(), "Prefix must stay unchanged after start");
        // 3. stop the listener – still must not affect the prefix
        listener.stop();
        assertFalse(listener.isStarted(), "Listener should report stopped");
        assertEquals("BEFORE_START", listener.getPrefix(), "Prefix must stay unchanged after stop");
        // 4. set a new prefix after stop – should work normally
        listener.setPrefix("AFTER_STOP");
        assertEquals("AFTER_STOP", listener.getPrefix(), "Prefix set after stop must be stored correctly");
    }
}
