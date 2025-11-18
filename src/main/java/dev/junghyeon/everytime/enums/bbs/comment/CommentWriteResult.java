package dev.junghyeon.everytime.enums.bbs.comment;

public enum CommentWriteResult {
    ILLEGAL, // empty content
    NOT_ALLOWED, // write-level
    NOT_FOUND, // board
    NOT_LOGIN,
    FAILURE,
    SUCCESS
}
