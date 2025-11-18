package dev.junghyeon.everytime.vos.bbs.comment;

import dev.junghyeon.everytime.entities.bbs.CommentEntity;
import dev.junghyeon.everytime.enums.bbs.comment.CommentWriteResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentWriteVo extends CommentEntity implements IResult<CommentWriteResult> {
    CommentWriteResult result;
    String stringAnonymous;
    String userNickname;
    String formattedWrittenAt;
}
