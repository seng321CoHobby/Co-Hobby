package com.cohobby.domain;

import java.util.Optional;

/**
 * Project milestone stage (ProjectResponse.progressStage in api/openapi.yaml). This enum holds the
 * stage rules of docs/diagrams/uml-state.md: stages advance one step at a time, in declaration
 * order, and COMPLETED is terminal. Staying on the same stage, skipping or going back is refused.
 */
public enum ProgressStage {
    PLANNING,
    WEEK_1,
    WEEK_2,
    COMPLETED;

    /** The only stage this one may advance to; empty for COMPLETED. */
    public Optional<ProgressStage> next() {
        ProgressStage[] stages = values();
        int next = ordinal() + 1;
        return next < stages.length ? Optional.of(stages[next]) : Optional.empty();
    }

    /** True only for the next stage in the sequence. */
    public boolean canAdvanceTo(ProgressStage target) {
        return target != null && next().map(target::equals).orElse(false);
    }
}
