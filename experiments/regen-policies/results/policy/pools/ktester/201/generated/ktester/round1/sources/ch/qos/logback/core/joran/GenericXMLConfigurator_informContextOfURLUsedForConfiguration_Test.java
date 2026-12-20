package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import java.net.URL;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_Test {

    @Mock
    Context // mock of the Context passed to the static method
    mockContext;

    @Mock
    Context // mock that will cause IllegalArgumentException
    mockContextThrowingIllegalArgument;

    @Test
    void shouldSetMainWatchURLInContext() throws Exception {
        // GIVEN
        URL testUrl = new URL("file:/tmp/dummy-config.xml");
        // Mock the static method ConfigurationWatchListUtil.setMainWatchURL(...)
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // WHEN
            GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, testUrl);
            // THEN
            mockedStatic.verify(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, testUrl), times(1));
        }
    }

    /**
     * When the {@code Context} argument is {@code null} the underlying utility should throw a
     * {@link NullPointerException}. The wrapper must let this exception propagate.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenContextIsNull() throws Exception {
        // GIVEN
        URL testUrl = new URL("file:/tmp/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Simulate the behaviour of the real static method for a null context
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(null, testUrl)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(null, testUrl));
        }
    }

    /**
     * When the {@code URL} argument is {@code null} the utility method is expected to throw a
     * {@link NullPointerException}. The wrapper must let this exception propagate.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenUrlIsNull() throws Exception {
        // GIVEN
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Simulate NPE for a null URL
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContext, null)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, null));
        }
    }

    /**
     * Both arguments are {@code null}. According to the specification the first null argument
     * encountered (the {@code Context}) should cause a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenBothArgumentsAreNull() throws Exception {
        // GIVEN
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Simulate NPE for null context irrespective of the URL argument
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(null, null)).thenThrow(NullPointerException.class);
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(null, null));
        }
    }

    /**
     * Simulates a {@link Context} implementation that causes the static utility to throw an
     * {@link IllegalArgumentException}. The wrapper should not swallow the exception.
     */
    @Test
    void shouldPropagateIllegalArgumentExceptionFromUtility() throws Exception {
        // GIVEN
        URL testUrl = new URL("http://example.com/config.xml");
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = mockStatic(ConfigurationWatchListUtil.class)) {
            // Configure the static mock to throw IllegalArgumentException for the specific mock context
            mockedStatic.when(() -> ConfigurationWatchListUtil.setMainWatchURL(mockContextThrowingIllegalArgument, testUrl)).thenThrow(new IllegalArgumentException("Invalid context state"));
            // WHEN / THEN
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContextThrowingIllegalArgument, testUrl));
            assertEquals("Invalid context state", thrown.getMessage());
        }
    }
}
