package dev.junghyeon.everytime.vos.bbs.comment;

import dev.junghyeon.everytime.entities.bbs.CommentEntity;
import dev.junghyeon.everytime.enums.bbs.comment.CommentDeleteResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentDeleteVo extends CommentEntity implements IResult<CommentDeleteResult> {
    CommentDeleteResult result;
}
