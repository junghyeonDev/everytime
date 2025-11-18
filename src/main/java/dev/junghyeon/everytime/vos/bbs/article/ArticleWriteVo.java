package dev.junghyeon.everytime.vos.bbs.article;

import dev.junghyeon.everytime.entities.bbs.ArticleEntity;
import dev.junghyeon.everytime.enums.bbs.article.ArticleWriteResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArticleWriteVo extends ArticleEntity implements IResult<ArticleWriteResult> {
    ArticleWriteResult result;
}
