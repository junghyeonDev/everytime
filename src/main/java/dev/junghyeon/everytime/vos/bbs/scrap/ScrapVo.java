package dev.junghyeon.everytime.vos.bbs.scrap;

import dev.junghyeon.everytime.entities.bbs.ScrapEntity;
import dev.junghyeon.everytime.enums.bbs.scrap.ScrapResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScrapVo extends ScrapEntity implements IResult<ScrapResult> {
    ScrapResult result;
}
