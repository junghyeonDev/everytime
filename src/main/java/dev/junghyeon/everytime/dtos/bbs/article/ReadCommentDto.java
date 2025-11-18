package dev.junghyeon.everytime.dtos.bbs.article;

import dev.junghyeon.everytime.entities.bbs.CommentEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReadCommentDto extends CommentEntity {
    private String userNickname;
    private int likeCount; // for comment
}
