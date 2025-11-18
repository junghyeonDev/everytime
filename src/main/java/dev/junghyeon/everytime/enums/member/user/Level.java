package dev.junghyeon.everytime.enums.member.user;

/**
 * Enumeration for user levels.
 */
public enum Level {
    SUPER(1, "최고관리자"),
    COLLEGE(2, "학교관리자"),
    BOARD(3, "게시판관리자"),
    GRADUATE(4, "졸업생"),
    UNDERGRADUATE(5, "재학생"),
    FRESHMAN(6, "신입생"),
    NON_MEMBER(7, "비회원");

    public final int level;
    public final String text;

    Level(int level, String text) {
        this.level = level;
        this.text = text;
    }
}
