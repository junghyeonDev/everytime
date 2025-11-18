package dev.junghyeon.everytime.vos.bbs.article;

import dev.junghyeon.everytime.dtos.bbs.article.ReadCommentDto;
import dev.junghyeon.everytime.entities.bbs.ArticleEntity;
import dev.junghyeon.everytime.enums.bbs.article.ArticleReadResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ArticleReadVo extends ArticleEntity implements IResult<ArticleReadResult> {
    private ArticleReadResult result;
    private String boardId;
    private String boardName;
    private String userNickname;
    private int likeCount; // for article
    private int commentCount;
    private int scrapCount;
    private List<ReadCommentDto> comments;
}
