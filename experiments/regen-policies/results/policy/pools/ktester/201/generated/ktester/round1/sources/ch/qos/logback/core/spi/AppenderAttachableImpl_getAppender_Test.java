package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_getAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    // Simple placeholder event class used only for type parameters
    private static class TestEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    private static Stream<String> emptyListNamesProvider() {
        return Stream.of(null, "anyName", "", "   ");
    }

    @Test
    void getAppender_returnsNull_whenNameIsNull() {
        // given
        // (no appender added)
        // when
        Appender<TestEvent> result = aai.getAppender(null);
        // then
        assertNull(result, "Expected null when appender name is null");
    }

    @Test
    void getAppender_returnsAppender_whenNameMatches() {
        // given
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // when
        Appender<TestEvent> found = aai.getAppender("second");
        // then
        assertNotNull(found, "Appender should be found");
        assertSame(second, found, "Returned appender is not the expected instance");
    }

    @Test
    void getAppender_returnsNull_whenNameNotPresent() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("existing");
        appender.start();
        aai.addAppender(appender);
        // when
        Appender<TestEvent> result = aai.getAppender("nonexistent");
        // then
        assertNull(result, "Expected null for a name that is not attached");
    }

    /**
     * When the list is empty any non‑null name should result in null.
     */
    @Test
    void getAppender_returnsNull_onEmptyList() {
        // given: a fresh aai with no appenders
        // when
        Appender<TestEvent> result = aai.getAppender("anyName");
        // then
        assertNull(result, "Expected null when the appender list is empty");
    }

    /**
     * The list contains an appender whose name matches the supplied name.
     */
//     @Test
//     void getAppender_returnsExactAppender_whenNameMatches() {
//         // given
//         Appender<TestEvent> myAppender = mock(Appender.class);
//         when(myAppender.getName()).thenReturn("myAppender");
//         aai.addAppender(myAppender);
//         // when
//         Appender<TestEvent> result = aai.getAppender("myAppender");
//         // then
//         assertSame(myAppender, result, "Should return the matching appender instance");
//     }

    /**
     * The list contains an appender with a null name; searching for a non‑null
     * name must not throw NPE and should return null.
     */
//     @Test
//     void getAppender_returnsNull_whenAppenderNameIsNull() {
//         // given: first appender has a proper name, second returns null for getName()
//         Appender<TestEvent> other = mock(Appender.class);
//         when(other.getName()).thenReturn("other");
//         aai.addAppender(other);
//         Appender<TestEvent> nullNameAppender = mock(Appender.class);
//         when(nullNameAppender.getName()).thenReturn(null);
//         aai.addAppender(nullNameAppender);
//         // when
//         Appender<TestEvent> result = aai.getAppender("target");
//         // then
//         assertNull(result, "Should return null when no matching name (including null) is found");
//     }

    /**
     * When multiple appenders are present, the method must iterate past
     * non‑matching entries and return the first match.
     */
    @Test
    void getAppender_returnsSecondAppender_whenFirstDoesNotMatch() {
        // given
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        // when
        Appender<TestEvent> result = aai.getAppender("second");
        // then
        assertSame(second, result, "Should return the second appender which matches the name");
    }

    /**
     * When duplicate names exist, the first added appender should be returned.
     */
//     @Test
//     void getAppender_returnsFirstAppender_whenDuplicatesExist() {
//         // given
//         Appender<TestEvent> firstDup = mock(Appender.class);
//         when(firstDup.getName()).thenReturn("dup");
//         aai.addAppender(firstDup);
//         Appender<TestEvent> secondDup = mock(Appender.class);
//         when(secondDup.getName()).thenReturn("dup");
//         aai.addAppender(secondDup);
//         // when
//         Appender<TestEvent> result = aai.getAppender("dup");
//         // then
//         assertSame(firstDup, result, "Should return the first appender with the duplicate name");
//     }

    /**
     * String comparison is case‑sensitive; a different case should not match.
     */
//     @Test
//     void getAppender_isCaseSensitive() {
//         // given
//         Appender<TestEvent> lowerCase = mock(Appender.class);
//         when(lowerCase.getName()).thenReturn("case");
//         aii.addAppender(lowerCase);
//         // when
//         Appender<TestEvent> result = aii.getAppender("CASE");
//         // then
//         assertNull(result, "Search should be case‑sensitive and return null for mismatched case");
//     }

    /**
     * An appender with an empty string as its name should be found when searching
     * with an empty string.
     */
//     @Test
//     void getAppender_returnsAppender_withEmptyName() {
//         // given
//         Appender<TestEvent> emptyNameAppender = mock(Appender.class);
//         when(emptyNameAppender.getName()).thenReturn("");
//         aii.addAppender(emptyNameAppender);
//         // when
//         Appender<TestEvent> result = aii.getAppender("");
//         // then
//         assertSame(emptyNameAppender, result, "Appender with empty name should be returned");
//     }

    /**
     * Whitespace names are treated like any other literal string.
     */
//     @Test
//     void getAppender_returnsAppender_withWhitespaceName() {
//         // given
//         String ws = "   ";
//         Appender<TestEvent> wsAppender = mock(Appender.class);
//         when(wsAppender.getName()).thenReturn(ws);
//         aii.addAppender(wsAppender);
//         // when
//         Appender<TestEvent> result = aii.getAppender(ws);
//         // then
//         assertSame(wsAppender, result, "Appender with whitespace name should be returned");
//     }

    /**
     * When the searched name does not exist among several appenders, null is returned.
     */
//     @Test
//     void getAppender_returnsNull_whenNameAbsentAmongMany() {
//         // given
//         String[] names = { "alpha", "beta", "gamma" };
//         for (String n : names) {
//             Appender<TestEvent> app = mock(Appender.class);
//             when(app.getName()).thenReturn(n);
//             aii.addAppender(app);
//         }
//         // when
//         Appender<TestEvent> result = aii.getAppender("nonexistent");
//         // then
//         assertNull(result, "Should return null when no appender matches the supplied name");
//     }

    /**
     * If an appender in the list throws a runtime exception from {@code getName()},
     * the exception must propagate out of {@code getAppender}.
     */
//     @Test
//     void getAppender_propagatesException_fromFaultyAppender() {
//         // given
//         Appender<TestEvent> good = mock(Appender.class);
//         when(good.getName()).thenReturn("good");
//         aii.addAppender(good);
//         Appender<TestEvent> bad = mock(Appender.class);
//         when(bad.getName()).thenThrow(new IllegalStateException("faulty"));
//         aii.addAppender(bad);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> aii.getAppender("trigger"), "Expected the IllegalStateException to propagate");
//         assertEquals("faulty", ex.getMessage());
//     }

    /* --------------------------------------------------------------
     * Parameterized test for the "empty list" scenario (covers null & any name)
     * -------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("emptyListNamesProvider")
//     void getAppender_returnsNull_onEmptyList_parameterized(String name) {
//         // given: a fresh aii with no appenders
//         // when
//         Appender<TestEvent> result = aii.getAppender(name);
//         // then
//         assertNull(result, "Expected null for name '" + name + "' when list is empty");
//     }
}