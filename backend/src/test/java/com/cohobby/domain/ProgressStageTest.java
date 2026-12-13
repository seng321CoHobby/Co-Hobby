package com.cohobby.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;

/** The stage rules of docs/diagrams/uml-state.md: every one of the 16 (from, to) pairs. */
class ProgressStageTest {

    @ParameterizedTest(name = "{0} -> {1} allowed: {2}")
    @CsvSource({
            "PLANNING,  PLANNING,  false",
            "PLANNING,  WEEK_1,    true",
            "PLANNING,  WEEK_2,    false",
            "PLANNING,  COMPLETED, false",
            "WEEK_1,    PLANNING,  false",
            "WEEK_1,    WEEK_1,    false",
            "WEEK_1,    WEEK_2,    true",
            "WEEK_1,    COMPLETED, false",
            "WEEK_2,    PLANNING,  false",
            "WEEK_2,    WEEK_1,    false",
            "WEEK_2,    WEEK_2,    false",
            "WEEK_2,    COMPLETED, true",
            "COMPLETED, PLANNING,  false",
            "COMPLETED, WEEK_1,    false",
            "COMPLETED, WEEK_2,    false",
            "COMPLETED, COMPLETED, false"
    })
    void onlyTheNextStageIsAllowed(ProgressStage from, ProgressStage to, boolean allowed) {
        assertThat(from.canAdvanceTo(to)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @EnumSource(ProgressStage.class)
    void noStageCanAdvanceToNull(ProgressStage from) {
        assertThat(from.canAdvanceTo(null)).isFalse();
    }

    @Test
    void completedIsTerminal() {
        assertThat(ProgressStage.COMPLETED.next()).isEmpty();
        assertThat(ProgressStage.PLANNING.next()).contains(ProgressStage.WEEK_1);
        assertThat(ProgressStage.WEEK_1.next()).contains(ProgressStage.WEEK_2);
        assertThat(ProgressStage.WEEK_2.next()).contains(ProgressStage.COMPLETED);
    }

    @Test
    void projectWalksTheWholeSequence() {
        Project project = new Project(new HobbyGroup("Band", null, new TagCategory("Music")), "EP", null);

        project.advanceTo(ProgressStage.WEEK_1);
        project.advanceTo(ProgressStage.WEEK_2);
        project.advanceTo(ProgressStage.COMPLETED);

        assertThat(project.getProgressStage()).isEqualTo(ProgressStage.COMPLETED);
        assertThat(project.isShared()).isFalse();
    }

    @Test
    void projectRefusesASkippedStage() {
        Project project = new Project(new HobbyGroup("Band", null, new TagCategory("Music")), "EP", null);

        assertThatThrownBy(() -> project.advanceTo(ProgressStage.WEEK_2)).isInstanceOf(IllegalStateException.class);
        assertThat(project.getProgressStage()).isEqualTo(ProgressStage.PLANNING);
    }
}
