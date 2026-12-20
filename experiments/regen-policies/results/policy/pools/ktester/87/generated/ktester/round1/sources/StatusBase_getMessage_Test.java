package ch.qos.logback.core.status;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusBase_getMessage_Test {

    /**
     * Verifies that {@code getMessage()} returns the exact string that was
     * supplied to the constructor.
     */
    @Test
    void getMessage_returnsProvidedMessage() {
        // given
        String expectedMessage = "Test message";
        InfoStatus status = new InfoStatus(expectedMessage, this);
        // when
        String actualMessage = status.getMessage();
        // then
        assertEquals(expectedMessage, actualMessage, "getMessage() should return the message supplied to the constructor");
    }

    /**
     * Verifies that {@code getMessage()} can safely return {@code null} when the
     * message supplied to the constructor is {@code null}.
     */
    @Test
    void getMessage_returnsNullWhenMessageIsNull() {
        // given
        InfoStatus status = new InfoStatus(null, this);
        // when
        String actualMessage = status.getMessage();
        // then
        assertNull(actualMessage, "getMessage() should return null when the constructor was given a null message");
    }

    /**
     * Ensures that repeated calls to {@code getMessage()} consistently return the
     * same value (i.e., the method is side‑effect free).
     */
    @Test
    void getMessage_isIdempotent() {
        // given
        String expectedMessage = "Repeated call test";
        WarnStatus status = new WarnStatus(expectedMessage, this);
        // when / then
        assertAll(() -> assertEquals(expectedMessage, status.getMessage(), "First call should return the expected message"), () -> assertEquals(expectedMessage, status.getMessage(), "Second call should return the same expected message"), () -> assertEquals(expectedMessage, status.getMessage(), "Third call should still return the expected message"));
    }
}
