package dev.junghyeon.everytime.vos.bbs.like;

import dev.junghyeon.everytime.entities.bbs.LikeEntity;
import dev.junghyeon.everytime.enums.bbs.like.UnlikeResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UnlikeVo extends LikeEntity implements IResult<UnlikeResult> {
    UnlikeResult result;
}
