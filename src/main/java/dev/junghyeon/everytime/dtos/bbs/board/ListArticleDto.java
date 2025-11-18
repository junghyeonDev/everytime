package dev.junghyeon.everytime.dtos.bbs.board;

import dev.junghyeon.everytime.entities.bbs.ArticleEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ListArticleDto extends ArticleEntity {
    private String userNickname;
    private int likeCount;
    private int commentCount;
}
