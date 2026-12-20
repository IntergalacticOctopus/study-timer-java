import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudyTimerTest {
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
