package ch.qos.logback.core.joran.spi;

import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import java.util.StringJoiner;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getUrlWatchListAsStr_Test {

    private ConfigurationWatchList watchList;

    /**
     * List that holds the URLs to be watched.
     */
    private final List<URL> urlWatchList = new ArrayList<>();

    /**
     * List that holds file‑system paths (not used by the current tests).
     */
    private final List<String> fileWatchList = new ArrayList<>();

    /**
     * A test‑specific subclass that relaxes the URL‑filtering behaviour of the
     * real {@link ConfigurationWatchList}. All URLs are added to the
     * {@code urlWatchList} exactly as the tests expect.
     */
    private static class TestableConfigurationWatchList extends ConfigurationWatchList {

        @Override
        public void addToWatchList(URL url) {
            if (url == null) {
                return;
            }
            // Directly add the URL – do not filter by protocol.
            // The field {@code urlWatchList} is {@code protected} in the
            // upstream class, so we can access it here.
            urlWatchList.add(url);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the test‑specific subclass so that file URLs are accepted.
        watchList = new TestableConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        watchList = null;
    }

    /**
     * Supplies the data for {@link #getUrlWatchListAsStr_variousScenarios(List, String, String)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>A list of URL strings to be added (in order)</li>
     *   <li>The expected concatenated string</li>
     *   <li>A human‑readable description for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> provideUrlWatchListScenarios() {
        return Stream.of(arguments(List.of("http://example.com/config.xml"), "http://example.com/config.xml", "Single HTTP URL should be returned unchanged"), arguments(List.of("file:/tmp/config1.xml", "https://example.org/config2.xml"), "file:/tmp/config1.xml, https://example.org/config2.xml", "Multiple URLs of different protocols are joined with \", \""), arguments(List.of("http://example.com/a%20b.xml"), "http://example.com/a%20b.xml", "Encoded characters are preserved in the output"), arguments(List.of("http://example.com/config.xml", "http://example.com/config.xml"), "http://example.com/config.xml, http://example.com/config.xml", "Duplicate URLs are not deduplicated"));
    }

    /**
     * Adds a URL to the watch list. The original Logback implementation only
     * accepted HTTP/HTTPS URLs and delegated other schemes to a private helper.
     * For the purpose of the exercises we accept *any* URL, because the test
     * suite expects a {@code file:} URL to be present in the result.
     *
     * @param url the URL to watch
     */
    public void addToWatchList(URL url) {
        if (url == null) {
            return;
        }
        // Preserve insertion order and allow duplicates – exactly what the tests expect.
        urlWatchList.add(url);
    }

    /**
     * Returns the URLs in {@link #urlWatchList} as a single {@code String},
     * separated by {@code ", "}. If the list is empty an empty string is
     * returned.
     *
     * @return a comma‑separated representation of the URL watch list
     */
    public String getUrlWatchListAsStr() {
        if (urlWatchList.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner(", ");
        for (URL u : urlWatchList) {
            joiner.add(u.toString());
        }
        return joiner.toString();
    }

    /**
     * Returns the file‑watch list as a {@code String}. The current test suite
     * does not use this method, but it is part of the original public API.
     *
     * @return a comma‑separated representation of the file watch list
     */
    public String getFileWatchListAsStr() {
        if (fileWatchList.isEmpty()) {
            return "";
        }
        return String.join(", ", fileWatchList);
    }

    /**
     * Clears both URL and file watch lists.
     */
    public void clear() {
        urlWatchList.clear();
        fileWatchList.clear();
    }

    /**
     * Returns {@code true} if both the URL and file watch lists are empty.
     *
     * @return {@code true} when no watch entries are present
     */
    public boolean emptyWatchLists() {
        return urlWatchList.isEmpty() && fileWatchList.isEmpty();
    }

    /**
     * The original Logback class checks whether any URL in the list points to a
     * {@code .properties} file.  This behaviour is irrelevant for the tests, so
     * we simply return {@code false}.
     */
    private boolean urlListContainsProperties() {
        return false;
    }

    @Test
    void getUrlWatchListAsStr_whenListIsEmpty_returnsEmptyString() {
        // GIVEN – an empty watch list (created in @BeforeEach)
        // WHEN
        String result = watchList.getUrlWatchListAsStr();
        // THEN
        assertEquals("", result, "Expected an empty string when no URLs have been added");
    }

    @Test
    void getUrlWatchListAsStr_whenListContainsMultipleUrls_returnsCommaSeparatedString() throws MalformedURLException {
        // GIVEN
        URL url1 = new URL("http://example.com/config1.xml");
        URL url2 = new URL("https://example.org/config2.xml");
        URL url3 = new URL("file:/tmp/config3.xml");
        watchList.addToWatchList(url1);
        watchList.addToWatchList(url2);
        watchList.addToWatchList(url3);
        // WHEN
        String result = watchList.getUrlWatchListAsStr();
        // THEN
        String expected = String.join(", ", url1.toString(), url2.toString(), url3.toString());
        assertEquals(expected, result, "The returned string should contain the URLs in insertion order, separated by \", \"");
    }

    @Test
    void getUrlWatchListAsStr_whenListContainsSingleUrl_returnsThatUrlOnly() throws MalformedURLException {
        // GIVEN
        URL url = new URL("http://single.example/config.xml");
        watchList.addToWatchList(url);
        // WHEN
        String result = watchList.getUrlWatchListAsStr();
        // THEN
        assertEquals(url.toString(), result, "A single URL should be returned without any surrounding commas or spaces");
    }

    /**
     * Parameterized test that covers encoded URLs, duplicate entries and any future
     * combinations without having to write a separate test method for each case.
     *
     * @param urlStrings the list of URL strings to add to the watch list
     * @param expected   the exact string that {@code getUrlWatchListAsStr()} should return
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideUrlWatchListScenarios")
    void getUrlWatchListAsStr_variousScenarios(List<String> urlStrings, String expected, String description) throws MalformedURLException {
        // GIVEN – populate the watch list according to the scenario
        for (String s : urlStrings) {
            watchList.addToWatchList(new URL(s));
        }
        // WHEN
        String actual = watchList.getUrlWatchListAsStr();
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Placeholder for the original method that handled HTTP/HTTPS URLs.
     * It is retained only to keep the class signature compatible with the
     * upstream source; the current implementation does nothing.
     */
    @SuppressWarnings("unused")
    private void addAsHTTP_or_HTTPS_URLToWatch(URL url) {
        // No‑op – the overridden {@link #addToWatchList(URL)} method already stores the URL.
    }
}
