package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_getLayout_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockedLayout;

    @Mock
    private Layout<String> mockedStringLayout;

    // Separate mock for the generic‑type test (Integer)
    @Mock
    private Layout<Integer> mockedIntegerLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void getLayout_returnsLayoutSetViaSetter() {
        // GIVEN
        appender.setLayout(mockedStringLayout);
        // WHEN
        Layout<String> result = appender.getLayout();
        // THEN
        assertSame(mockedStringLayout, result, "getLayout() should return the Layout instance that was set via setLayout()");
    }

    @Test
    void getLayout_returnsNullWhenNoLayoutSet() {
        // GIVEN – no layout is set (default state)
        // WHEN
        Layout<String> result = appender.getLayout();
        // THEN
        assertNull(result, "getLayout() should return null when no Layout has been assigned");
    }

    /**
     * Verifies that calling {@code setLayout(null)} explicitly results in
     * {@code getLayout()} returning {@code null}.
     */
    @Test
    void getLayout_returnsNullWhenLayoutSetToNull() {
        // GIVEN – set a non‑null layout first to ensure the setter is exercised
        appender.setLayout(mockedStringLayout);
        // WHEN – set the layout to null
        appender.setLayout(null);
        // THEN
        assertNull(appender.getLayout(), "getLayout() should return null after setLayout(null) is called");
    }

    /**
     * Ensures that the generic type parameter does not influence the behaviour
     * of {@code getLayout()}. Uses a {@code StringListAppender<Integer>} and a
     * {@code Layout<Integer>} mock.
     */
    @Test
    void getLayout_genericTypeReturnsCorrectLayout() {
        // GIVEN – a StringListAppender parameterised with Integer
        StringListAppender<Integer> intAppender = new StringListAppender<>();
        intAppender.setLayout(mockedIntegerLayout);
        // WHEN
        Layout<Integer> result = intAppender.getLayout();
        // THEN
        assertSame(mockedIntegerLayout, result, "getLayout() should return the Layout<Integer> that was set, regardless of generic type");
    }
}
