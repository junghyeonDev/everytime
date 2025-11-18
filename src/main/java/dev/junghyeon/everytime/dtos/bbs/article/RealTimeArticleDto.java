package dev.junghyeon.everytime.dtos.bbs.article;

import dev.junghyeon.everytime.entities.bbs.ArticleEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RealTimeArticleDto extends ArticleEntity {
    private String boardName;
    private int likeCount;
    private int commentCount;
}
