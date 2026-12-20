package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AsyncAppenderBase_setNeverBlock_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        asyncAppenderBase = new AsyncAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case a test starts it
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    @Test
    @DisplayName("Default value of neverBlock should be false")
    void defaultNeverBlockIsFalse() {
        // given – asyncAppenderBase is freshly constructed (handled by @BeforeEach)
        // when – we query the flag without having set it
        boolean result = asyncAppenderBase.isNeverBlock();
        // then – the default must be false
        assertFalse(result, "neverBlock should be false by default");
    }

    @Test
    @DisplayName("setNeverBlock(true) should make isNeverBlock() return true")
    void setNeverBlockTrue() {
        // given
        // asyncAppenderBase freshly constructed
        // when
        asyncAppenderBase.setNeverBlock(true);
        boolean result = asyncAppenderBase.isNeverBlock();
        // then
        assertTrue(result, "neverBlock should be true after setNeverBlock(true)");
    }

    @Test
    @DisplayName("setNeverBlock(false) should make isNeverBlock() return false even after being true")
    void setNeverBlockFalseAfterTrue() {
        // given
        asyncAppenderBase.setNeverBlock(true);
        assertTrue(asyncAppenderBase.isNeverBlock(), "pre‑condition: flag should be true");
        // when
        asyncAppenderBase.setNeverBlock(false);
        boolean result = asyncAppenderBase.isNeverBlock();
        // then
        assertFalse(result, "neverBlock should be false after setNeverBlock(false)");
    }

    /**
     * Parameterized test that checks the round‑trip of {@code setNeverBlock}
     * → {@code isNeverBlock} for both possible boolean values.
     */
    @ParameterizedTest(name = "setNeverBlock({0}) → isNeverBlock() returns {0}")
    @CsvSource({ "true", "false" })
    @DisplayName("setNeverBlock should update the internal flag")
    void setNeverBlockUpdatesFlag(boolean flagValue) {
        // when – set the flag
        asyncAppenderBase.setNeverBlock(flagValue);
        // then – getter must reflect the value we set
        assertEquals(flagValue, asyncAppenderBase.isNeverBlock(), "neverBlock getter should return the value set via setNeverBlock");
    }

    @Test
    @DisplayName("Multiple calls to setNeverBlock should reflect the latest value")
    void multipleCallsChangeFlag() {
        // given – first set to true
        asyncAppenderBase.setNeverBlock(true);
        assertTrue(asyncAppenderBase.isNeverBlock(), "pre‑condition: flag should be true after first call");
        // when – set to false
        asyncAppenderBase.setNeverBlock(false);
        // then – getter must now return false
        assertFalse(asyncAppenderBase.isNeverBlock(), "neverBlock should be false after calling setNeverBlock(false) following a true value");
    }
}
