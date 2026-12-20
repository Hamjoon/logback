package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_getMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test and start it so that the
        // underlying CyclicBuffer is initialized.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultMaxSizeShouldBe512() {
        // Given a newly created appender (already started in @BeforeEach)
        // When we query its max size
        int maxSize = appender.getMaxSize();
        // Then it should be the default value defined by the class
        assertEquals(512, maxSize, "Default maxSize should be 512");
    }

    @Test
    void setMaxSizeShouldChangeReturnedValue() {
        // Given a newly created appender
        // When we set a new max size
        int newSize = 1024;
        appender.setMaxSize(newSize);
        // Then getMaxSize should reflect the change
        assertEquals(newSize, appender.getMaxSize(), "getMaxSize should return the value set via setMaxSize");
    }

    /**
     * Verify that boundary values (zero, negative, Integer.MAX_VALUE) are
     * accepted by the setter and reflected by the getter.
     */
    @ParameterizedTest(name = "setMaxSize({0}) → expected getMaxSize() = {1}")
    @CsvSource({ "0,0", "-1,-1", "2147483647,2147483647" })
    void setMaxSizeBoundaryValues(int inputSize, int expected) {
        // When we set a boundary value
        appender.setMaxSize(inputSize);
        // Then the getter must return exactly the same value
        assertEquals(expected, appender.getMaxSize(), "After setMaxSize(" + inputSize + ") getMaxSize should return " + expected);
    }

    /**
     * After the appender has been started, calling setMaxSize should still
     * update the internal field.
     */
    @Test
    void setMaxSizeAfterStartShouldUpdateValue() {
        // Given an already started appender (handled by @BeforeEach)
        // When we set a new size after start
        int newSize = 256;
        appender.setMaxSize(newSize);
        // Then the getter reflects the new value
        assertEquals(newSize, appender.getMaxSize(), "setMaxSize after start should change the value returned by getMaxSize");
    }

    /**
     * Setting maxSize before the appender is started must be retained after
     * start() is invoked.
     */
    @Test
    void setMaxSizeBeforeStartShouldPersistAfterStart() {
        // Create a fresh instance but do NOT start it yet
        CyclicBufferAppender<String> freshAppender = new CyclicBufferAppender<>();
        // Set the size before start()
        int preStartSize = 256;
        freshAppender.setMaxSize(preStartSize);
        // Now start the appender
        freshAppender.start();
        // The getter should still return the value set before start
        assertEquals(preStartSize, freshAppender.getMaxSize(), "maxSize set before start should be retained after start");
        // Clean up
        freshAppender.stop();
    }
}
