package dev.junghyeon.everytime.vos.bbs.like;

import dev.junghyeon.everytime.entities.bbs.LikeEntity;
import dev.junghyeon.everytime.enums.bbs.like.LikeResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LikeVo extends LikeEntity implements IResult<LikeResult> {
    LikeResult result;
}
