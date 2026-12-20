package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementPath_toStableString_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void toStableString_returnsEmptyStringWhenPathIsEmpty() {
        // given
        ElementPath path = new ElementPath(); // partList is empty

        // when
        String stable = path.toStableString();

        // then
        assertEquals("", stable, "Stable string of an empty ElementPath should be empty");
    }

    @Test
    void toStableString_formatsSingleElementCorrectly() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");

        // when
        String stable = path.toStableString();

        // then
        assertEquals("[root]", stable);
    }

    @Test
    void toStableString_formatsMultipleElementsCorrectly() {
        // given
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementPath path = new ElementPath(parts);

        // when
        String stable = path.toStableString();

        // then
        assertEquals("[a][b][c]", stable);
    }

    @Test
    void toStableString_usesStringConstructorAndIgnoresEmptySegments() {
        // given a path string with leading/trailing slashes and empty segments
        ElementPath path = new ElementPath("/alpha//beta/gamma/");

        // when
        String stable = path.toStableString();

        // then
        // Expected parts are "alpha", "beta", "gamma"
        assertEquals("[alpha][beta][gamma]", stable);
    }

    @Test
    void toStableString_returnsEmptyWhenStringConstructorReceivesNull() {
        // given
        ElementPath path = new ElementPath((String) null);

        // when
        String stable = path.toStableString();

        // then
        assertEquals("", stable);
    }

    @Test
    void toStableString_isIdempotentAndDoesNotMutatePath() {
        // given
        ElementPath path = new ElementPath();
        path.push("first");
        path.push("second");

        // when
        String firstCall = path.toStableString();
        String secondCall = path.toStableString();

        // then
        assertEquals("[first][second]", firstCall);
        assertEquals(firstCall, secondCall, "Calling toStableString multiple times must yield the same result");
        // also verify the internal size hasn't changed
        assertEquals(2, path.size(), "toStableString must not modify the internal part list");
    }
}