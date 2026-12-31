package com.freeuni.coursewhisperer.data.enums;

public enum EGrade {
    A(91),
    B(81),
    C(71),
    D(61),
    E(51),
    F(0);

    private final int minScore;

    EGrade(int minScore) {
        this.minScore = minScore;
    }

    public static EGrade fromScore(int score) {
        for (EGrade grade : values()) {
            if (score >= grade.minScore) {
                return grade;
            }
        }
        return F;
    }
}
