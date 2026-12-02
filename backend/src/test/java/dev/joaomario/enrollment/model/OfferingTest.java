package dev.joaomario.enrollment.model;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class OfferingTest {

    @Test
    void hasVacancyBelowSixtyActiveEnrollments() {
        assertThat(new Offering("discipline-1", "professor-1").hasVacancy(59)).isTrue();
    }

    @Test
    void hasNoVacancyWithSixtyActiveEnrollments() {
        assertThat(new Offering("discipline-1", "professor-1").hasVacancy(60)).isFalse();
    }

    @Test
    void hasNoVacancyWhenOfferingIsNoLongerOpen() {
        Offering offering = new Offering("discipline-1", "professor-1");
        ReflectionTestUtils.setField(offering, "status", OfferingStatus.CANCELLED);

        assertThat(offering.hasVacancy(0)).isFalse();
    }

    @Test
    void confirmOrCancelActivatesWithThreeStudents() {
        Offering offering = new Offering("discipline-1", "professor-1");

        offering.confirmOrCancel(3);

        assertThat(offering.getStatus()).isEqualTo(OfferingStatus.ACTIVE);
    }

    @Test
    void confirmOrCancelCancelsWithTwoStudents() {
        Offering offering = new Offering("discipline-1", "professor-1");

        offering.confirmOrCancel(2);

        assertThat(offering.getStatus()).isEqualTo(OfferingStatus.CANCELLED);
    }

    @Test
    void isTaughtOnlyByItsProfessor() {
        Offering offering = new Offering("discipline-1", "professor-1");

        assertThat(offering.isTaughtBy("professor-1")).isTrue();
        assertThat(offering.isTaughtBy("professor-2")).isFalse();
    }
}
