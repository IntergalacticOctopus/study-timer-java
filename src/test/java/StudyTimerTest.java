import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudyTimerTest {
    @Test void queryOrderDoesNotMatter() {
        assertEquals(115, StudyServer.calculate("pause=5&sessions=4&focus=25"));
    }
    @Test void rejectsInvalidParameters() {
        for (String query : new String[]{null, "", "sessions=2&focus=3", "sessions=2&pause=0&other=3",
                "sessions=1&sessions=2&focus=25&pause=5", "sessions=2&focus=25&pause=abc",
                "sessions=2147483648&focus=1&pause=0"}) {
            assertThrows(IllegalArgumentException.class, () -> StudyServer.calculate(query));
        }
    }
    @Test void breaksOnlyBetweenSessions() {
        assertEquals(115, StudyTimer.totalMinutes(4, 25, 5));
    }
    @Test void singleSession() {
        assertEquals(25, StudyTimer.totalMinutes(1, 25, 5));
    }
    @Test void noBreaks() {
        assertEquals(90, StudyTimer.totalMinutes(3, 30, 0));
    }
    @Test void rejectsZeroSessions() {
        assertThrows(IllegalArgumentException.class, () -> StudyTimer.totalMinutes(0, 25, 5));
    }
    @Test void rejectsZeroFocus() {
        assertThrows(IllegalArgumentException.class, () -> StudyTimer.totalMinutes(2, 0, 5));
    }
    @Test void rejectsNegativeBreak() {
        assertThrows(IllegalArgumentException.class, () -> StudyTimer.totalMinutes(2, 25, -5));
    }
}
