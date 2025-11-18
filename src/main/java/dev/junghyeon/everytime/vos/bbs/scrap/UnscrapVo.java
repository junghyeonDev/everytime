package dev.junghyeon.everytime.vos.bbs.scrap;

import dev.junghyeon.everytime.entities.bbs.ScrapEntity;
import dev.junghyeon.everytime.enums.bbs.scrap.UnscrapResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UnscrapVo extends ScrapEntity implements IResult<UnscrapResult> {
    UnscrapResult result;
}
